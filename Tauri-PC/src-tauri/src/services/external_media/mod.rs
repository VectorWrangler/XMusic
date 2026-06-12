//! 系统媒体控制集成服务
//!
//! 将当前播放信息同步到操作系统的媒体控制中心（Windows SMTC / macOS NowPlaying / Linux MPRIS），
//! 并接收来自系统媒体控件的按键事件（播放/暂停/上一首/下一首等），通过 Tauri 事件发往前端。

use std::sync::OnceLock;

use log::info;
use tauri::{AppHandle, Emitter};

use crate::services::external_media::model::{
    MetadataParam, MetadataPayload, PlayModePayload, PlayStatePayload, SystemMediaEvent,
    TimelinePayload,
};
use crate::services::external_media::sys_media::{
    SYSTEM_MEDIA_CALLBACK, get_platform_controls,
};

pub(crate) mod cover_cache;
pub(crate) mod model;
pub(crate) mod sys_media;

/// 保存 AppHandle，用于 emit 事件到前端
static APP_HANDLE: OnceLock<AppHandle> = OnceLock::new();

/// 初始化系统媒体控制服务
///
/// * 设置全局事件回调（OS 按键 → Tauri 事件）
/// * 初始化平台媒体控件
pub fn init(app: &AppHandle) -> Result<(), String> {
    info!("正在初始化外部媒体集成服务");

    // 保存 AppHandle 供事件使用
    let _ = APP_HANDLE.set(app.clone());

    // 设置全局回调：收到事件 → emit 到前端
    let handle = app.clone();
    let _ = SYSTEM_MEDIA_CALLBACK.set(Box::new(move |event: SystemMediaEvent| {
        let _ = handle.emit("system-media-event", &event);
    }));

    // 初始化平台媒体控件
    get_platform_controls()
        .initialize()
        .map_err(|e| format!("初始化系统媒体控件失败: {e}"))?;

    info!("外部媒体集成服务初始化完成");
    Ok(())
}

/// 关闭系统媒体控制服务
pub fn shutdown() {
    info!("正在关闭外部媒体集成服务");
    get_platform_controls().shutdown().ok();
}

/// 启用系统媒体控件
pub fn enable() -> Result<(), String> {
    get_platform_controls()
        .enable()
        .map_err(|e| format!("启用系统媒体控件失败: {e}"))
}

/// 禁用系统媒体控件
pub fn disable() -> Result<(), String> {
    get_platform_controls()
        .disable()
        .map_err(|e| format!("禁用系统媒体控件失败: {e}"))
}

/// 更新歌曲元数据
pub fn update_metadata(payload: MetadataParam) {
    let internal = MetadataPayload::from(payload);
    get_platform_controls().update_metadata(internal);
}

/// 更新播放状态
pub fn update_play_state(payload: PlayStatePayload) {
    get_platform_controls().update_playback_status(payload);
}

/// 更新播放速率
pub fn update_playback_rate(rate: f64) {
    get_platform_controls().update_playback_rate(rate);
}

/// 更新音量
pub fn update_volume(volume: f64) {
    get_platform_controls().update_volume(volume);
}

/// 更新进度信息
pub fn update_timeline(payload: TimelinePayload) {
    get_platform_controls().update_timeline(payload);
}

/// 更新播放模式（循环/随机）
pub fn update_play_mode(payload: PlayModePayload) {
    get_platform_controls().update_play_mode(payload);
}
