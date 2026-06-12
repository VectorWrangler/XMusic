<script setup lang="ts">

import {useSettingStore} from "@/stores";

const router = useRouter()
const route = useRoute()
const settingStore = useSettingStore()

// 搜索歌曲播放全部回调 — 由 search-songs 子路由组件注入
const searchSongsPlayAll = ref<(() => void) | null>(null)
provide('searchSongsPlayAll', searchSongsPlayAll)

const handlePlayAll = () => {
  searchSongsPlayAll.value?.()
}

// 搜索关键词
const searchKeyword = computed(() => route.query.keyword as string);

// 搜索分类
const searchType = ref<string>("search-songs");

// Tabs 改变
const tabChange = (value: string) => {
  router.push({
    name: value,
    query: {
      keyword: searchKeyword.value
    }
  })
}

// 监听路由变化，同步 Tab 状态
watch(
    () => route.name,
    (name) => {
      if (name && name.toString().startsWith("search-")) {
        searchType.value = name as string;
      }
    },
    {immediate: true},
);
</script>

<template>
  <div class="search">
    <div class="title">
      <n-text class="keyword">{{ searchKeyword }}</n-text>
      <n-text depth="3">的相关搜索</n-text>
    </div>
    <div class="tabs">
      <n-tabs v-model:value="searchType" @update:value="tabChange">
        <n-tab name="search-songs"> 单曲</n-tab>
        <n-tab name="search-playlists"> 歌单</n-tab>
        <n-tab name="search-artists"> 歌手</n-tab>
        <n-tab name="search-albums"> 专辑</n-tab>
        <n-tab name="search-videos"> 视频</n-tab>
      </n-tabs>
      <n-button
          v-if="searchType === 'search-songs'"
          :focusable="false"
          class="logout"
          strong
          type="primary"
          round
          @click="handlePlayAll"
      >
        播放全部
      </n-button>
    </div>
    <!--路由-->
    <RouterView v-slot="{ Component }">
      <Transition :name="`router-${settingStore.routeAnimation}`" mode="out-in">
        <KeepAlive v-if="settingStore.useKeepAlive">
          <component :is="Component" :key="route.fullPath" :keyword="searchKeyword" class="router-view"/>
        </KeepAlive>
        <component
            v-else
            :is="Component"
            :key="route.fullPath"
            :keyword="searchKeyword"
            class="router-view"
        />
      </Transition>
    </RouterView>
  </div>
</template>

<style scoped lang="scss">
.search {
  display: flex;
  flex-direction: column;
  height: 100%;

  .title {
    margin-top: 12px;
    margin-bottom: 12px;
    font-size: 22px;

    .keyword {
      font-size: 36px;
      font-weight: bold;
      margin-right: 8px;
      line-height: normal;
    }

    .n-text {
      display: inline-block;
    }
  }

  .tabs {
    display: flex;
    flex-direction: row;
  }

  .router-view {
    flex: 1;
    overflow: hidden;
  }
}
</style>