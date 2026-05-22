import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import { SortField, SortOrder } from '@/typings/main'

export const useStatusStore = defineStore(SetupStoreId.Status, () => {
  // state
  /** 列表排序字段 */
  const listSortField = ref<SortField>('default')
  /** 列表排序方式 */
  const listSortOrder = ref<SortOrder>('default')
  /** 是否处于私人FM模式 */
  const isPersonalFmMode = ref<boolean>(false)
  /** 是否显示歌词同步测试窗口 */
  const showLyricSyncWindow = ref<boolean>(false)

  // getters

  // actions
  /** 切换桌面歌词显示/隐藏 */
  function toggleDesktopLyric() {
    showLyricSyncWindow.value = !showLyricSyncWindow.value
  }

  return {
    // state
    listSortField,
    listSortOrder,
    isPersonalFmMode,
    showLyricSyncWindow: showLyricSyncWindow,
    // methods
    toggleDesktopLyric,
  }
})
