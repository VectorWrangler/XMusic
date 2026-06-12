use std::sync::Mutex;
use tauri::AppHandle;

use super::menu::get_title_item;

static CURRENT_TITLE: Mutex<String> = Mutex::new(String::new());

pub fn update_title(_app: &AppHandle, text: &str) {
    {
        let mut current = match CURRENT_TITLE.lock() {
            Ok(c) => c,
            Err(_) => return,
        };
        if *current == text {
            return;
        }
        *current = text.to_string();
    }

    if let Some(item) = get_title_item() {
        let _ = item.set_text(text);
    }
}