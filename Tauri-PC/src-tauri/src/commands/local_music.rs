use crate::services::local_music::{self, LocalSong};

#[tauri::command]
pub async fn scan_local_music(paths: Vec<String>) -> Result<Vec<LocalSong>, String> {
    Ok(local_music::scan_directories(&paths))
}

#[tauri::command]
pub async fn read_local_lyric(path: String) -> Result<String, String> {
    Ok(local_music::read_lyric(&path))
}
