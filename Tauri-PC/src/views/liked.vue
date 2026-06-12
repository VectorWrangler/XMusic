<script setup lang="ts">
import { useListSearch } from '@/composables/list/useListSearch'
import { useListDetail } from '@/composables/list/useListDetail'
import { useListScroll } from '@/composables/list/useListScroll'
import { useListActions } from '@/composables/list/useListActions'
import { fetchUserLikeDetail, fetchUserLikeSongs } from '@/service/api/like'
import { SongType } from '@/typings/main'
import { showMessage, showLoadingBar } from '@/utils/appEvents'
import { useDataStore, useAuthStore } from '@/stores'

const dataStore = useDataStore()
const authStore = useAuthStore()

const {
  detailData,
  listData,
  loading,
  hasMore,
  currentPage,
  getSongListHeight,
  setDetailData,
  setListData,
  appendListData,
  setLoading,
} = useListDetail()
const { searchValue, searchData, displayData, clearSearch, performSearch } =
  useListSearch(listData)
const { listScrolling, handleListScroll, resetScroll } = useListScroll()
const { playAllSongs: playAll } = useListActions()

const songListHeight = computed(() => getSongListHeight(listScrolling.value))

const listConfig = {
  titleType: 'normal' as const,
  showCoverMask: true,
  showPlayCount: true,
  showArtist: false,
  showCreator: true,
  showCount: true,
  searchAlign: 'center' as const,
}

const showLoading = computed(() => listData.value.length === 0 && loading.value)

// 状态管理
const isLoadingAll = ref<boolean>(false)
const cachedAllSongs = ref<SongType[] | null>(null)
const cacheTimestamp = ref(0)
const CACHE_DURATION = 5 * 60 * 1000 // 5分钟缓存
const currentRequestId = ref<number>(0) // 防止竞态条件

// 播放按钮文本
const playButtonText = computed(() => {
  if (isLoadingAll.value) {
    const loaded = listData.value.length
    const total = detailData.value?.count || 0
    return `正在加载... (${loaded}/${total})`
  }
  return '播放'
})

/**
 * 分页加载歌曲
 */
const loadSongs = async (page: number = 1, isLoadMore: boolean = false) => {
  const requestId = Date.now()
  currentRequestId.value = requestId

  if (!isLoadMore) {
    setLoading(true)
  }

  try {
    const res = await fetchUserLikeSongs({
      current: page,
      size: 20,
    })

    if (currentRequestId.value !== requestId) return

    const data = res.data
    if (!data) {
      console.warn('用户喜欢歌曲数据为空！')
      return
    }

    const { records, current: currentPage, pages } = data
    const hasNext = currentPage < pages

    if (isLoadMore) {
      appendListData(records, hasNext)
    } else {
      setListData(records, data.total, hasNext)
    }
  } catch (error) {
    console.error('加载歌曲失败:', error)
    if (!isLoadMore) {
      showMessage('error', '加载失败，请重试')
    }
  } finally {
    if (!isLoadMore && currentRequestId.value === requestId) {
      setLoading(false)
    }
  }
}

/**
 * 获取所有歌曲（递归加载所有分页）
 */
const fetchAllSongs = async (
  onProgress?: (loaded: number, total: number) => void,
): Promise<SongType[]> => {
  const allSongs: SongType[] = []
  const seenIds = new Set<number>()
  let current = 1
  const size = 100
  let totalSongs = 0
  let maxPages = 50 // 安全限制

  while (current <= maxPages) {
    const res = await fetchUserLikeSongs({ current, size })

    if (!res.data?.records || res.data.records.length === 0) {
      break
    }

    // 第一次请求时记录总数
    if (totalSongs === 0) {
      totalSongs = res.data.total || 0
      console.log(`📊 总歌曲数: ${totalSongs}`)
    }

    // 去重添加
    let newCount = 0
    for (const song of res.data.records) {
      if (!seenIds.has(song.id)) {
        seenIds.add(song.id)
        allSongs.push(song)
        newCount++
      }
    }

    console.log(
      `📦 第${current}页: 获取 ${res.data.records.length} 条, 新增 ${newCount} 条`,
    )
    onProgress?.(allSongs.length, totalSongs)

    // 判断是否完成
    if (allSongs.length >= totalSongs) {
      break
    }

    // 如果没有新歌，退出
    if (newCount === 0) {
      break
    }

    current++
  }

  console.log(`✅ 最终获取到 ${allSongs.length} 首歌曲`)
  return allSongs
}

/**
 * 加载歌单详情
 */
const loadDetail = async () => {
  try {
    const res = await fetchUserLikeDetail()
    setDetailData(res.data)
  } catch (error) {
    console.error('加载详情失败:', error)
    showMessage('error', '加载详情失败')
  }
}

/**
 * 加载更多
 */
const loadMore = () => {
  if (hasMore.value && !loading.value && !isLoadingAll.value) {
    loadSongs(currentPage.value + 1, true)
  }
}

/**
 * 处理搜索更新
 */
const handleSearchUpdate = (val: string) => {
  searchValue.value = val
  performSearch(val)
}

/**
 * 检查缓存是否需要更新
 */
const checkNeedsUpdate = (): boolean => {
  const serverCount = detailData.value?.count || 0
  const cachedCount = listData.value.length
  return serverCount !== cachedCount
}

/**
 * 刷新数据
 */
