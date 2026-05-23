use tauri::AppHandle;

use crate::models::now_playing::{NowPlayingSnapshot, NowPlayingUpdatePayload};
use crate::services::player_state;

#[tauri::command]
pub async fn update_now_playing(
    app: AppHandle,
    payload: NowPlayingUpdatePayload,
) -> Result<(), String> {
    player_state::update(&app, payload).await
}

#[tauri::command]
pub async fn sync_now_playing_position(
    app: AppHandle,
    position: f64,
    playing: bool,
) -> Result<(), String> {
    player_state::sync_position(&app, position, playing).await
}

#[tauri::command]
pub async fn request_now_playing_snapshot() -> Result<NowPlayingSnapshot, String> {
    player_state::get_snapshot().await
}