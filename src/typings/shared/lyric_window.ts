/**
 * 三种歌词窗口的配置类型与窗口状态类型 各歌词窗口 共用
 */

/** 桌面歌词对齐方式 */
export type DesktopLyricAlign = 'left' | 'center' | 'right' | 'justify'

/** 桌面歌词配置 */
export interface DesktopLyricSettings {
  /** 字号 */
  fontSize: number
  /** 字重 */
  fontWeight: number
  /** 字体族（CSS font-family） */
  fontFamily: string
  /** 显示翻译 */
  showTranslation: boolean
  /** 双行显示 */
  doubleLine: boolean
  /** 对齐方式 */
  align: DesktopLyricAlign
  /** 逐字高亮 */
  wordByWord: boolean
  /** 自动生成逐字效果 */
  autoGenerateWordByWord: boolean
  /** 已播放颜色 */
  playedColor: string
  /** 未播放颜色 */
  unplayedColor: string
  /** 描边颜色 */
  strokeColor: string
  /** 是否启用文本背景遮罩 */
  backgroundMask: boolean
  /** 文本背景遮罩颜色 */
  backgroundMaskColor: string
  /** 是否常驻显示歌曲信息 */
  alwaysShowSongInfo: boolean
  /** 拖拽时是否把窗口限制在屏幕工作区内 */
  limitBounds: boolean
  /** 歌词行切换动画 */
  animation: boolean
  /** 锁定：鼠标穿透、禁止拖动 */
  locked: boolean
}

/** 桌面歌词配置默认值 */
export const DEFAULT_DESKTOP_LYRIC: DesktopLyricSettings = {
  fontSize: 24,
  fontWeight: 600,
  fontFamily: 'system-ui',
  showTranslation: true,
  doubleLine: true,
  align: 'center',
  wordByWord: true,
  autoGenerateWordByWord: true,
  playedColor: 'rgb(0,250,154)',
  unplayedColor: 'rgb(255, 255, 255)',
  strokeColor: 'rgba(0, 0, 0, 0.5)',
  backgroundMask: false,
  backgroundMaskColor: 'rgba(0, 0, 0, 0.3)',
  alwaysShowSongInfo: false,
  limitBounds: false,
  animation: true,
  locked: false,
}
