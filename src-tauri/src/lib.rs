// src-tauri/src/lib.rs

use tauri::Manager;
use crate::commands::windows::{
    close_lyrics_window,
    open_lyrics_window,
    save_lyric_window_state
};
use crate::constants::window_labels;

mod commands;
mod constants;

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .setup(|app| {
            // 获取主窗口
            if let Some(main_window) = app.get_webview_window(window_labels::MAIN) {
                let app_handle = app.handle().clone();
                main_window.on_window_event(move |event| {
                    if let tauri::WindowEvent::CloseRequested { .. } = event {
                        if let Some(lyric) = app_handle.get_webview_window(window_labels::DESKTOP_LYRIC) {
                            let _ = lyric.destroy();
                        }
                        app_handle.exit(0);
                    }
                });
            }
            Ok(())
        })
        .plugin(tauri_plugin_http::init())
        .plugin(tauri_plugin_opener::init())
        .plugin(tauri_plugin_store::Builder::default().build())
        .invoke_handler(tauri::generate_handler![
            open_lyrics_window,
            close_lyrics_window,
            save_lyric_window_state,
        ])
        .run(tauri::generate_context!())
        .expect("error while running tauri application");
}
