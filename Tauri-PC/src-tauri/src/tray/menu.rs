// src/tray/menu.rs

use std::sync::Mutex;
use tauri::{
    menu::{MenuBuilder, MenuItem, MenuItemBuilder},
    tray::TrayIconBuilder,
    AppHandle, Manager,
};

static TRAY_TITLE_ITEM: Mutex<Option<MenuItem<tauri::Wry>>> = Mutex::new(None);

pub fn create_tray(app: &AppHandle) -> tauri::Result<()> {
    let title_item = MenuItemBuilder::with_id("tray_title", "未在播放")
        .enabled(false)
        .build(app)?;

    // 保存引用
    if let Ok(mut item) = TRAY_TITLE_ITEM.lock() {
        *item = Some(title_item.clone());
    }

    let show = MenuItemBuilder::with_id("show", "显示主窗口").build(app)?;
    let quit = MenuItemBuilder::with_id("quit", "退出").build(app)?;

    let menu = MenuBuilder::new(app)
        .item(&title_item)
        .separator()
        .item(&show)
        .item(&quit)
        .build()?;

    let _tray = TrayIconBuilder::new()
        .icon(app.default_window_icon().cloned().unwrap())
        .menu(&menu)
        .tooltip("XMusic")
        .on_menu_event(|app, event| match event.id().as_ref() {
            "show" => {
                if let Some(window) = app.get_webview_window("main") {
                    let _ = window.show();
                    let _ = window.set_focus();
                }
            }
            "quit" => {
                app.exit(0);
            }
            _ => {}
        })
        .build(app)?;

    Ok(())
}

pub fn get_title_item() -> Option<MenuItem<tauri::Wry>> {
    TRAY_TITLE_ITEM.lock().ok().and_then(|i| i.clone())
}