const refreshData = async () => {
  if (loading.value || isLoadingAll.value) return
  await loadDetail()
  await loadSongs(1, false)
  showMessage('success', '已刷新')
}

/**
 * 播放全部歌曲
 */
const playAllSongsHandler = useDebounceFn(async () => {
  const requestId = Date.now()
  currentRequestId.value = requestId

  if (!detailData.value) return

  // 情况1：正在搜索，只播放搜索结果
  if (searchValue.value) {
    const searchSongs = displayData.value || []
    if (searchSongs.length > 0) {
      playAll(searchSongs)
    } else {
      showMessage('warning', '没有找到相关歌曲')
    }
    return
  }

  // 情况2：已经加载完全部数据，直接使用已有的 listData
  if (!hasMore.value && listData.value.length === detailData.value.count) {
    if (currentRequestId.value !== requestId) return
    playAll(listData.value)
    showMessage('success', `开始播放 ${listData.value.length} 首歌曲`)
    return
  }

  // 检查缓存
  const now = Date.now()
  if (cachedAllSongs.value && now - cacheTimestamp.value < CACHE_DURATION) {
    if (currentRequestId.value !== requestId) return
    playAll(cachedAllSongs.value)
    showMessage('success', `开始播放 ${cachedAllSongs.value.length} 首歌曲`)
    return
  }

  // 情况3：需要加载所有分页的数据
  isLoadingAll.value = true
  showLoadingBar('start')

  try {
    const allSongs = await fetchAllSongs((loaded, total) => {
      // 进度回调，可以在这里更新 UI
      if (loaded === total) {
        showLoadingBar('finish')
      }
    })

    if (currentRequestId.value !== requestId) return

    if (allSongs.length === 0) {
      showMessage('warning', '暂无歌曲')
      showLoadingBar('error')
      return
    }

    // 更新缓存
    cachedAllSongs.value = allSongs
    cacheTimestamp.value = now

    showMessage('success', `开始播放 ${allSongs.length} 首歌曲`)
    playAll(allSongs)
  } catch (error) {
    if (currentRequestId.value !== requestId) return
    console.error(error)
    showMessage('error', '加载失败，请重试')
    showLoadingBar('error')
  } finally {
    if (currentRequestId.value === requestId) {
      isLoadingAll.value = false
    }
  }
}, 300)

/**
 * 用 dataStore 缓存初始化本地展示，然后差异同步
 */
const initFromStoreAndSync = async () => {
  setListData(
    dataStore.likeSongsList.data,
    dataStore.likeSongsList.detail.count || 0,
    false,
  )
  setDetailData(dataStore.likeSongsList.detail)

  const result = await dataStore.syncLikeSongs()
  if (result.added > 0 || result.removed > 0) {
    setListData(
      dataStore.likeSongsList.data,
      dataStore.likeSongsList.detail.count || 0,
      false,
    )
    if (result.removed > 0) {
      showMessage('info', `已移除 ${result.removed} 首取消喜欢的歌曲`)
    }
    if (result.added > 0) {
      showMessage('success', `新增 ${result.added} 首喜欢的歌曲`)
    }
  }
}

onMounted(async () => {
  // 如果 dataStore 正在加载喜欢数据，等待其完成
  if (dataStore.likeDataLoading) {
    setLoading(true)
    await new Promise<void>((resolve) => {
      const unwatch = watch(
        () => dataStore.likeDataLoading,
        (loading) => {
          if (!loading) {
            unwatch()
            resolve()
          }
        },
      )
    })
    setLoading(false)
  }

  if (dataStore.likeSongsList.data.length > 0) {
    // 已有缓存 → 差异同步
    await initFromStoreAndSync()
  } else if (authStore.isLogin) {
    // 已登录但 store 无缓存 → 加载到 dataStore
    await dataStore.loadLikeSongsData()
    if (dataStore.likeSongsList.data.length > 0) {
      await initFromStoreAndSync()
    }
  } else {
    // 未登录，无缓存，正常加载
    await Promise.all([loadDetail(), loadSongs(1, false)])
  }
})

// KeepAlive 重新激活时：用服务器 ID 做差异对比
onActivated(async () => {
  if (authStore.isLogin && dataStore.likeSongsList.data.length > 0) {
    await initFromStoreAndSync()
  }
})
</script>

<template>
  <div class="liked-list">
    <PlaylistDetail
      :detail-data="detailData"
      :list-data="listData"
      :loading="showLoading"
      :list-scrolling="listScrolling"
      :search-value="searchValue"
      :config="listConfig"
      :play-button-text="playButtonText"
      title-text="我喜欢的音乐"
      @update:search-value="handleSearchUpdate"
      @play-all="playAllSongsHandler"
    />
    <Transition name="fade" mode="out-in">
      <SongList
        v-if="!searchValue || searchData?.length"
        :data="displayData"
        :loading="loading"
        :height="songListHeight"
        :double-click-action="searchData?.length ? 'add' : 'all'"
        @scroll="handleListScroll"
      />
      <n-empty
        v-else
        :description="`搜不到关于 ${searchValue} 的任何歌曲呀`"
        style="margin-top: 60px"
        size="large"
      >
        <template #icon>
          <SvgIcon name="SearchOff" />
        </template>
      </n-empty>
    </Transition>
  </div>
</template>

<style scoped lang="scss"></style>
