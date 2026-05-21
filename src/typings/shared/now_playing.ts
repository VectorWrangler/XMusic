/**
 * 播放状态总线（NowPlayingService）类型定义（Tauri 适配）
 * 用于：主窗口 → Rust 后端 推送当前播放状态；Rust 后端 → 各歌词窗口 广播
 */
import type { LyricData, LyricLine } from './lyrics'

/** 歌手元数据（与原项目 MetaData 一致） */
export interface NowPlayingArtist {
  id?: number | string
  name: string
}

/** 专辑元数据（与原项目 MetaData 一致） */
export interface NowPlayingAlbum {
  id?: number | string
  name: string
}

/**
 * 歌曲基本信息（IPC 边界上的最小集合）
 * 字段命名贴合原项目 SongType：用 `name` 而非 `title`，artists/album 兼容字符串与数组
 */
export interface NowPlayingTrack {
  /** 歌曲 ID */
  id: number | string
  /** 歌曲名称（对应 SongType.name） */
  name: string
  /** 歌手：可能是 MetaData 数组，也可能是单个字符串 */
  artists: NowPlayingArtist[] | string
  /** 专辑：可能是 MetaData，也可能是单个字符串 */
  album?: NowPlayingAlbum | string
  /** 时长（毫秒） */
  duration: number
  /** 封面 URL */
  cover?: string
  /** 歌曲类型：song / radio / streaming */
  type?: 'song' | 'radio' | 'streaming'
  /** 本地路径（本地歌曲才有） */
  path?: string
  /** 别名（NCM 歌曲常见） */
  alia?: string
}

/** 渲染进程 → Rust 后端：同步当前播放状态（track + 歌词 + 源） */
export interface NowPlayingUpdatePayload {
  track: NowPlayingTrack | null
  lyric: LyricLine[]
  source: LyricData
}

/** Rust 后端 → 窗口：当前播放的完整快照 */
export interface NowPlayingSnapshot {
  track: NowPlayingTrack | null
  lyric: LyricLine[]
  source: LyricData
  position: number
  playing: boolean
  /** 发送时刻的 Rust 端时钟（毫秒时间戳），接收端用于补偿传输延迟 */
  sendTimestamp: number
}

/** Rust 后端 → 窗口：播放位置锚点 */
export interface NowPlayingPositionSync {
  position: number
  playing: boolean
  sendTimestamp: number
}

/**
 * Tauri IPC 通道常量
 * - `invoke` 命令（渲染进程 → Rust 后端）
 * - `listen` 事件（Rust 后端 → 渲染进程）
 */
export const NOW_PLAYING_IPC = {
  // ----- invoke 命令 (渲染进程 → Rust) -----
  /** 渲染进程主动拉取当前播放完整快照 */
  INVOKE_REQUEST_SNAPSHOT: 'request_now_playing_snapshot',

  /** 渲染进程向 Rust 推送完整状态更新（track + lyric + source） */
  INVOKE_UPDATE: 'update_now_playing',

  /** 渲染进程向 Rust 推送播放状态切换（仅 playing 状态） */
  INVOKE_PLAY_STATE: 'set_now_playing_state',

  /** 渲染进程高频推送播放位置（position + playing） */
  INVOKE_POSITION: 'sync_now_playing_position',

  // ----- 事件 (Rust → 渲染进程) -----
  /** 曲目切换（广播给所有歌词窗口） */
  EVENT_TRACK_CHANGE: 'now-playing-track-change',

  /** 歌词内容变化（广播完整快照） */
  EVENT_LYRIC_CHANGE: 'now-playing-lyric-change',

  /** 播放位置锚点同步（广播给所有歌词窗口） */
  EVENT_POSITION_SYNC: 'now-playing-position-sync',
} as const

/*
 * ────────────────────────────────────────────────────────────────
 *  TODO: Tauri Rust 后端需要实现以下功能
 * ────────────────────────────────────────────────────────────────
 *
 * 1. **数据结构定义** (Rust side)
 *    - 定义与上述 TypeScript 类型对应的 Rust 结构体：
 *      - NowPlayingTrack, NowPlayingArtist, NowPlayingAlbum
 *      - NowPlayingSnapshot, NowPlayingUpdatePayload, NowPlayingPositionSync
 *      - LyricLine, LyricData (从 shared 类型中对应)
 *    - 所有结构体需实现 Serialize / Deserialize，用于 JSON 序列化
 *
 * 2. **Tauri 命令 (invoke handler)**
 *    a) `request_now_playing_snapshot() -> Result<NowPlayingSnapshot, String>`
 *       - 返回当前由主窗口推送或后端自行维护的最新播放快照
 *    b) `update_now_playing(payload: NowPlayingUpdatePayload) -> Result<(), String>`
 *       - 接收主窗口推送的完整播放状态，更新内部缓存，并向所有歌词窗口广播 `EVENT_LYRIC_CHANGE`
 *    c) `set_now_playing_state(playing: bool) -> Result<(), String>`
 *       - 仅更新播放状态（播放/暂停），并广播 `EVENT_POSITION_SYNC` 携带最新位置
 *    d) `sync_now_playing_position(position: f64, playing: bool) -> Result<(), String>`
 *       - 接收主窗口高频推送的播放位置，更新内部缓存，并向歌词窗口广播 `EVENT_POSITION_SYNC`
 *         (注意：该命令可能每秒调用多次，需高效处理)
 *
 * 3. **事件广播 (Rust → 前端)**
 *    - `now-playing-track-change`: Payload 为 `NowPlayingSnapshot` (仅 track 变化时广播)
 *    - `now-playing-lyric-change`: Payload 为 `NowPlayingSnapshot` (歌词或曲目变化时广播)
 *    - `now-playing-position-sync`: Payload 为 `NowPlayingPositionSync`
 *    - 使用 `app_handle.emit_to("desktop-lyric", event, payload)` 或
 *      `app_handle.emit(event, payload)` (全局广播)
 *
 * 4. **播放进度来源管理**
 *    - 如果播放器在主窗口渲染进程，则主窗口通过 invoke 推送位置；
 *    - 或者 Rust 端自行通过系统 API 获取播放进度（如 Windows Media Control, MPRIS 等）
 *    - 无论哪种方式，Rust 端作为广播中心，负责向歌词窗口转发事件
 *
 * 5. **状态持久化**
 *    - 可选：缓存最近一次 NowPlayingSnapshot，以便新窗口打开时能通过 `request_now_playing_snapshot` 立即获取
 *
 * 6. **生命周期清理**
 *    - 当主窗口关闭或不再提供播放信息时，应停止维护状态并可选择广播一个空快照
 */
