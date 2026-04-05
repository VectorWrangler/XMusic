<script setup lang="ts">
import { NInput } from 'naive-ui'
import SvgIcon from '../global/SvgIcon.vue'
import { useUIStore } from '@/stores'

const uiStore = useUIStore()

// 输入框搜索限制
const noSideSpace = (value: string) => !value.startsWith(' ')
// 搜索框聚焦
const searchInputToFocus = () => {
  uiStore.searchFocus = true
}
const closeSearchFocus = () => {
  uiStore.searchFocus = false
}
</script>
<template>
  <div :class="['search', { focus: uiStore.searchFocus }]">
    <!-- 搜索框 -->
    <n-input
      ref="searchInputRef"
      v-model:value="uiStore.searchInputValue"
      :input-props="{ autocomplete: 'off' }"
      placeholder="在此输入以搜索"
      :allow-input="noSideSpace"
      class="search-input"
      round
      clearable
      @focus="searchInputToFocus"
      @click.stop
    >
      <template #prefix>
        <SvgIcon :size="18" name="Search" />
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
    transition:
      background-color 0.3s var(--n-bezier),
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
