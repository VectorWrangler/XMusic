import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import { TimeFormat } from '@/composables/useTimeFormat'

export const useSettingStore = defineStore(
  SetupStoreId.Setting,
  () => {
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
    /** 播放设备 */
    const playDevice = ref<'default' | string>('default')
    /** Web Audio 延迟策略 */
    const audioLatencyHint = ref<'interactive' | 'playback'>('interactive')
    /** 时间显示格式 **/
    const timeFormat = ref<TimeFormat>('current-total')
    /** 播放器类型 */
    const playerType = ref<'cover' | 'record' | 'fullscreen'>('cover')
    /** 全屏播放页背景类型 */
    const playerBackgroundType = ref<'none' | 'animation' | 'blur' | 'color'>('blur')
    /** 显示歌词条 */
    const barLyricShow = ref<boolean>(true)
    /** 显示歌词翻译 */
    const showTran = ref<boolean>(true)
    /** 显示歌词音译 */
    const showRoma = ref<boolean>(true)
    /** 路由动画 */
    const routeAnimation = ref<
      'none' | 'fade' | 'zoom' | 'slide' | 'up' | 'flow' | 'mask-left' | 'mask-top'
    >('slide')
    /** 播放器展示动画 */
    const playerExpandAnimation = ref<'up' | 'flow'>('up')
    /** 是否使用 keep-alive */
    const useKeepAlive = ref<boolean>(true)
    /** 音频延迟手动补偿（毫秒） */
    const audioDelayCompensation = ref<number>(0)
    /** 进度调节吸附最近歌词 */
    const progressAdjustLyric = ref<boolean>(false)
    /** 播放器元素自动隐藏 */
    const autoHidePlayerMeta = ref<boolean>(true)
    /** AMLL歌词渲染混合模式 */
    const lyricsBlendMode = ref<'screen' | 'plus-lighter'>('screen')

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
      hiddenCovers,
      playDevice,
      audioLatencyHint,
      timeFormat,
      playerType,
      playerBackgroundType,
      barLyricShow,
      showTran,
      showRoma,
      routeAnimation,
      playerExpandAnimation,
      useKeepAlive,
      audioDelayCompensation,
      progressAdjustLyric,
      autoHidePlayerMeta,
      lyricsBlendMode,

      // getters
    }
  },
  {
    persist: {
      storage: localStorage,
      pick: [
        'playerFollowCoverColor',
        'menuExpandedKeys',
        'menuShowCover',
        'showSongOriginalTag',
        'showSongPrivilegeTag',
        'showSongAlbum',
        'showSongDuration',
        'showSongOperations',
        'hiddenCovers',
        'playDevice',
        'audioLatencyHint',
        'timeFormat',
        'playerType',
        'playerBackgroundType',
        'barLyricShow',
        'showTran',
        'showRoma',
        'routeAnimation',
        'playerExpandAnimation',
        'useKeepAlive',
        'audioDelayCompensation',
        'progressAdjustLyric',
        'autoHidePlayerMeta',
        'lyricsBlendMode',
      ],
    },
  },
)
