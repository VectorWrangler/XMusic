use log::{error, info};
use tauri::{AppHandle, Manager, WebviewUrl, WebviewWindow, WebviewWindowBuilder, WindowEvent};
use tauri_plugin_store::StoreExt;

use crate::constants::store_files;
use crate::utils::window_utils;

const WINDOW_STATE_FILE: &str = store_files::WINDOW_STATE;

#[derive(Clone)]
pub struct WindowConfig {
    pub label: &'static str,
    pub url: WebviewUrl,
    pub min_width: f64,
    pub min_height: f64,
    pub max_width: f64,
    pub max_height: f64,
    pub default_x: f64,
    pub default_y: f64,
    pub default_width: f64,
    pub default_height: f64,
    pub decorations: Option<bool>,
    pub transparent: Option<bool>,
    pub shadow: Option<bool>,
    pub disable_snap: bool,
    pub maximizable: bool,
    pub closable: bool,
    pub resizable: bool,
    pub always_on_top: bool,
    pub focused: bool,
    pub skip_taskbar: bool,
}

impl Default for WindowConfig {
    fn default() -> Self {
        Self {
            label: "",
            url: WebviewUrl::App("".into()),
            min_width: 400.0,
            min_height: 200.0,
            max_width: 1920.0,
            max_height: 1080.0,
            default_x: 200.0,
            default_y: 200.0,
            default_width: 800.0,
            default_height: 600.0,
            decorations: Some(true),
            transparent: Some(false),
            shadow: Some(true),
            disable_snap: false,
            maximizable: false,
            closable: false,
            resizable: true,
            always_on_top: false,
            focused: false,
            skip_taskbar: false,
        }
    }
}

pub async fn open(app: &AppHandle, config: WindowConfig) -> Result<(), String> {
    info!(target: config.label, "打开窗口");

    if let Some(window) = app.get_webview_window(config.label) {
        window.show().map_err(|e| format!("显示失败：{e}"))?;
        refocus_main(app);
        info!(target: config.label, "窗口已存在, 恢复显示");
        return Ok(());
    }

    let (x, y, w, h) = load_state(app, &config).await;
    let window = create_window(app, &config, x, y, w, h)?;

    #[cfg(target_os = "windows")]
    if config.disable_snap {
        window_utils::disable_snap(&window);
    }

    on_close_save(app, &window, config.clone());

    window.show().map_err(|e| format!("显示失败: {e}"))?;
    refocus_main(app);

    info!(target: config.label, "窗口创建完成");
    Ok(())
}

pub async fn load_state(app: &AppHandle, config: &WindowConfig) -> (f64, f64, f64, f64) {
    info!(target: config.label, "读取窗口保存状态");

    let store = match app.store(WINDOW_STATE_FILE) {
        Ok(s) => s,
        Err(e) => {
            error!(target: config.label, "读取 Store 失败: {}", e);
            return (
                config.default_x,
                config.default_y,
                config.default_width,
                config.default_height,
            );
        }
    };

    let s = store.get(config.label);
    let x = s
        .as_ref()
        .and_then(|v| v.get("x"))
        .and_then(|v| v.as_f64())
        .unwrap_or(config.default_x);
    let y = s
        .as_ref()
        .and_then(|v| v.get("y"))
        .and_then(|v| v.as_f64())
        .unwrap_or(config.default_y);
    let w = s
        .as_ref()
        .and_then(|v| v.get("width"))
        .and_then(|v| v.as_f64())
        .unwrap_or(config.default_width);
    let h = s
        .as_ref()
        .and_then(|v| v.get("height"))
        .and_then(|v| v.as_f64())
        .unwrap_or(config.default_height);

    info!(target: config.label, "读取完成 → 位置({x},{y}) 尺寸({w}×{h})");
    (x, y, w, h)
}

pub async fn save_state(
    app: &AppHandle,
    config: &WindowConfig,
    x: f64,
    y: f64,
    width: f64,
    height: f64,
) {
    info!(target: config.label, "保存窗口状态: 位置({:.0}, {:.0})  尺寸({:.0} × {:.0})", x, y, width, height);

    let store = match app.store(WINDOW_STATE_FILE) {
        Ok(s) => s,
        Err(e) => {
            error!(target: config.label, "无法打开 Store: {}", e);
            return;
        }
    };

    store.set(
        config.label,
        serde_json::json!({ "x": x, "y": y, "width": width, "height": height }),
    );

    if let Err(e) = store.save() {
        error!(target: config.label, "保存失败: {}", e);
    } else {
        info!(target: config.label, "窗口状态已保存");
    }
}

pub fn refocus_main(app: &AppHandle) {
    if let Some(main) = app.get_webview_window("main") {
        let _ = main.set_focus();
    }
}

pub fn close(app: &AppHandle, config: &WindowConfig) -> Result<(), String> {
    if let Some(window) = app.get_webview_window(config.label) {
        window.close().map_err(|e| format!("关闭失败: {e}"))?;
        info!(target: config.label, "窗口已关闭");
    }
    Ok(())
}

fn create_window(
    app: &AppHandle,
    config: &WindowConfig,
    x: f64,
    y: f64,
    w: f64,
    h: f64,
) -> Result<WebviewWindow, String> {
    let mut builder = WebviewWindowBuilder::new(app, config.label, config.url.clone())
        .visible(false)
        .position(x, y)
        .inner_size(w, h)
        .min_inner_size(config.min_width, config.min_height)
        .max_inner_size(config.max_width, config.max_height)
        .maximizable(config.maximizable)
        .closable(config.closable)
        .resizable(config.resizable)
        .always_on_top(config.always_on_top)
        .focused(config.focused)
        .skip_taskbar(config.skip_taskbar);

    if let Some(decorations) = config.decorations {
        builder = builder.decorations(decorations);
    }
    if let Some(transparent) = config.transparent {
        builder = builder.transparent(transparent);
    }
    if let Some(shadow) = config.shadow {
        builder = builder.shadow(shadow);
    }

    let window = builder.build().map_err(|e| format!("创建窗口失败: {e}"))?; // 注意：这里已经是 WebviewWindow 了

    if !config.maximizable {
        let _ = window.set_maximizable(false);
    }

    Ok(window) // 返回 window
}

fn on_close_save(app: &AppHandle, window: &WebviewWindow, config: WindowConfig) {
    let app_clone = app.clone();
    let window_clone = window.clone();

    window.on_window_event(move |event| {
        if let WindowEvent::CloseRequested { .. } = event {
            if let Ok(pos) = window_clone.outer_position() {
                if let Ok(size) = window_clone.inner_size() {
                    let app = app_clone.clone();
                    let cfg = config.clone();
                    let x = pos.x as f64;
                    let y = pos.y as f64;
                    let w = size.width as f64;
                    let h = size.height as f64;
                    tauri::async_runtime::spawn(async move {
                        save_state(&app, &cfg, x, y, w, h).await;
                    });
                }
            }
        }
    });
}
