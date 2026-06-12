use serde::{Deserialize, Serialize};

/// 歌词来源
#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
#[serde(rename_all = "lowercase")]
pub enum LyricSource {
    External,
    Embedded,
    Online,
}

/// 歌词格式
#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
#[serde(rename_all = "lowercase")]
pub enum LyricFormat {
    Ttml,
    Yrc,
    Lrc,
}

/// 歌词数据
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct LyricData {
    pub source: LyricSource,
    pub format: LyricFormat,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub platform: Option<String>,
}

/// 歌词时间片段
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct LyricSpan {
    #[serde(rename = "startTime")]
    pub start_time: f64,
    #[serde(rename = "endTime")]
    pub end_time: f64,
    pub word: String,
}

/// 歌词单词
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct LyricWord {
    #[serde(flatten)]
    pub span: LyricSpan,
    #[serde(rename = "romanWord", skip_serializing_if = "Option::is_none")]
    pub roman_word: Option<String>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub obscene: Option<bool>,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub ruby: Option<Vec<LyricSpan>>,
}

/// 一行歌词
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct LyricLine {
    pub words: Vec<LyricWord>,
    #[serde(rename = "translatedLyric", default)]
    pub translated_lyric: String,
    #[serde(rename = "romanLyric", default)]
    pub roman_lyric: String,
    #[serde(rename = "startTime")]
    pub start_time: f64,
    #[serde(rename = "endTime")]
    pub end_time: f64,
    #[serde(rename = "isBG", default)]
    pub is_bg: bool,
    #[serde(rename = "isDuet", default)]
    pub is_duet: bool,
}