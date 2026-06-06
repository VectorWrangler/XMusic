use std::sync::atomic::{AtomicBool, Ordering};
use std::sync::LazyLock;
use std::thread;
use std::time::Duration;

use tauri::{AppHandle, Manager, WebviewUrl, Window};

use crate::constants::{events, window_labels};
use crate::utils::broadcast;
use crate::windows::common::{self, WindowConfig};

/// 悬停监控线程的运行标志 — close 时设为 false 让线程自行退出
static HOVER_MONITOR_RUNNING: LazyLock<AtomicBool> = LazyLock::new(|| AtomicBool::new(false));

fn config() -> WindowConfig {
    WindowConfig {
        label: window_labels::DESKTOP_LYRIC,
        url: WebviewUrl::App("/windows/desktop_lyric/index.html".into()),
        min_width: 600.0,
        min_height: 100.0,
        max_width: 1920.0,
        max_height: 450.0,
        default_x: 200.0,
        default_y: 200.0,
        default_width: 800.0,
        default_height: 80.0,
        decorations: Some(false),
        transparent: Some(true),
        shadow: Some(false),
        disable_snap: true,
        skip_taskbar: true,
        closable: false,
        always_on_top: true,
        ..Default::default()
    }
}

pub async fn open(app: &AppHandle) -> Result<(), String> {
    let result = common::open(app, config()).await;

    // 窗口打开后启动悬停监控（确保旧线程已退出，再启动新线程）
    if result.is_ok() {
        HOVER_MONITOR_RUNNING.store(false, Ordering::SeqCst);
        // 给旧线程一个机会退出
        thread::sleep(Duration::from_millis(60));
        HOVER_MONITOR_RUNNING.store(true, Ordering::SeqCst);
        start_hover_monitoring(app);
    }

    result
}

pub fn close(app: &AppHandle) -> Result<(), String> {
    // 先停监控线程，再关窗口 — 避免线程访问已销毁的窗口
    HOVER_MONITOR_RUNNING.store(false, Ordering::SeqCst);
    common::close(app, &config())
}

pub fn set_mouse_ignore(window: &Window, ignore: bool) -> Result<(), String> {
    if let Some(lyric_window) = window.get_webview_window(window_labels::DESKTOP_LYRIC) {
        lyric_window.set_ignore_cursor_events(ignore).map_err(|e| e.to_string())?;
        Ok(())
    } else {
        Err("Desktop lyric window not found".into())
    }
}

// 启动鼠标悬停监控（受 HOVER_MONITOR_RUNNING 控制，close 时线程自行退出）
fn start_hover_monitoring(app: &AppHandle) {
    let app_handle = app.clone();

    thread::spawn(move || {
        let mut prev_inside = false;
        let label = window_labels::DESKTOP_LYRIC;

        while HOVER_MONITOR_RUNNING.load(Ordering::SeqCst) {
            thread::sleep(Duration::from_millis(50)); // ~20fps

            if let Some(window) = app_handle.get_webview_window(label) {
                // 获取鼠标位置
                if let Ok(cursor_pos) = window.cursor_position() {
                    // 获取窗口位置和大小
                    if let Ok(outer_pos) = window.outer_position() {
                        if let Ok(outer_size) = window.outer_size() {
                            let inside = cursor_pos.x >= outer_pos.x as f64
                                && cursor_pos.x <= (outer_pos.x + outer_size.width as i32) as f64
                                && cursor_pos.y >= outer_pos.y as f64
                                && cursor_pos.y <= (outer_pos.y + outer_size.height as i32) as f64;

                            if inside != prev_inside {
                                prev_inside = inside;

                                // 只发送事件，不控制鼠标穿透
                                broadcast::emit_to(
                                    &app_handle,
                                    label,
                                    events::DESKTOP_LYRIC_HOVER,
                                    inside,
                                );
                            }
                        }
                    }
                }
            }
        }
    });
}