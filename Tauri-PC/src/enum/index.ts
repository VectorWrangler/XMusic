export enum SetupStoreId {
  Auth = 'auth-store',
  Status = 'status-store',
  Setting = 'setting-store',
  Theme = 'theme-store',
  UI = 'ui-store',
  Play = 'play-store',
  Lyrics = 'lyrics-store',
  Data = 'data-store',
  Local = 'local-store',
}

export enum LocalforageKeys {
  BG_Image = 'background-image',
  AccessToken = 'accessToken',
  RefreshToken = 'refreshToken',
}

export enum LoopModeIcon {
  Shuffle = 'Shuffle',
  ListLoop = 'Repeat',
  SingleLoop = 'RepeatSong',
}

// 歌单隐私枚举（与后端保持一致）
export enum PlaylistPrivacy {
  /** 公开 */
  PUBLIC = 0,
  /** 仅自己可见 */
  PRIVATE = 1,
  /** 仅粉丝可见 */
  FOLLOWER_ONLY = 2,
}
