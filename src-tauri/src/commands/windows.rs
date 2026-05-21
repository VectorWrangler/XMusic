// src/commands/window.rs

use log::{error, info};
use tauri::{
    AppHandle, Manager, PhysicalPosition, PhysicalSize, WebviewUrl, WebviewWindow,
    WebviewWindowBuilder,
};
use tauri_plugin_store::StoreExt;

/// 歌词窗口标签
const LYRIC_WINDOW_LABEL: &str = "desktop-lyric";
const WINDOW_STATE_FILE: &str = "window_state.json";

// 自定义日志宏，固定 target 为 "desktop_lyric"
macro_rules! log_info {
    ($($arg:tt)+) => {{
        info!(target: "desktop_lyric", $($arg)+);
    }};
}
macro_rules! log_error {
    ($($arg:tt)+) => {{
        error!(target: "desktop_lyric", $($arg)+);
    }};
}

#[tauri::command]
pub fn open_lyrics_window(app: AppHandle) -> Result<(), String> {
    log_info!("打开桌面歌词");

    let (x, y, w, h) = get_saved_window_state(&app);

    if let Some(window) = app.get_webview_window(LYRIC_WINDOW_LABEL) {
        restore_window_state(&window, x, y, w, h);
        window.show().map_err(|e| format!("显示失败: {e}"))?;
        app.get_webview_window("main").map(|w| w.set_focus());
        return Ok(());
    }

    let window = WebviewWindowBuilder::new(
        &app,
        LYRIC_WINDOW_LABEL,
        WebviewUrl::App("/windows/desktop-lyric/index.html".into()),
    )
    .visible(false)
    .position(x, y)
    .inner_size(w, h)
    .min_inner_size(600.0, 100.0)
    .resizable(true)
    .transparent(true)
    .decorations(false)
    .always_on_top(true)
    .skip_taskbar(true)
    .build()
    .map_err(|e| format!("创建窗口失败: {e}"))?;

    let _ = window.show();
    app.get_webview_window("main").map(|w| w.set_focus());

    log_info!("窗口创建完成");
    Ok(())
}

#[tauri::command]
pub fn close_lyrics_window(app: AppHandle) -> Result<(), String> {
    if let Some(window) = app.get_webview_window(LYRIC_WINDOW_LABEL) {
        let _ = window.hide();
        log_info!("窗口已隐藏");
        Ok(())
    } else {
        Err("窗口不存在".into())
    }
}

#[tauri::command]
pub fn save_lyric_window_state(app: AppHandle, x: f64, y: f64, width: f64, height: f64) {
    log_info!("保存窗口状态: 位置({:.0}, {:.0})  尺寸({:.0} × {:.0})", x, y, width, height);

    match app.store(WINDOW_STATE_FILE) {
        Ok(store) => {
            store.set("x", x);
            store.set("y", y);
            store.set("width", width);
            store.set("height", height);

            if let Err(e) = store.save() {
                log_error!("保存失败: {}", e);
            } else {
                log_info!("窗口状态已保存");
            }
        }
        Err(e) => log_error!("无法打开 Store: {}", e),
    }
}

fn get_saved_window_state(app: &AppHandle) -> (f64, f64, f64, f64) {
    log_info!("读取窗口保存状态");

    let store = app.store(WINDOW_STATE_FILE).unwrap();
    let x = store.get("x").and_then(|v| v.as_f64()).unwrap_or(200.0);
    let y = store.get("y").and_then(|v| v.as_f64()).unwrap_or(200.0);
    let w = store.get("width").and_then(|v| v.as_f64()).unwrap_or(800.0);
    let h = store.get("height").and_then(|v| v.as_f64()).unwrap_or(80.0);

    log_info!("读取完成 → 位置({x},{y}) 尺寸({w}×{h})");
    (x, y, w, h)
}

fn restore_window_state(window: &WebviewWindow, x: f64, y: f64, w: f64, h: f64) {
    log_info!("恢复窗口状态 → 位置({x},{y}) 尺寸({w}×{h})");
    let _ = window.set_position(PhysicalPosition::new(x, y));
    let _ = window.set_size(PhysicalSize::new(w, h));
}