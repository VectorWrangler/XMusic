import {defineStore} from 'pinia'
import {SetupStoreId} from '@/enum'
import {TimeFormat} from '@/composables/useTimeFormat'

export const useSettingStore = defineStore(
  SetupStoreId.Setting,
  () => {
    // state
    /** 本地音乐目录列表 */
    const localFilesPath = ref<string[]>([])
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
    /** 是否使用 AMLL 歌词 */
    const useAMLyrics = ref<boolean>(true)
    /** 显示歌词条 */
    const barLyricShow = ref<boolean>(true)
    /** 显示歌词翻译 */
    const showTran = ref<boolean>(true)
    /** 显示歌词音译 */
    const showRoma = ref<boolean>(true)
    /** 是否显示应用关闭提示 */
    const showCloseAppTip = ref<boolean>(true)
    /** 关闭应用方式 */
    const closeAppMethod = ref<'exit' | 'hide'>('hide')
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
    /** 首页栏目顺序和显示配置 */
    const homePageSections = ref<Array<{
      key: "playlist" | "artist" | "video" | "album";
      name: string;
      visible: boolean;
      order: number;
    }>>(
      [
        {key: "playlist", name: "专属歌单", visible: true, order: 0},
        {key: "artist", name: "歌手推荐", visible: true, order: 1},
        {key: "video", name: "推荐 MV", visible: true, order: 2},
        {key: "album", name: "新碟上架", visible: true, order: 3},
      ]
    )

    // getters

    return {
      // state
      localFilesPath,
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
      useAMLyrics,
      barLyricShow,
      showTran,
      showRoma,
      showCloseAppTip,
      closeAppMethod,
      routeAnimation,
      playerExpandAnimation,
      useKeepAlive,
      audioDelayCompensation,
      progressAdjustLyric,
      autoHidePlayerMeta,
      lyricsBlendMode,
      homePageSections,

      // getters
    }
  },
  {
    persist: {
      storage: localStorage,
    },
  },
)
