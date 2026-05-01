<script setup lang="ts">
import { useListSearch } from '@/composables/list/useListSearch'
import { useListDetail } from '@/composables/list/useListDetail'
import { useListScroll } from '@/composables/list/useListScroll'
import { useListActions } from '@/composables/list/useListActions'
import { fetchUserLikeDetail, fetchUserLikeSongs } from '@/service/api/like'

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

const loadSongs = async (page: number = 1, isLoadMore: boolean = false) => {
  if (!isLoadMore) {
    setLoading(true)
  }

  try {
    const res = await fetchUserLikeSongs({
      current: page,
      size: 20,
    })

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
      setListData(records, res.data?.total, hasNext)
    }
  } finally {
    if (!isLoadMore) {
      setLoading(false)
    }
  }
}

const loadDetail = async () => {
  const res = await fetchUserLikeDetail()
  setDetailData(res.data)
}

const loadMore = () => {
  if (hasMore.value && !loading.value) {
    loadSongs(currentPage.value + 1, true)
  }
}

// 处理搜索更新
const handleSearchUpdate = (val: string) => {
  searchValue.value = val
  performSearch(val)
}

// 播放全部歌曲
const playAllSongs = useDebounceFn(() => {
  if (!detailData.value || !displayData.value?.length) return
  playAll(displayData.value)
}, 300)

onMounted(async () => {
  await Promise.all([loadDetail(), loadSongs(1, false)])
})
</script>

<template>
  <div class="liked-list">
    <PlaylistDetail
      :detailData="detailData"
      :listData="listData"
      :loading="showLoading"
      :list-scrolling="listScrolling"
      :search-value="searchValue"
      :config="listConfig"
      title-text="我喜欢的音乐"
      @update:search-value="handleSearchUpdate"
      @play-all="playAllSongs"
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
