import { LyricLine } from '@applemusic-like-lyrics/core'

export type MetaData = {
  id: number
  name: string
  cover?: string
}

export type CoverSize = {
  s: string
  m: string
  l: string
  xl: string
}

/** 歌曲信息 */
export type SongType = {
  /** 歌曲ID */
  id: number
  /** 歌曲名称 */
  name: string
  /** 歌手 */
  artists: MetaData[] | string
  /** 专辑 */
  album: MetaData | string
  /** 封面 */
  cover?: string
  /** 封面大小 */
  coverSize?: CoverSize
  /** 时长 */
  duration: number
  /**
   * 原曲类型
   * 0: 未知 | 1: 原曲 | 2: 翻唱
   */
  originCoverType?: number
  /** 免费或无版权
   * 1: VIP 歌曲 | 4: 购买专辑 | 8: 非会员可免费播放低音质，会员可播放高音质及下载 */
  free: 0 | 1 | 4 | 8
  /** MV */
  mv: number | null
  /** 本地路径 */
  path?: string
  /** 是否为云盘歌曲 */
  isCloud?: boolean
  /** 大小 */
  size?: number
  /** 曲目序号 */
  trackNumber?: number
  /** 创建时间 */
  createTime?: number
  /** 更新时间 */
  updateTime?: number
  /** 播放量 */
  playCount?: number
}

/**
 * 歌词数据类型
 */
export interface SongLyric {
  /**
   * 普通歌词
   */
  lrcData: LyricLine[]
  /**
   * 逐字歌词
   */
  yrcData: LyricLine[]
  /**
   * 当前歌词索引
   */
  currentIndex?: number
}

export interface UserDataType {
  id: number
  username: string
  role: 'user' | 'admin'
  nickname?: string
  avatarUrl?: string
  registerTime?: number
}

// sort
export type SortField =
  | "default"
  | "title"
  | "artist"
  | "album"
  | "trackNumber"
  | "filename"
  | "duration"
  | "size"
  | "createTime"
  | "updateTime";

export type SortOrder = "default" | "asc" | "desc";
