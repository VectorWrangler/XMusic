<script setup lang="ts">
// 主内容
import {useElementSize} from '@vueuse/core'
import {useAuthStore, useDataStore, usePlayStore, useSettingStore, useThemeStore, useUIStore} from '@/stores'
import Provider from '@/components/global/Provider.vue'
import {useBlobURLManager} from '@/service/resource/BlobURLManager'
import {useDesktopLyricEvents} from "@/composables/useDesktopLyricEvents";
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const uiStore = useUIStore()
const dataStore = useDataStore()
const themeStore = useThemeStore()
const settingStore = useSettingStore()
const {initDesktopLyricEvents} = useDesktopLyricEvents()
const playStore = usePlayStore()
const router = useRouter()
function openChat() {
  router.push({ name: 'chat' })
}

const blobURLManager = useBlobURLManager()

const contentRef = ref<HTMLElement | null>(null)

// 主内容高度
const {height: contentHeight} = useElementSize(contentRef)

// 播放栏显示时，主内容区底部留出空间
const mainContentStyle = computed(() => ({
  '--layout-height': contentHeight.value,
  bottom: (uiStore.showPlayBar && playStore.isHasPlayer) ? '80px' : '0',
}))

// 加载背景图
const loadBackgroundImage = async () => {
  if (themeStore.backgroundImgUrl) return
  if (
      themeStore.themeBackgroundMode === 'image' ||
      themeStore.themeBackgroundMode === 'video'
  ) {
    const blob = await dataStore.getBackgroundImage()
    if (blob) {
      const arrayBuffer = await blob.arrayBuffer()
      themeStore.backgroundImgUrl = blobURLManager.createBlobURL(
          arrayBuffer,
          blob.type,
          'background-image',
      )
    }
  }
}

watchEffect(() => {
  uiStore.mainContentHeight = contentHeight.value
})

onMounted(() => {
  loadBackgroundImage()
  initDesktopLyricEvents()
  // 恢复登录态并加载用户数据
  authStore.initUserInfo()
})
</script>

<template>
  <div id="app-layout" @contextmenu.prevent>
    <Provider>
      <Transition name="fade">
        <div
            v-if="
            (themeStore.themeBackgroundMode === 'image' ||
              themeStore.themeBackgroundMode === 'video') &&
            themeStore.backgroundImgUrl
          "
            :key="themeStore.backgroundImgUrl"
            class="background-container"
        >
          <div
              v-if="themeStore.themeBackgroundMode === 'image'"
              class="background-image"
              :style="{
              backgroundImage: `url(${themeStore.backgroundImgUrl})`,
              transform: `scale(${themeStore.backgroundConfig.scale})`,
              filter: `blur(${themeStore.backgroundConfig.blur}px)`,
            }"
          />
          <video
              v-else-if="themeStore.themeBackgroundMode === 'video'"
              class="background-image"
              :src="themeStore.backgroundImgUrl"
              autoplay
              loop
              muted
              :style="{
              objectFit: 'cover',
              transform: `scale(${themeStore.backgroundConfig.scale})`,
              filter: `blur(${themeStore.backgroundConfig.blur}px)`,
            }"
          />
          <div
              class="background-mask"
              :style="{
              backgroundColor: `rgba(0, 0, 0, ${themeStore.backgroundConfig.maskOpacity / 100})`,
            }"
          />
        </div>
      </Transition>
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
            :width="200"
            collapse-mode="width"
            show-trigger="bar"
            bordered
            @collapse="uiStore.menuCollapsed = true"
            @expand="uiStore.menuCollapsed = false"
        >
          <Sider/>
        </n-layout-sider>
        <n-layout id="main-layout">
          <Nav/>
          <n-layout
              ref="contentRef"
              id="main-content"
              :native-scrollbar="false"
              :style="mainContentStyle"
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
            <RouterView v-slot="{ Component }">
              <Transition :name="`router-${settingStore.routeAnimation}`" mode="out-in">
                <div>
                  <KeepAlive
                      v-if="settingStore.useKeepAlive"
                      :max="20"
                      :exclude="['layout']"
                  >
                    <component :is="Component" class="router-view"/>
                  </KeepAlive>
                  <component v-else :is="Component" class="router-view"/>
                </div>
              </Transition>
            </RouterView>
            <n-back-top :right="40" :bottom="uiStore.showPlayBar && playStore.isHasPlayer ? 200 : 120">
              <SvgIcon :size="22" name="Up"/>
            </n-back-top>
            <!--音乐助手浮动按钮-->
            <Teleport to="body">
              <div
                class="chat-float-btn"
                :style="{
                  bottom: `${(uiStore.showPlayBar && playStore.isHasPlayer ? 200 : 120) + 60}px`,
                }"
              >
                <n-float-button @click="openChat">
                  <SvgIcon name="Message" :size="24" />
                </n-float-button>
              </div>
            </Teleport>
          </n-layout>
        </n-layout>
      </n-layout>
      <PlayList/>

      <!--全局播放器-->
      <MainPlayer/>
      <!--全屏播放页-->
      <PlayerProvider>
        <FullPlayer/>
      </PlayerProvider>
    </Provider>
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

.background-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  z-index: -1;
  pointer-events: none;
  overflow: hidden;

  .background-image {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-size: cover;
    background-position: center;
    background-repeat: no-repeat;
    transform-origin: center center;
  }

  .background-mask {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
  }
}

.chat-float-btn {
  position: fixed;
  right: 40px;
  z-index: 100;
}

#main {
  flex: 1;
  height: 100%;
  transition: transform 0.3s var(--n-bezier),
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
