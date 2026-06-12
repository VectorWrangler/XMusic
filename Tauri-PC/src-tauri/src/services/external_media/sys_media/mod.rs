use std::sync::OnceLock;

use anyhow::Result;

use crate::services::external_media::model::{
    MetadataPayload, PlayModePayload, PlayStatePayload, SystemMediaEvent, TimelinePayload,
};

/// 全局事件回调 — 各平台 impl 收到 OS 媒体按键时调用此回调
/// 由 external_media/mod.rs 的 init() 负责设置
pub(crate) static SYSTEM_MEDIA_CALLBACK: OnceLock<Box<dyn Fn(SystemMediaEvent) + Send + Sync>> =
    OnceLock::new();

/// 跨平台系统媒体控制接口
pub trait SystemMediaControls: Send + Sync {
    fn initialize(&self) -> Result<()>;
    fn enable(&self) -> Result<()>;
    fn disable(&self) -> Result<()>;
    fn shutdown(&self) -> Result<()>;
    fn update_metadata(&self, payload: MetadataPayload);
    fn update_playback_status(&self, payload: PlayStatePayload);
    fn update_playback_rate(&self, rate: f64);
    fn update_volume(&self, volume: f64);
    fn update_timeline(&self, payload: TimelinePayload);
    fn update_play_mode(&self, payload: PlayModePayload);
}

#[cfg(target_os = "windows")]
pub(crate) mod windows;

#[cfg(target_os = "linux")]
pub(crate) mod linux;

#[cfg(target_os = "macos")]
pub(crate) mod macos;

static CONTROLS: OnceLock<Box<dyn SystemMediaControls>> = OnceLock::new();

pub(crate) fn get_platform_controls() -> &'static dyn SystemMediaControls {
    CONTROLS.get_or_init(|| {
        #[cfg(target_os = "windows")]
        {
            Box::new(windows::WindowsImpl::new())
        }

        #[cfg(target_os = "linux")]
        {
            Box::new(linux::LinuxImpl::new())
        }

        #[cfg(target_os = "macos")]
        {
            Box::new(macos::MacosImpl::new())
        }

        #[cfg(not(any(target_os = "windows", target_os = "linux", target_os = "macos")))]
        {
            Box::new(NoOpControls)
        }
    })
    .as_ref()
}

struct NoOpControls;

impl SystemMediaControls for NoOpControls {
    fn initialize(&self) -> Result<()> {
        Ok(())
    }
    fn enable(&self) -> Result<()> {
        Ok(())
    }
    fn disable(&self) -> Result<()> {
        Ok(())
    }
    fn shutdown(&self) -> Result<()> {
        Ok(())
    }
    fn update_metadata(&self, _: MetadataPayload) {}
    fn update_playback_status(&self, _: PlayStatePayload) {}
    fn update_playback_rate(&self, _: f64) {}
    fn update_volume(&self, _: f64) {}
    fn update_timeline(&self, _: TimelinePayload) {}
    fn update_play_mode(&self, _: PlayModePayload) {}
}
