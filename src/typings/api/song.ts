/**
 * SongLyricVO，歌曲歌词VO
 */
export interface SongLyricVO {
  /**
   * 原文歌词
   */
  original?: LyricContentVO
  /**
   * 翻译歌词
   */
  translated?: LyricContentVO
}

/**
 * 原文歌词
 *
 * LyricContentVO，歌词内容VO
 *
 * 翻译歌词
 */
export interface LyricContentVO {
  /**
   * 歌词内容
   */
  content?: string
  /**
   * 歌词格式: lrc/yrc/txt
   */
  format?: LyricFormat
}

/**
 * 歌词格式: lrc/yrc/txt
 */
export enum LyricFormat {
  Lrc = 'lrc',
  Txt = 'txt',
  Yrc = 'yrc',
}
