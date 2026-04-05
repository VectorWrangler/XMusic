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

  // getters

  return {
    // state
    playerFollowCoverColor,
    menuExpandedKeys,
    menuShowCover,

    // getters
  }
})
