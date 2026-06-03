import {defineStore} from 'pinia'
import {SetupStoreId} from '@/enum'
import {SortField, SortOrder} from '@/typings/main'
import {inTauri} from '@/utils/env'

export const useStatusStore = defineStore(SetupStoreId.Status, () => {
    // state
    /** 列表排序字段 */
    const listSortField = ref<SortField>('default')
    /** 列表排序方式 */
    const listSortOrder = ref<SortOrder>('default')
    /** 是否处于私人FM模式 */
    const isPersonalFmMode = ref<boolean>(false)
    /** 是否显示歌词同步测试窗口 */
    const showLyricSyncTestWindow = ref<boolean>(false)
    /** 是否显示桌面歌词 */
    const showDesktopLyricWindow = ref<boolean>(false)

    // getters

    // actions
    /** 切换歌词同步测试窗口显示/隐藏 */
    function toggleLyricSyncWindow() {
      showLyricSyncTestWindow.value = !showLyricSyncTestWindow.value
    }

    /** 切换歌词同步测试窗口显示/隐藏 */
    function toggleDesktopLyricWindow() {
      showDesktopLyricWindow.value = !showDesktopLyricWindow.value
    }

    if (inTauri) {
      watch(
        showLyricSyncTestWindow,
        async (show) => {
          try {
            const {invoke} = await import('@tauri-apps/api/core')
            if (show) {
              await invoke('open_lyrics_sync_test_window')
            } else {
              await invoke('close_lyrics_sync_test_window')
            }
          } catch (e) {
            console.error('桌面歌词操作失败', e)
          }
        },
        {immediate: true, flush: 'post'},
      )
      watch(
        showDesktopLyricWindow,
        async (show) => {
          try {
            const {invoke} = await import('@tauri-apps/api/core')
            if (show) {
              await invoke('open_desktop_lyric_window')
            } else {
              await invoke('close_desktop_lyric_window')
            }
          } catch (e) {
            console.error('桌面歌词操作失败', e)
          }
        },
        {immediate: true, flush: 'post'},
      )
    }

    return {
      // state
      listSortField,
      listSortOrder,
      isPersonalFmMode,
      showLyricSyncTestWindow,
      showDesktopLyricWindow,
      // methods
      toggleLyricSyncWindow,
      toggleDesktopLyricWindow,
    }
  },
  {
    persist: {
      storage: localStorage,
    },
  }
)
