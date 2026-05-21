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
  /** 是否显示桌面歌词 */
  const showDesktopLyric = ref<boolean>(false)

  // getters

  // actions
  /** 切换桌面歌词显示/隐藏 */
  function toggleDesktopLyric() {
    showDesktopLyric.value = !showDesktopLyric.value
  }

  return {
    // state
    listSortField,
    listSortOrder,
    isPersonalFmMode,
    showDesktopLyric,
    // methods
    toggleDesktopLyric,
  }
})
