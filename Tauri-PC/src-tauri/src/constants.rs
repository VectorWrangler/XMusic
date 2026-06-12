/// 窗口标签常量
pub mod window_labels {
    /// 主窗口标签
    pub const MAIN: &str = "main";
    /// 桌面歌词窗口标签
    pub const DESKTOP_LYRIC: &str = "desktop_lyric";
    /// 播放状态同步测试窗口标签
    pub const SYNC_PLAYER_STATE_TEST: &str = "sync_player_state_test";
}

pub mod events {
    pub const DESKTOP_LYRIC_HOVER: &str = "desktop_lyric_hover";
}

/// Store 文件名常量
pub mod store_files {
    /// 窗口状态持久化文件
    pub const WINDOW_STATE: &str = "window_state.json";
}

/// 日志 Target 常量
pub mod log_targets {
    /// 桌面歌词模块日志
    pub const DESKTOP_LYRIC: &str = "desktop_lyric";
    /// 播放状态同步日志
    pub const SYNC_PLAYER_STATE: &str = "sync_player_state";
}