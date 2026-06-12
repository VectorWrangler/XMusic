<script setup lang="ts">
import {NInput} from 'naive-ui'
import SvgIcon from '../global/SvgIcon.vue'
import {useDataStore, useUIStore} from '@/stores'

const router = useRouter()
const uiStore = useUIStore()
const dataStore = useDataStore()

// 搜索框数据
const searchInputRef = ref<HTMLInputElement | null>(null)
const searchPlaceholder = ref<string>('搜索音乐 / 视频')

const searchRealKeyword = ref<string>("");

// 输入框搜索限制
const noSideSpace = (value: string) => !value.startsWith(' ')

// 搜索框聚焦
const searchInputToFocus = () => {
  uiStore.searchFocus = true
}

const closeSearchFocus = () => {
  uiStore.searchFocus = false
}

// 添加搜索历史
const setSearchHistory = (keyword: string) => {
  keyword = keyword.trim()
  if (!keyword) return

  const index = dataStore.searchHistory.indexOf(keyword)
  if (index !== -1) {
    dataStore.searchHistory.splice(index, 1)
  }

  dataStore.searchHistory.unshift(keyword)

  if (dataStore.searchHistory.length > 30) {
    dataStore.searchHistory.splice(30)
  }
}

// 前往搜索
const toSearch = async (key: any, type: string = "keyword") => {
  uiStore.searchFocus = false
  searchInputRef.value?.blur()
  // 未输入内容且不存在推荐
  if (!key && searchPlaceholder.value === "搜索音乐 / 视频") return;
  if (!key && searchPlaceholder.value !== "搜索音乐 / 视频" && searchRealKeyword.value) {
    key = searchRealKeyword.value?.trim();
  }
  switch (type) {
    case "keyword":
      router.push({
        name: "search",
        query: {keyword: key},
      });
      setSearchHistory(key);
      break;
    case "songs": {
      break;
    }
  }
}
</script>
<template>
  <div :class="['search', { focus: uiStore.searchFocus }]">
    <!-- 搜索框 -->
    <n-input
        ref="searchInputRef"
        v-model:value="uiStore.searchInputValue"
        :input-props="{ autocomplete: 'off' }"
        :placeholder="searchPlaceholder"
        :allow-input="noSideSpace"
        class="search-input"
        round
        clearable
        @focus="searchInputToFocus"
        @keyup.enter="toSearch(uiStore.searchInputValue)"
        @click.stop
    >
      <template #prefix>
        <SvgIcon :size="18" name="Search"/>
      </template>
    </n-input>
    <!-- 搜索框遮罩 -->
    <Transition name="fade" mode="out-in">
      <div
          v-show="uiStore.searchFocus"
          class="search-mask"
          @click.stop="closeSearchFocus"
      ></div>
    </Transition>
    <!-- 搜索结果 -->
    <SearchSuggest @to-search="toSearch"/>
  </div>
</template>

<style lang="scss" scoped>
.search {
  //position: absolute;
  //left: 0;
  -webkit-app-region: no-drag;

  .search-input {
    width: 200px;
    height: 40px;
    border-radius: 50px;
    transition: background-color 0.3s var(--n-bezier),
    width 0.3s var(--n-bezier);
    z-index: 101;

    :deep(input) {
      height: 100%;
      width: 100%;
    }
  }

  &.focus {
    .search-input {
      width: 300px;
    }
  }

  .search-mask {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 100;
    background-color: transparent;
    backdrop-filter: blur(10px);
    -webkit-app-region: no-drag;
  }
}
</style>
