<script setup lang="ts">
import { useListSearch } from '@/composables/list/useListSearch'
import { useListDetail } from '@/composables/list/useListDetail'
import { useListScroll } from '@/composables/list/useListScroll'
import { useListActions } from '@/composables/list/useListActions'

const {
  detailData,
  listData,
  loading,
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

const listConfig = {
  titleType: 'normal' as const,
  showCoverMask: true,
  showPlayCount: true,
  showArtist: false,
  showCreator: true,
  showCount: false,
  searchAlign: 'center' as const,
}

const showLoading = computed(() => listData.value.length === 0 && loading.value)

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

onMounted(() => {
  // TODO 加载数据
})
</script>

<template>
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
</template>

<style scoped lang="scss"></style>
