use tauri::AppHandle;

use crate::services::external_media;
use crate::services::external_media::model::{
    MetadataParam, PlayModePayload, PlayStatePayload, TimelinePayload,
};

#[tauri::command]
pub fn external_media_init(app: AppHandle) -> Result<(), String> {
    external_media::init(&app)
}

#[tauri::command]
pub fn external_media_shutdown() -> Result<(), String> {
    external_media::shutdown();
    Ok(())
}

#[tauri::command]
pub fn external_media_enable() -> Result<(), String> {
    external_media::enable()
}

#[tauri::command]
pub fn external_media_disable() -> Result<(), String> {
    external_media::disable()
}

#[tauri::command]
pub fn external_media_update_metadata(payload: MetadataParam) -> Result<(), String> {
    external_media::update_metadata(payload);
    Ok(())
}

#[tauri::command]
pub fn external_media_update_play_state(payload: PlayStatePayload) -> Result<(), String> {
    external_media::update_play_state(payload);
    Ok(())
}

#[tauri::command]
pub fn external_media_update_playback_rate(rate: f64) -> Result<(), String> {
    external_media::update_playback_rate(rate);
    Ok(())
}

#[tauri::command]
pub fn external_media_update_volume(volume: f64) -> Result<(), String> {
    external_media::update_volume(volume);
    Ok(())
}

#[tauri::command]
pub fn external_media_update_timeline(payload: TimelinePayload) -> Result<(), String> {
    external_media::update_timeline(payload);
    Ok(())
}

#[tauri::command]
pub fn external_media_update_play_mode(payload: PlayModePayload) -> Result<(), String> {
    external_media::update_play_mode(payload);
    Ok(())
}
