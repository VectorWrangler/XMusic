<template>
  <div class="playlist-list">
    <PlaylistDetail
      :detail-data="detailData"
      :list-data="listData"
      :loading="showLoading"
      :list-scrolling="listScrolling"
      :search-value="searchValue"
      :config="listConfig"
      :play-button-text="playButtonText"
      :more-options="moreOptions"
      :hide-comment-tab="true"
      @update:search-value="handleSearchUpdate"
      @play-all="playAllSongs"
    />
    <SongList
      v-if="!searchValue || searchData?.length"
      :data="displayData"
      :loading="loading"
      :load-more="hasMore"
      :height="songListHeight"
      :play-list-id="playlistId"
      @scroll="handleListScroll"
      @reach-bottom="loadMore"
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
  </div>
</template>

<script setup lang="ts">
import type { DropdownOption } from "naive-ui";
import { h } from "vue";
import { fetchPlaylistDetail, fetchPlaylistSongs } from "@/service/api/playlist";
import { formatSongsList } from "@/utils/format";
import { copyData } from "@/utils/helper";
import { useAuthStore, useLocalStore } from "@/stores";
import { useListDetail } from "@/composables/list/useListDetail";
import { useListSearch } from "@/composables/list/useListSearch";
import { useListScroll } from "@/composables/list/useListScroll";
import { useListActions } from "@/composables/list/useListActions";
import SvgIcon from "@/components/global/SvgIcon.vue";

const router = useRouter();
const authStore = useAuthStore();
const localStore = useLocalStore();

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
} = useListDetail();
const { searchValue, searchData, displayData, clearSearch, performSearch } =
  useListSearch(listData);
const { listScrolling, handleListScroll, resetScroll } = useListScroll();
const { playAllSongs: playAllSongsAction } = useListActions();

const playlistId = computed<number>(() => Number(router.currentRoute.value.query.id as string));
const currentRequestId = ref<number>(0);

const songListHeight = computed(() => getSongListHeight(listScrolling.value));

const isLocalPlaylist = computed(() => {
  return localStore.isLocalPlaylist?.(playlistId.value) ?? false;
});

const isUserPlaylist = computed(() => {
  if (isLocalPlaylist.value) return true;
  return String(detailData.value?.userId ?? '') === String(authStore.userInfo.userId);
});

const listConfig = computed(() => ({
  titleType: "normal" as const,
  showCoverMask: true,
  showPlayCount: !isLocalPlaylist.value,
  showArtist: false,
  showCreator: !isLocalPlaylist.value,
  showCount: false,
  searchAlign: "center" as const,
}));

const showLoading = computed(() => listData.value.length === 0 && loading.value);

const playButtonText = computed(() => {
  if (showLoading.value) return "加载中...";
  return "播放";
});

const moreOptions = computed<DropdownOption[]>(() => [
  {
    label: "刷新",
    key: "refresh",
    icon: () => h(SvgIcon, { name: "Refresh" }),
    props: {
      onClick: () => loadPlaylist(playlistId.value, true),
    },
  },
  {
    label: "复制分享链接",
    key: "copy",
    icon: () => h(SvgIcon, { name: "Share" }),
    props: {
      onClick: () =>
        copyData(
          `${window.location.origin}/#/playlist?id=${playlistId.value}`,
          "已复制分享链接到剪贴板",
        ),
    },
  },
  {
    label: "打开源页面",
    key: "open",
    icon: () => h(SvgIcon, { name: "Link" }),
    props: {
      onClick: () => {
        window.open(`https://music.163.com/#/playlist?id=${playlistId.value}`);
      },
    },
  },
]);

// 加载歌单详情
const loadDetail = async (id: number) => {
  const { data, error } = await fetchPlaylistDetail(id);
  if (error || !data) throw error ?? new Error("获取歌单详情失败");
  if (currentRequestId.value !== id) return;
  setDetailData(data);
};

// 加载第一页歌曲
const loadFirstPage = async (id: number) => {
  const { data, error } = await fetchPlaylistSongs(id, { current: 1, size: 100 });
  if (error || !data) throw error ?? new Error("获取歌曲列表失败");
  if (currentRequestId.value !== id) return;

  const songs = formatSongsList(data.records);
  setListData(songs, data.total, 1 < data.pages);
};

// 加载歌单（详情 + 第一页歌曲）
const loadPlaylist = async (id: number, refresh: boolean = false) => {
  if (!id) return;
  currentRequestId.value = id;
  setLoading(true);
  clearSearch();

  if (!refresh) {
    setDetailData(null);
    setListData([]);
    resetScroll();
  }

  try {
    await loadDetail(id);
    if (currentRequestId.value !== id) return;

    const count = detailData.value?.count || 0;
    if (count === 0) {
      setLoading(false);
      return;
    }

    await loadFirstPage(id);
  } catch (error) {
    console.error("Failed to load playlist", error);
    window.$message.error("获取歌单详情失败");
    setLoading(false);
  }
};

// 加载更多（触底回调）
const loadMore = () => {
  if (!hasMore.value || loading.value) return;
  loadPage(playlistId.value, currentPage.value + 1);
};

// 加载指定页（追加）
const loadPage = async (id: number, page: number) => {
  const { data, error } = await fetchPlaylistSongs(id, { current: page, size: 100 });
  if (error || !data) return;
  if (currentRequestId.value !== id) return;

  const songs = formatSongsList(data.records);
  appendListData(songs, page < data.pages);
};

// 处理搜索更新
const handleSearchUpdate = (val: string) => {
  searchValue.value = val;
  performSearch(val);
};

// 播放全部
const playAllSongs = useDebounceFn(() => {
  if (!detailData.value || !displayData.value?.length) return;
  playAllSongsAction(displayData.value);
}, 300);

onBeforeRouteUpdate((to) => {
  const id = Number(to.query.id as string);
  if (id) loadPlaylist(id);
});

onActivated(() => {
  loadPlaylist(playlistId.value);
});

onUnmounted(() => {});
onMounted(() => loadPlaylist(playlistId.value));
</script>

<style scoped lang="scss">
.playlist-list {
  height: 100%;
  display: flex;
  flex-direction: column;
}
</style>
