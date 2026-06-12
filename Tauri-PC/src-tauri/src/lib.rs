// src-tauri/src/lib.rs

use tauri::Manager;
use crate::commands::windows::{
    open_lyrics_sync_test_window,
    close_lyrics_sync_test_window,
    open_desktop_lyric_window,
    close_desktop_lyric_window,
    set_desktop_lyric_mouse_ignore,
};
use crate::commands::player_state::{
    update_now_playing,
    sync_now_playing_position,
    request_now_playing_snapshot,
};
use crate::commands::external_media::{
    external_media_init,
    external_media_shutdown,
    external_media_enable,
    external_media_disable,
    external_media_update_metadata,
    external_media_update_play_state,
    external_media_update_playback_rate,
    external_media_update_volume,
    external_media_update_timeline,
    external_media_update_play_mode,
};
use crate::commands::local_music::{scan_local_music, read_local_lyric};
use crate::constants::window_labels;
use crate::tray::create_tray;

mod commands;
mod constants;
mod models;
mod windows;
mod utils;
mod tray;
mod services;

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .setup(|app| {
            // 创建托盘
            create_tray(app.handle())?;
            // 获取主窗口
            if let Some(main_window) = app.get_webview_window(window_labels::MAIN) {
                let app_handle = app.handle().clone();
                main_window.on_window_event(move |event| {
                    if let tauri::WindowEvent::CloseRequested { .. } = event {
                        if let Some(lyric) = app_handle.get_webview_window(window_labels::SYNC_PLAYER_STATE_TEST) {
                            let _ = lyric.destroy();
                        }
                        app_handle.exit(0);
                    }
                });
            }
            Ok(())
        })
        .plugin(tauri_plugin_http::init())
        .plugin(tauri_plugin_dialog::init())
        .plugin(tauri_plugin_opener::init())
        .plugin(tauri_plugin_store::Builder::default().build())
        .invoke_handler(tauri::generate_handler![
            // windows
            open_lyrics_sync_test_window,
            close_lyrics_sync_test_window,
            open_desktop_lyric_window,
            close_desktop_lyric_window,
            set_desktop_lyric_mouse_ignore,
            // sync_play_state
            update_now_playing,
            sync_now_playing_position,
            request_now_playing_snapshot,
            // external_media
            external_media_init,
            external_media_shutdown,
            external_media_enable,
            external_media_disable,
            external_media_update_metadata,
            external_media_update_play_state,
            external_media_update_playback_rate,
            external_media_update_volume,
            external_media_update_timeline,
            external_media_update_play_mode,
            // local_music
            scan_local_music,
            read_local_lyric,
        ])
        .run(tauri::generate_context!())
        .expect("error while running tauri application");
}
