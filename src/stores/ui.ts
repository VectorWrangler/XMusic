import {defineStore} from 'pinia'
import {SetupStoreId} from '@/enum'

export const useUIStore = defineStore(SetupStoreId.UI, () => {
    // state
    /** 菜单折叠状态 */
    const menuCollapsed = ref<boolean>(false)
    /** 播放控制条 */
    const showPlayBar = ref<boolean>(true)
    /** 全屏播放器 */
    const showFullPlayer = ref<boolean>(false)
    /** 全屏播放器功能显示 */
    const playerMetaShow = ref<boolean>(true)
    /** 全屏播放器纯净歌词模式 */
    const pureLyricMode = ref<boolean>(false)
    /** 播放列表状态 */
    const showPlaylist = ref<boolean>(false)
    /** 搜索框状态 */
    const searchFocus = ref<boolean>(false)
    /** 搜索框输入值 */
    const searchInputValue = ref<string>('')
    /** 主内容高度 */
    const mainContentHeight = ref<number>(0)
    // getters

    return {
      // state
      menuCollapsed,
      showPlayBar,
      showFullPlayer,
      playerMetaShow,
      pureLyricMode,
      showPlaylist,
      searchFocus,
      searchInputValue,
      mainContentHeight,
      // getters
    }
  },
  {
    persist: {
      storage: localStorage,
      pick: [
        'menuCollapsed',
        'pureLyricMode'
      ],
    },
  },
)
