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

  // 分页相关
  const hasMore = ref<boolean>(true)
  const currentPage = ref<number>(1)
  const total = ref<number>(0)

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
      currentPage.value = 1
      hasMore.value = true
      total.value = 0
    }
  }

  /**
   * 设置详情数据
   */
  const setDetailData = (data: CoverType | null) => {
    detailData.value = data
  }

  /**
   * 设置列表数据（第一页）
   */
  const setListData = (
    data: SongType[],
    pageTotal: number = 0,
    pageHasMore: boolean = true,
  ) => {
    listData.value = data
    total.value = pageTotal
    hasMore.value = pageHasMore
    currentPage.value = 1
  }

  /**
   * 追加列表数据（下一页）
   */
  const appendListData = (data: SongType[], pageHasMore: boolean = true) => {
    listData.value = [...listData.value, ...data]
    hasMore.value = pageHasMore
    currentPage.value++
  }

  /**
   * 设置加载状态
   */
  const setLoading = (value: boolean) => {
    loading.value = value
  }

  /**
   * 更新分页状态
   */
  const setPagination = (page: number, pageHasMore: boolean, pageTotal: number) => {
    currentPage.value = page
    hasMore.value = pageHasMore
    total.value = pageTotal
  }

  return {
    // 数据
    detailData,
    listData,
    loading,
    hasMore,
    currentPage,
    total,

    // 方法
    getSongListHeight,
    resetData,
    setDetailData,
    setListData,
    appendListData,
    setLoading,
    setPagination,
  }
}
