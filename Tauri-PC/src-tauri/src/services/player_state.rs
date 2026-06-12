// src/services/player_state.rs

use std::sync::{LazyLock, Mutex};

use log::{info, warn};
use tauri::AppHandle;

use crate::constants::log_targets;
use crate::constants::window_labels;
use crate::models::now_playing::{
    NowPlayingPositionSync, NowPlayingSnapshot, NowPlayingUpdatePayload,
};
use crate::tray;
use crate::utils::broadcast;

macro_rules! log_info {
    ($($arg:tt)+) => {{ info!(target: log_targets::SYNC_PLAYER_STATE, $($arg)+); }};
}
macro_rules! log_warn {
    ($($arg:tt)+) => {{ warn!(target: log_targets::SYNC_PLAYER_STATE, $($arg)+); }};
}

struct NowPlayingState {
    snapshot: Option<NowPlayingSnapshot>,
}

impl NowPlayingState {
    fn new() -> Self {
        Self { snapshot: None }
    }
}

static NOW_PLAYING: LazyLock<Mutex<NowPlayingState>> =
    LazyLock::new(|| Mutex::new(NowPlayingState::new()));

pub async fn update(app: &AppHandle, payload: NowPlayingUpdatePayload) -> Result<(), String> {
    log_info!(
        "收到播放状态更新: track={}, lyric_lines={}",
        payload.track.is_some(),
        payload.lyric.len()
    );

    let ts = now_ms();
    let snapshot = {
        let mut state = NOW_PLAYING.lock().map_err(|e| e.to_string())?;
        let (position, playing) = state
            .snapshot
            .as_ref()
            .map(|s| (s.position, s.playing))
            .unwrap_or((0.0, false));

        let snap = NowPlayingSnapshot {
            track: payload.track,
            lyric: payload.lyric,
            source: payload.source,
            position,
            playing,
            send_timestamp: ts,
        };
        state.snapshot = Some(snap.clone());
        snap
    };

    broadcast::emit_to(
        app,
        window_labels::DESKTOP_LYRIC,
        "now-playing-lyric-change",
        &snapshot,
    );
    log_info!("播放状态已缓存并广播");

    update_tray_title(app, &snapshot);

    Ok(())
}

pub async fn sync_position(app: &AppHandle, position: f64, playing: bool) -> Result<(), String> {
    log_info!("位置同步: position={:.0}ms, playing={}", position, playing);

    let ts = now_ms();
    let sync = NowPlayingPositionSync {
        position,
        playing,
        send_timestamp: ts,
    };

    {
        let mut state = NOW_PLAYING.lock().map_err(|e| e.to_string())?;
        if let Some(ref mut snap) = state.snapshot {
            snap.position = position;
            snap.playing = playing;
            snap.send_timestamp = ts;
        }
    }

    broadcast::emit_to(
        app,
        window_labels::DESKTOP_LYRIC,
        "now-playing-position-sync",
        &sync,
    );
    // log_info!("当前播放位置已缓存并广播");

    Ok(())
}

pub async fn get_snapshot() -> Result<NowPlayingSnapshot, String> {
    log_info!("请求当前播放快照");

    let state = NOW_PLAYING.lock().map_err(|e| e.to_string())?;
    match &state.snapshot {
        Some(snap) => {
            log_info!(
                "返回快照: track={}, position={:.0}ms",
                snap.track.is_some(),
                snap.position
            );
            Ok(snap.clone())
        }
        None => {
            log_warn!("无可用快照");
            Err("暂无播放信息".into())
        }
    }
}

fn update_tray_title(app: &AppHandle, snapshot: &NowPlayingSnapshot) {
    let title = match &snapshot.track {
        Some(track) => {
            let artists = match &track.artists {
                serde_json::Value::Array(arr) => arr
                    .iter()
                    .filter_map(|a| a.get("name").and_then(|n| n.as_str()))
                    .collect::<Vec<_>>()
                    .join(" / "),
                serde_json::Value::String(s) => s.clone(),
                _ => String::new(),
            };
            format!("{} - {}", track.name, artists)
        }
        None => "未在播放".to_string(),
    };

    tray::update_title(app, &title);
}

fn now_ms() -> u64 {
    std::time::SystemTime::now()
        .duration_since(std::time::UNIX_EPOCH)
        .unwrap_or_default()
        .as_millis() as u64
}