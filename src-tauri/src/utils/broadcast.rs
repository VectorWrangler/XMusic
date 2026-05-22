// src/utils/broadcast.rs

use tauri::{AppHandle, Emitter};
use log::error;

/// 向指定标签的窗口发送事件
///
/// # 参数
/// - `app`: Tauri 应用句柄
/// - `label`: 目标窗口标签，如 `"main"`, `"desktop_lyric"`
/// - `event`: 事件名称，如 `"now-playing-lyric-change"`
/// - `payload`: 事件负载数据，需实现 `Serialize + Clone`
///
/// # 示例
/// ```ignore
/// broadcast::emit_to(&app, "desktop_lyric", "my-event", &data);
/// ```
pub fn emit_to(app: &AppHandle, label: &str, event: &str, payload: impl serde::Serialize + Clone) {
    let payload_value = serde_json::to_value(&payload).unwrap_or_default();
    if let Err(e) = app.emit_to(label, event, payload_value) {
        error!(target: "broadcast", "广播事件 {} 到 {} 失败: {}", event, label, e);
    }
}

/// 向所有窗口广播事件
///
/// # 参数
/// - `app`: Tauri 应用句柄
/// - `event`: 事件名称
/// - `payload`: 事件负载数据，需实现 `Serialize + Clone`
///
/// # 注意
/// 如果只需要通知特定窗口，优先使用 [`emit_to`] 以减少不必要的广播开销。
///
/// # 示例
/// ```ignore
/// broadcast::emit_all(&app, "app-wide-event", &data);
/// ```
pub fn emit_all(app: &AppHandle, event: &str, payload: impl serde::Serialize + Clone) {
    let payload_value = serde_json::to_value(&payload).unwrap_or_default();
    if let Err(e) = app.emit(event, payload_value) {
        error!(target: "broadcast", "广播事件 {} 失败: {}", event, e);
    }
}