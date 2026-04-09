import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'

export const useSettingStore = defineStore(SetupStoreId.Setting, () => {
  // state
  /** 播放器跟随封面主色 */
  const playerFollowCoverColor = ref<boolean>(true)
  /** 菜单展开项 */
  const menuExpandedKeys = ref<string[]>([])
  /** 菜单显示封面 */
  const menuShowCover = ref<boolean>(true)
  /** 显示原唱翻唱标签 */
  const showSongOriginalTag = ref<boolean>(true)
  /** 显示歌曲特权标签 */
  const showSongPrivilegeTag = ref<boolean>(true)
  /** 显示歌曲专辑 */
  const showSongAlbum = ref<boolean>(true)
  /** 显示歌曲时长 */
  const showSongDuration = ref<boolean>(true)
  /** 显示歌曲操作 */
  const showSongOperations = ref<boolean>(true)
  /** 封面显示配置 */
  const hiddenCovers = reactive<{
    /** 为我推荐 */
    home: boolean
    /** 歌单广场 */
    playlist: boolean
    /** 排行榜 */
    toplist: boolean
    /** 歌手 */
    artist: boolean
    /** 最新音乐 */
    new: boolean
    /** 播放器 */
    player: boolean
    /** 歌单详情/歌曲列表 */
    list: boolean
    /** 歌手详情 */
    artistDetail: boolean
    /** 专辑 */
    album: boolean
    /** 我的收藏 */
    like: boolean
    /** 视频 */
    video: boolean
    /** 视频详情页 */
    videoDetail: boolean
  }>({
    home: false,
    playlist: false,
    toplist: false,
    artist: false,
    new: false,
    player: false,
    list: false,
    artistDetail: false,
    album: false,
    like: false,
    video: false,
    videoDetail: false,
  })

  // getters

  return {
    // state
    playerFollowCoverColor,
    menuExpandedKeys,
    menuShowCover,
    showSongOriginalTag,
    showSongPrivilegeTag,
    showSongAlbum,
    showSongDuration,
    showSongOperations,
    hiddenCovers

    // getters
  }
})
