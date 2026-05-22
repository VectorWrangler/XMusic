// src/windows/sync_player_state_test.rs

use std::sync::{LazyLock, Mutex};

use log::{error, info};
use tauri::{AppHandle, Manager, WebviewUrl, WebviewWindow, WebviewWindowBuilder, WindowEvent};
use tauri_plugin_store::StoreExt;

use crate::constants::log_targets;
use crate::constants::store_files;
use crate::constants::window_labels;

const WINDOW_STATE_FILE: &str = store_files::WINDOW_STATE;

static SAVE_TIMER: LazyLock<Mutex<Option<tauri::async_runtime::JoinHandle<()>>>> =
    LazyLock::new(|| Mutex::new(None));

macro_rules! log_info {
    ($($arg:tt)+) => {{ info!(target: window_labels::SYNC_PLAYER_STATE_TEST, $($arg)+); }};
}
macro_rules! log_error {
    ($($arg:tt)+) => {{ error!(target: window_labels::SYNC_PLAYER_STATE_TEST, $($arg)+); }};
}

pub fn label() -> &'static str {window_labels::SYNC_PLAYER_STATE_TEST}

pub fn url() -> WebviewUrl {
    WebviewUrl::App("/windows/sync_player_state_test/index.html".into())
}

pub async fn open(app: &AppHandle) -> Result<(), String> {
    log_info!("打开桌面歌词");

    if let Some(window) = app.get_webview_window(label()) {
        window.show().map_err(|e| format!("显示失败：{e}"))?;
        refocus_main(app);
        log_info!("窗口已存在, 恢复显示");
        return Ok(());
    }

    let (x, y, w, h) = load_state(app, label()).await;

    let window = create_window(app, x, y, w, h)?;

    #[cfg(target_os = "windows")]
    disable_window_snap(&window);

    register_window_events(app, &window);

    window.show().map_err(|e| format!("显示失败: {e}"))?;
    refocus_main(app);

    log_info!("窗口创建完成");
    Ok(())
}

pub fn close(app: &AppHandle) -> Result<(), String> {
    if let Some(window) = app.get_webview_window(label()) {
        window.close().map_err(|e| format!("关闭失败: {e}"))?;
        log_info!("窗口已关闭");
    }
    Ok(())
}

pub async fn save_state(app: &AppHandle, x: f64, y: f64, width: f64, height: f64) {
    let label = label();
    log_info!("保存窗口状态 [{}]: 位置({:.0}, {:.0})  尺寸({:.0} × {:.0})", label, x, y, width, height);

    let store = match app.store(WINDOW_STATE_FILE) {
        Ok(s) => s,
        Err(e) => {
            log_error!("无法打开 Store: {}", e);
            return;
        }
    };

    store.set(label, serde_json::json!({ "x": x, "y": y, "width": width, "height": height }));

    if let Err(e) = store.save() {
        log_error!("保存失败: {}", e);
    } else {
        log_info!("窗口状态已保存");
    }
}

async fn load_state(app: &AppHandle, label: &str) -> (f64, f64, f64, f64) {
    log_info!("读取窗口保存状态 [{}]", label);

    let (dx, dy, dw, dh) = (200.0, 200.0, 800.0, 80.0);

    let store = match app.store(WINDOW_STATE_FILE) {
        Ok(s) => s,
        Err(e) => {
            log_error!("读取 Store 失败: {}", e);
            return (dx, dy, dw, dh);
        }
    };

    let s = store.get(label);
    let x = s.as_ref().and_then(|v| v.get("x")).and_then(|v| v.as_f64()).unwrap_or(dx);
    let y = s.as_ref().and_then(|v| v.get("y")).and_then(|v| v.as_f64()).unwrap_or(dy);
    let w = s.as_ref().and_then(|v| v.get("width")).and_then(|v| v.as_f64()).unwrap_or(dw);
    let h = s.as_ref().and_then(|v| v.get("height")).and_then(|v| v.as_f64()).unwrap_or(dh);

    log_info!("读取完成 [{}] → 位置({x},{y}) 尺寸({w}×{h})", label);
    (x, y, w, h)
}

fn refocus_main(app: &AppHandle) {
    if let Some(main) = app.get_webview_window("main") {
        let _ = main.set_focus();
    }
}

fn create_window(app: &AppHandle, x: f64, y: f64, w: f64, h: f64) -> Result<WebviewWindow, String> {
    WebviewWindowBuilder::new(app, label(), url())
        .visible(false)
        .position(x, y)
        .inner_size(w, h)
        .min_inner_size(600.0, 100.0)
        .max_inner_size(1920.0, 450.0)
        .maximizable(false)
        .closable(false)
        .resizable(true)
        .always_on_top(true)
        .focused(false)
        .build()
        .map_err(|e| format!("创建窗口失败: {e}"))
}

fn register_window_events(app: &AppHandle, window: &WebviewWindow) {
    let app_clone = app.clone();
    let window_clone = window.clone();

    window.on_window_event(move |event| {
        match event {
            WindowEvent::Moved(_) | WindowEvent::Resized(_) => {
                if let Ok(pos) = window_clone.outer_position() {
                    if let Ok(size) = window_clone.inner_size() {
                        log_info!("窗口变化: 位置({},{}) 尺寸({}×{})", pos.x, pos.y, size.width, size.height);

                        let app = app_clone.clone();
                        let x = pos.x as f64;
                        let y = pos.y as f64;
                        let w = size.width as f64;
                        let h = size.height as f64;

                        if let Ok(mut timer) = SAVE_TIMER.lock() {
                            if let Some(handle) = timer.take() {
                                handle.abort();
                            }
                            *timer = Some(tauri::async_runtime::spawn(async move {
                                save_state(&app, x, y, w, h).await;
                            }));
                        }
                    }
                }
            }
            WindowEvent::Destroyed => {
                log_info!("窗口已销毁");
            }
            _ => {}
        }
    });
}

#[cfg(target_os = "windows")]
fn disable_window_snap(window: &WebviewWindow) {
    use windows::Win32::Foundation::HWND;
    use windows::Win32::UI::WindowsAndMessaging::{
        GetWindowLongW, SetWindowLongW, SetWindowPos, GWL_EXSTYLE,
        SWP_FRAMECHANGED, SWP_NOMOVE, SWP_NOSIZE, WS_EX_TOOLWINDOW,
    };

    let hwnd = match window.hwnd() {
        Ok(h) => HWND(h.0),
        Err(_) => return,
    };

    unsafe {
        let ex = GetWindowLongW(hwnd, GWL_EXSTYLE);
        _ = SetWindowLongW(hwnd, GWL_EXSTYLE, ex | WS_EX_TOOLWINDOW.0 as i32);
        _ = SetWindowPos(hwnd, None, 0, 0, 0, 0, SWP_NOMOVE | SWP_NOSIZE | SWP_FRAMECHANGED);
    }
}