<script setup lang="ts">
// 主内容
import { useElementSize } from '@vueuse/core'
import SvgIcon from '@/components/global/SvgIcon.vue'
import { useUIStore } from '@/stores'
import Sider from '@/components/layout/Sider.vue'

const uiStore = useUIStore()

const contentRef = ref<HTMLElement | null>(null)

// 主内容高度
const { height: contentHeight } = useElementSize(contentRef)
</script>

<template>
  <div id="app-layout">
    <!-- 主框架 -->
    <n-layout id="main" has-sider>
      <!-- 侧边栏 -->
      <n-layout-sider
        id="main-sider"
        :content-style="{
          overflow: 'hidden',
          height: '100%',
          padding: '0',
        }"
        :native-scrollbar="false"
        :collapsed="uiStore.menuCollapsed"
        :collapsed-width="64"
        :width="240"
        collapse-mode="width"
        show-trigger="bar"
        bordered
        @collapse="uiStore.menuCollapsed = true"
        @expand="uiStore.menuCollapsed = false"
      >
        <Sider />
      </n-layout-sider>
      <n-layout id="main-layout">
        <Nav />
        <n-layout
          ref="contentRef"
          id="main-content"
          :native-scrollbar="false"
          :style="{ '--layout-height': contentHeight }"
          :content-style="{
            display: 'grid',
            gridTemplateRows: '1fr',
            minHeight: '100%',
            padding: '0 24px',
          }"
          position="absolute"
          embedded
        >
          <!-- 路由页面 -->
          <router-view />
          <n-back-top :right="40" :bottom="120">
            <SvgIcon :size="22" name="Up" />
          </n-back-top>
        </n-layout>
      </n-layout>
    </n-layout>
    <!--<SongPlayList />-->
    <!--&lt;!&ndash;全局播放器&ndash;&gt;-->
    <!--<MainPlayer />-->
    <!--&lt;!&ndash;全屏播放页&ndash;&gt;-->
    <!--<FullPlayer />-->
  </div>
</template>

<style scoped>
#app-layout {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  position: relative;
}
#main {
  flex: 1;
  height: 100%;
  transition:
    transform 0.3s var(--n-bezier),
    opacity 0.3s var(--n-bezier);
  #main-layout {
    background-color: rgba(var(--background));
  }
  #main-content {
    inset: 70px 0 0 0;
    background-color: transparent;
    transition: bottom 0.3s;
    .router-view {
      position: relative;
      height: 100%;
      &.n-result {
        display: flex;
        flex-direction: column;
        justify-content: center;
      }
    }
  }
}
</style>
