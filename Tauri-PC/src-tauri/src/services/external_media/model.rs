use serde::{Deserialize, Serialize};

/// 系统媒体控件事件类型
#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub enum SystemMediaEventType {
    Play,
    Pause,
    Stop,
    NextSong,
    PreviousSong,
    ToggleShuffle,
    ToggleRepeat,
    SetRate,
    SetVolume,
    /// 绝对位置，毫秒
    Seek,
}

/// 系统媒体控件事件（从 OS 发往前端）
#[derive(Debug, Clone, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct SystemMediaEvent {
    #[serde(rename = "type")]
    pub type_: SystemMediaEventType,
    pub position_ms: Option<f64>,
    pub rate: Option<f64>,
    pub volume: Option<f64>,
}

impl SystemMediaEvent {
    pub const fn new(t: SystemMediaEventType) -> Self {
        Self {
            type_: t,
            position_ms: None,
            rate: None,
            volume: None,
        }
    }

    pub const fn seek(pos: f64) -> Self {
        Self {
            type_: SystemMediaEventType::Seek,
            position_ms: Some(pos),
            rate: None,
            volume: None,
        }
    }

    pub const fn set_rate(rate: f64) -> Self {
        Self {
            type_: SystemMediaEventType::SetRate,
            position_ms: None,
            rate: Some(rate),
            volume: None,
        }
    }

    #[cfg_attr(not(target_os = "linux"), allow(dead_code))]
    pub const fn set_volume(volume: f64) -> Self {
        Self {
            type_: SystemMediaEventType::SetVolume,
            position_ms: None,
            rate: None,
            volume: Some(volume),
        }
    }
}

/// 歌曲元数据（内部表示）
#[derive(Debug, Clone, PartialEq, Serialize, Deserialize)]
pub struct MetadataPayload {
    pub song_name: String,
    pub author_name: String,
    pub album_name: String,
    pub cover_data: Option<Vec<u8>>,
    pub original_cover_url: Option<String>,
    pub ncm_id: Option<i64>,
    pub duration: Option<f64>,
}

/// 歌曲元数据（从前端命令接收）
#[derive(Debug, Clone, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct MetadataParam {
    pub song_name: String,
    pub author_name: String,
    pub album_name: String,
    pub cover_data: Option<Vec<u8>>,
    pub original_cover_url: Option<String>,
    pub ncm_id: Option<i64>,
    pub duration: Option<f64>,
}

impl From<MetadataParam> for MetadataPayload {
    fn from(param: MetadataParam) -> Self {
        Self {
            song_name: param.song_name,
            author_name: param.author_name,
            album_name: param.album_name,
            cover_data: param.cover_data,
            original_cover_url: param.original_cover_url,
            ncm_id: param.ncm_id,
            duration: param.duration,
        }
    }
}

/// 播放状态枚举
#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub enum PlaybackStatus {
    Playing,
    Paused,
}

/// 重复模式枚举
#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub enum RepeatMode {
    None,
    Track,
    List,
}

/// 播放状态负载
#[derive(Debug, Clone, Copy, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct PlayStatePayload {
    pub status: PlaybackStatus,
}

/// 时间线负载，单位毫秒
#[derive(Debug, Clone, Copy, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct TimelinePayload {
    pub current_time: f64,
    pub total_time: f64,
    pub seeked: Option<bool>,
}

/// 播放模式负载
#[derive(Debug, Clone, Copy, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct PlayModePayload {
    pub is_shuffling: bool,
    pub repeat_mode: RepeatMode,
}
