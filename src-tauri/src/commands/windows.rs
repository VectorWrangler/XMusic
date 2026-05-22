// src/commands/window.rs

use log::{error, info};
use tauri::{
    AppHandle, Manager, WebviewUrl, WebviewWindow,
    WebviewWindowBuilder,
};
use tauri_plugin_store::StoreExt;

use crate::constants::window_labels;
use crate::constants::store_files;
use crate::constants::log_targets;

const LYRIC_WINDOW_LABEL: &str = window_labels::DESKTOP_LYRIC;
const WINDOW_STATE_FILE: &str = store_files::WINDOW_STATE;

// 自定义日志宏，固定 target 为 "desktop_lyric"
macro_rules! log_info {
    ($($arg:tt)+) => {{
        info!(target: log_targets::DESKTOP_LYRIC, $($arg)+);
    }};
}
macro_rules! log_error {
    ($($arg:tt)+) => {{
        error!(target: log_targets::DESKTOP_LYRIC, $($arg)+);
    }};
}

/// 打开歌词窗口
#[tauri::command]
pub async fn open_lyrics_window(app: AppHandle) -> Result<(), String> {
    log_info!("打开桌面歌词");

    // 异步读取状态
    let (x, y, w, h) = get_saved_window_state(&app).await;

    // 创建新窗口
    let window = WebviewWindowBuilder::new(
        &app,
        LYRIC_WINDOW_LABEL,
        WebviewUrl::App("/windows/desktop-lyric/index.html".into()),
    )
    .visible(false)
    .position(x, y)
    .inner_size(w, h)
    .min_inner_size(600.0, 100.0)
    .max_inner_size(1920.0, 450.0)
    .maximizable(false)
    .resizable(true)
    .transparent(true)
    .decorations(false)
    .shadow(false)
    .always_on_top(true)
    .skip_taskbar(true)
    .focused(false)
    .build()
    .map_err(|e| format!("创建窗口失败: {e}"))?;

    // 禁用 Windows 边缘吸附
    #[cfg(target_os = "windows")]
    disable_window_snap(&window);

    window.show().map_err(|e| format!("显示失败: {e}"))?;
    refocus_main(&app);

    log_info!("窗口创建完成");
    Ok(())
}

/// 关闭窗口
#[tauri::command]
pub fn close_lyrics_window(app: AppHandle) -> Result<(), String> {
    if let Some(window) = app.get_webview_window(LYRIC_WINDOW_LABEL) {
        window.close().map_err(|e| format!("关闭失败: {e}"))?;
        log_info!("窗口已关闭");
    }
    Ok(())
}

/// 保存窗口状态（异步，安全）
#[tauri::command]
pub async fn save_lyric_window_state(
    app: AppHandle,
    x: f64,
    y: f64,
    width: f64,
    height: f64
) -> Result<(), String> {
    log_info!(
        "保存窗口状态: 位置({:.0}, {:.0})  尺寸({:.0} × {:.0})",
        x, y, width, height
    );

    let store = app.store(WINDOW_STATE_FILE).map_err(|e| {
        log_error!("无法打开 Store: {}", e);
        e.to_string()
    })?;

    store.set("x", x);
    store.set("y", y);
    store.set("width", width);
    store.set("height", height);

    store.save().map_err(|e| {
        log_error!("保存失败: {}", e);
        e.to_string()
    })?;

    log_info!("窗口状态已保存");
    Ok(())
}

/// 异步安全读取窗口状态（修复崩溃）
async fn get_saved_window_state(app: &AppHandle) -> (f64, f64, f64, f64) {
    log_info!("读取窗口保存状态");

    let default_x = 200.0;
    let default_y = 200.0;
    let default_w = 800.0;
    let default_h = 80.0;

    // 安全获取 store，失败直接返回默认值
    let store = match app.store(WINDOW_STATE_FILE) {
        Ok(s) => s,
        Err(e) => {
            log_error!("读取 Store 失败: {}", e);
            return (default_x, default_y, default_w, default_h);
        }
    };

    let x = store.get("x").and_then(|v| v.as_f64()).unwrap_or(default_x);
    let y = store.get("y").and_then(|v| v.as_f64()).unwrap_or(default_y);
    let w = store.get("width").and_then(|v| v.as_f64()).unwrap_or(default_w);
    let h = store.get("height").and_then(|v| v.as_f64()).unwrap_or(default_h);

    log_info!("读取完成 → 位置({x},{y}) 尺寸({w}×{h})");
    (x, y, w, h)
}

/// 归还焦点
fn refocus_main(app: &AppHandle) {
    if let Some(main) = app.get_webview_window("main") {
        let _ = main.set_focus();
    }
}

/// 禁用 Windows 窗口吸附
#[cfg(target_os = "windows")]
fn disable_window_snap(window: &WebviewWindow) {
    use windows::Win32::Foundation::HWND;
    use windows::Win32::UI::WindowsAndMessaging::{
        GetWindowLongW, SetWindowLongW, SetWindowPos, GWL_EXSTYLE,
        SWP_NOMOVE, SWP_NOSIZE, SWP_FRAMECHANGED, WS_EX_TOOLWINDOW,
    };

    let raw = match window.hwnd() {
        Ok(h) => h,
        Err(_) => return,
    };
    let hwnd = HWND(raw.0);

    unsafe {
        let ex_style = GetWindowLongW(hwnd, GWL_EXSTYLE);
        let new_style = ex_style | WS_EX_TOOLWINDOW.0 as i32;
        _ = SetWindowLongW(hwnd, GWL_EXSTYLE, new_style);
        _ = SetWindowPos(
            hwnd,
            None,
            0, 0, 0, 0,
            SWP_NOMOVE | SWP_NOSIZE | SWP_FRAMECHANGED,
        );
    }
}