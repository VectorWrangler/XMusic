use tauri::{AppHandle, WebviewUrl};
use crate::constants::window_labels;
use crate::windows::common::{self, WindowConfig};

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
        ..Default::default()
    }
}

pub async fn open(app: &AppHandle) -> Result<(), String> {
    common::open(app, config()).await
}

pub fn close(app: &AppHandle) -> Result<(), String> {
    common::close(app, &config())
}