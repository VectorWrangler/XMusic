// src/commands/window.rs

use tauri::AppHandle;
use crate::windows::sync_player_state_test;

#[tauri::command]
pub async fn open_lyrics_sync_test_window(app: AppHandle) -> Result<(), String> {
    sync_player_state_test::open(&app).await
}

#[tauri::command]
pub fn close_lyrics_sync_test_window(app: AppHandle) -> Result<(), String> {
    sync_player_state_test::close(&app)
}