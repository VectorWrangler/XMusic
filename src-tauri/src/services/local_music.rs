use lofty::prelude::*;
use lofty::probe::Probe;
use serde::{Deserialize, Serialize};
use std::path::Path;
use walkdir::WalkDir;

const AUDIO_EXTENSIONS: &[&str] = &[
    "mp3", "flac", "wav", "ogg", "m4a", "aac", "wma", "ape", "opus", "aiff", "dsf", "dff",
];

/// 扫描结果的单首歌曲
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct LocalSong {
    pub path: String,
    pub name: String,
    pub artist: String,
    pub album: String,
    pub duration: u32, // 秒
    pub size: u64,     // 字节
}

/// 扫描目录，返回找到的所有音频文件信息
pub fn scan_directories(paths: &[String]) -> Vec<LocalSong> {
    log::info!("开始扫描本地音乐目录: {:?}", paths);
    let mut songs = Vec::new();

    for dir_path in paths {
        let path = Path::new(dir_path);
        if !path.exists() || !path.is_dir() {
            log::warn!("跳过无效目录: {}", dir_path);
            continue;
        }

        for entry in WalkDir::new(path)
            .follow_links(true)
            .into_iter()
            .filter_map(|e| e.ok())
        {
            let entry_path = entry.path();
            if !entry_path.is_file() {
                continue;
            }

            let ext = entry_path
                .extension()
                .and_then(|e| e.to_str())
                .map(|e| e.to_lowercase())
                .unwrap_or_default();

            if !AUDIO_EXTENSIONS.contains(&ext.as_str()) {
                continue;
            }

            let file_path = entry_path.to_string_lossy().to_string();
            let (name, artist, album, duration) = extract_metadata(entry_path);
            let size = entry.metadata().map(|m| m.len()).unwrap_or(0);

            songs.push(LocalSong {
                path: file_path,
                name,
                artist,
                album,
                duration,
                size,
            });
        }
    }

    log::info!("本地音乐扫描完成，共 {} 首", songs.len());
    songs
}

/// 按需读取单曲的内嵌歌词
pub fn read_lyric(file_path: &str) -> String {
    let path = Path::new(file_path);
    let tagged = match Probe::open(path).and_then(|p| p.read()) {
        Ok(t) => t,
        Err(e) => {
            log::warn!("无法读取文件标签: {} ({})", file_path, e);
            return String::new();
        }
    };

    let tag = match tagged.primary_tag().or_else(|| tagged.first_tag()) {
        Some(t) => t,
        None => return String::new(),
    };

    let lyric = tag
        .get_string(&ItemKey::Lyrics)
        .unwrap_or_default()
        .to_string();

    if !lyric.is_empty() {
        log::info!(
            "按需读取歌词: {} ({} 字)",
            file_path,
            lyric.chars().count()
        );
    }

    lyric
}

/// 提取音频文件的元数据（不含歌词，提升扫描速度）
fn extract_metadata(path: &Path) -> (String, String, String, u32) {
    let fallback_name = path
        .file_stem()
        .and_then(|s| s.to_str())
        .unwrap_or("未知歌曲")
        .to_string();

    let tagged = match Probe::open(path) {
        Ok(probe) => match probe.read() {
            Ok(tagged) => tagged,
            Err(_) => {
                return (fallback_name, String::new(), String::new(), 0);
            }
        },
        Err(_) => {
            return (fallback_name, String::new(), String::new(), 0);
        }
    };

    let tag = match tagged.primary_tag() {
        Some(t) => t,
        None => match tagged.first_tag() {
            Some(t) => t,
            None => {
                let duration = tagged.properties().duration().as_secs() as u32;
                return (fallback_name, String::new(), String::new(), duration);
            }
        },
    };

    let name = tag.title().map(|t| t.to_string()).unwrap_or(fallback_name);
    let artist = tag.artist().map(|a| a.to_string()).unwrap_or_default();
    let album = tag.album().map(|a| a.to_string()).unwrap_or_default();
    let duration = tagged.properties().duration().as_secs() as u32;

    (name, artist, album, duration)
}
