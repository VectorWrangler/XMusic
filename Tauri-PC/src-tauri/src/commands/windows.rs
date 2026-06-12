// src/commands/window.rs

use tauri::{AppHandle, Window};
use crate::windows::sync_player_state_test;
use crate::windows::desktop_lyric;

#[tauri::command]
pub async fn open_lyrics_sync_test_window(app: AppHandle) -> Result<(), String> {
    sync_player_state_test::open(&app).await
}

#[tauri::command]
pub fn close_lyrics_sync_test_window(app: AppHandle) -> Result<(), String> {
    sync_player_state_test::close(&app)
}

#[tauri::command]
pub async fn open_desktop_lyric_window(app: AppHandle) -> Result<(), String> {
    desktop_lyric::open(&app).await
}

#[tauri::command]
pub fn close_desktop_lyric_window(app: AppHandle) -> Result<(), String> {
    desktop_lyric::close(&app)
}

#[tauri::command]
pub fn set_desktop_lyric_mouse_ignore(window: Window, ignore: bool) -> Result<(), String> {
    desktop_lyric::set_mouse_ignore(&window, ignore)
}