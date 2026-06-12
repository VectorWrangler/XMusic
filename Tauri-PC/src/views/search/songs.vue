<script setup lang="ts">
import type {SongType} from "@/typings/main";
import { fetchSearchSongs } from "@/service/api/song";
import { useListActions } from "@/composables/list/useListActions"

const props = defineProps<{ keyword: string }>()

// 搜索数据
const hasMore = ref<boolean>(true);
const loading = ref<boolean>(true);
const searchOffset = ref<number>(0);
const searchCount = ref<number>(0);
const searchResultData = ref<SongType[]>([]);

// 获取搜索结果
const getSearchResult = async () => {
  loading.value = true;
  const { error, data } = await fetchSearchSongs({
    keyword: props.keyword,
    current: searchOffset.value / 50 + 1,
    size: 50,
  });
  if (error || !data) {
    loading.value = false;
    return;
  }
  searchResultData.value = searchOffset.value === 0
    ? data.records
    : [...searchResultData.value, ...data.records];
  searchCount.value = data.total;
  hasMore.value = searchResultData.value.length < data.total;
  loading.value = false;
};

// 列表触底
const reachBottom = () => {
  if (hasMore.value) {
    console.log("加载");
    searchOffset.value += 50;
    getSearchResult();
  } else {
    loading.value = false;
  }
};

const { playAllSongs } = useListActions()

onMounted(() => {
  getSearchResult()

  // 向父布局注册播放全部回调
  const searchSongsPlayAll = inject<Ref<(() => void) | null>>('searchSongsPlayAll')
  if (searchSongsPlayAll) {
    searchSongsPlayAll.value = () => {
      if (searchResultData.value.length) {
        playAllSongs(searchResultData.value)
      }
    }
  }
})

onUnmounted(() => {
  const searchSongsPlayAll = inject<Ref<(() => void) | null>>('searchSongsPlayAll')
  if (searchSongsPlayAll) {
    searchSongsPlayAll.value = null
  }
})
</script>

<template>
  <div class="search-type">
    <Transition name="fade" mode="out-in">
      <SongList
        v-if="searchCount > 0"
        :data="searchResultData"
        :loading="loading"
        doubleClickAction="add"
        loadMore
        disabledSort
        @reachBottom="reachBottom"
      />
      <n-empty
        v-else-if="!loading"
        :description="`很抱歉，未能找到与 ${keyword} 相关的任何歌曲`"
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
