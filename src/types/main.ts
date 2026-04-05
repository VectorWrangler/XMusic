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
  id: number
  name: string
  artists: MetaData[] | string
  album: MetaData | string
  cover?: string
  coverSize?: CoverSize
  url?: string
  /** 本地音乐原路径 */
  originalUrl?: string
  duration: number
  free: boolean
  mv: number | null
  size?: number
  playCount?: number
  addedAt?: number
  lastPlayed?: number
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
