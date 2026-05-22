use serde::{Deserialize, Serialize};
use crate::models::lyric::{LyricData, LyricLine};

/// 歌手元数据
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct NowPlayingArtist {
    #[serde(skip_serializing_if = "Option::is_none")]
    pub id: Option<serde_json::Value>,
    pub name: String,
}

/// 专辑元数据
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct NowPlayingAlbum {
    #[serde(skip_serializing_if = "Option::is_none")]
    pub id: Option<serde_json::Value>,
    pub name: String,
}

/// 歌曲基本信息
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct NowPlayingTrack {
    pub id: serde_json::Value,
    pub name: String,
    pub artists: serde_json::Value,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub album: Option<serde_json::Value>,
    pub duration: f64,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub cover: Option<String>,
    #[serde(rename = "type", skip_serializing_if = "Option::is_none")]
    pub track_type: Option<String>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub path: Option<String>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub alia: Option<String>,
}

/// 渲染进程 → Rust 后端：完整状态更新
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct NowPlayingUpdatePayload {
    pub track: Option<NowPlayingTrack>,
    pub lyric: Vec<LyricLine>,
    pub source: Option<LyricData>,
}

/// Rust 后端 → 窗口：当前播放完整快照
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct NowPlayingSnapshot {
    pub track: Option<NowPlayingTrack>,
    pub lyric: Vec<LyricLine>,
    pub source: Option<LyricData>,
    pub position: f64,
    pub playing: bool,
    #[serde(rename = "sendTimestamp")]
    pub send_timestamp: u64,
}

/// Rust 后端 → 窗口：播放位置锚点
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct NowPlayingPositionSync {
    pub position: f64,
    pub playing: bool,
    #[serde(rename = "sendTimestamp")]
    pub send_timestamp: u64,
}