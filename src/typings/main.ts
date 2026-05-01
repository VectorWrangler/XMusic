import { LyricLine } from '@applemusic-like-lyrics/lyric'

/** 元数据（艺人/专辑等基本信息） */
export type MetaData = {
  /** ID */
  id: number
  /** 名称 */
  name: string
  /** 封面URL */
  cover?: string
}

/** 封面尺寸（不同分辨率） */
export type CoverSize = {
  /** 小尺寸封面URL 128×128 */
  s: string
  /** 中尺寸封面URL 256×256 */
  m: string
  /** 大尺寸封面URL 512×512 */
  l: string
  /** 超大尺寸封面URL 1024×1024 */
  xl: string
}

/** 歌曲信息 */
export type SongType = {
  /** 歌曲ID */
  id: number
  /** 歌曲名称 */
  name: string
  /** 歌手（可以是元数据对象或字符串） */
  artists: MetaData[] | string
  /** 专辑（可以是元数据对象或字符串） */
  album: MetaData | string
  /** 封面URL */
  cover?: string
  /** 封面尺寸（不同分辨率） */
  coverSize?: CoverSize
  /** 歌曲时长（毫秒） */
  duration: number
  /**
   * 原曲类型
   * 0: 未知
   * 1: 原曲
   * 2: 翻唱
   */
  originCoverType?: number
  /**
   * 免费/版权状态
   * 0: 未知
   * 1: VIP歌曲
   * 4: 需要购买专辑
   * 8: 非会员可免费播放低音质，会员可播放高音质及下载
   */
  free: 0 | 1 | 4 | 8
  /** MV ID（null表示无MV） */
  mv: number | null
  /** 本地文件路径（仅本地歌曲） */
  path?: string
  /** 是否为云盘歌曲 */
  isCloud?: boolean
  /** 文件大小（字节） */
  size?: number
  /** 曲目序号（专辑内排序） */
  trackNumber?: number
  /** 创建时间戳（毫秒） */
  createTime?: number
  /** 更新时间戳（毫秒） */
  updateTime?: number
  /** 播放次数 */
  playCount?: number
}

/**
 * 歌词数据类型
 */
export interface SongLyric {
  /** 普通歌词（LRC格式，带时间戳的行） */
  lrcData: LyricLine[]
  /** 逐字歌词（YRC格式，逐字时间轴） */
  yrcData: LyricLine[]
  /** 当前播放的歌词索引 */
  currentIndex?: number
}

/** 用户信息 */
export type UserType = {
  /** 用户ID */
  userId: number
  /** 用户名称 */
  userName: string
  /** 用户昵称 */
  nickname: string
  /** 角色，冗余字段 */
  roles?: string
  /** 头像URL */
  avatarUrl: string | undefined
  /** VIP类型 */
  vipType?: number
  /** VIP等级 */
  vipLevel?: number
  /** VIP图标URL */
  vipIconUrl?: string
}

/** 用户数据（完整版） */
export interface UserDataType {
  /** 用户ID */
  id: number
  /** 用户名 */
  username: string
  /** 角色: user-普通用户, admin-管理员 */
  role: 'user' | 'admin'
  /** 昵称 */
  nickname?: string
  /** 头像URL */
  avatarUrl?: string
  /** 注册时间戳（毫秒） */
  registerTime?: number
}

/** 排序字段 */
export type SortField =
  | 'default' // 默认排序
  | 'title' // 标题
  | 'artist' // 艺人
  | 'album' // 专辑
  | 'trackNumber' // 曲目序号
  | 'filename' // 文件名
  | 'duration' // 时长
  | 'size' // 大小
  | 'createTime' // 创建时间
  | 'updateTime' // 更新时间

/** 排序方式 */
export type SortOrder = 'default' | 'asc' | 'desc'

/** 封面/歌单/专辑信息 */
export type CoverType = {
  /** ID */
  id: number | string
  /** 名称 */
  name: string
  /** 封面URL */
  cover: string
  /** 封面尺寸（不同分辨率） */
  coverSize?: CoverSize
  /** 描述 */
  description?: string
  /** 创建者信息 */
  creator?: UserType
  /** 艺人列表（可以是元数据数组或字符串） */
  artists?: MetaData[] | string
  /** 包含的项目数量（歌曲数/图片数等） */
  count?: number
  /** 标签列表 */
  tags?: string[]
  /** 创建者用户ID */
  userId?: number | null
  /**
   * 隐私设置
   * 0: 公开
   * 1: 仅自己可见
   * 2: 仅粉丝可见
   */
  privacy?: number
  /** 播放次数 */
  playCount?: number
  /** 当前用户是否已点赞/收藏 */
  liked?: boolean
  /** 点赞/收藏数 */
  likedCount?: number
  /** 评论数 */
  commentCount?: number
  /** 分享数 */
  shareCount?: number
  /** 创建时间戳（毫秒） */
  createTime?: number
  /** 更新时间戳（毫秒） */
  updateTime?: number
  /** 加载状态（前端UI用） */
  loading?: boolean
  /** 更新提示 */
  updateTip?: string
  /** 预览歌曲列表（仅显示前几首） */
  tracks?: {
    first: string
    second: string
  }[]
}

// Artist
export type ArtistType = {
  id: number
  name: string
  cover: string
  coverSize?: CoverSize
  identify?: string
  description?: string
  albumSize?: number
  musicSize?: number
  mvSize?: number
  fansSize?: number
}

export interface UserLikeDataType {
  songs: number[]
  playlists: CoverType[]
  artists: ArtistType[]
  albums: CoverType[]
  mvs: CoverType[]
}
