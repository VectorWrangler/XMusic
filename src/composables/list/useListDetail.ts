import type { CoverType, SongType } from '@/typings/main'
import { useUIStore } from '@/stores'

/**
 * 歌单详情逻辑
 */
export const useListDetail = () => {
  const uiStore = useUIStore()

  const detailData = ref<CoverType | null>(null)
  const listData = shallowRef<SongType[]>([])
  const loading = ref<boolean>(true)

  /**
   * 计算列表高度
   */
  const getSongListHeight = (listScrolling: boolean) => {
    const normalHeight = 240
    const smallHeight = 120
    return uiStore.mainContentHeight - (listScrolling ? smallHeight : normalHeight)
  }

  /**
   * 重置数据
   */
  const resetData = (resetList: boolean = true) => {
    detailData.value = null
    if (resetList) {
      listData.value = []
    }
  }

  /**
   * 设置详情数据
   */
  const setDetailData = (data: CoverType | null) => {
    detailData.value = data
  }

  /**
   * 设置列表数据
   */
  const setListData = (data: SongType[]) => {
    listData.value = data
  }

  /**
   * 追加列表数据
   */
  const appendListData = (data: SongType[]) => {
    listData.value = [...listData.value, ...data]
  }

  /**
   * 设置加载状态
   */
  const setLoading = (value: boolean) => {
    loading.value = value
  }

  return {
    detailData,
    listData,
    loading,
    getSongListHeight,
    resetData,
    setDetailData,
    setListData,
    appendListData,
    setLoading,
  }
}
