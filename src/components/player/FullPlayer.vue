<script setup lang="ts">
import { useSettingStore, useThemeStore, useUIStore } from '@/stores'

const uiStore = useUIStore()
const themeStore = useThemeStore()
const settingStore = useSettingStore()

/** 封面主颜色 */
const mainCoverColor = useCssVar('--main-cover-color', document.documentElement)

/** 播放器样式是否为全屏封面 */
const isFullscreenType = computed(() => settingStore.playerType === 'fullscreen')

const {
  isPending,
  start: startShow,
  stop: stopShow,
} = useTimeoutFn(() => {
  if (settingStore.autoHidePlayerMeta) {
    uiStore.playerMetaShow = false
  }
}, 3000)

/** 鼠标是否在操作区域（菜单/控制栏） */
const inControlArea = ref(false)

const playerMove = useThrottleFn(
  () => {
    uiStore.playerMetaShow = true
    if (settingStore.autoHidePlayerMeta && !isPending.value && !inControlArea.value) {
      startShow()
    }
  },
  300,
  false,
)

const stopHide = () => {
  inControlArea.value = true
  stopShow()
  uiStore.playerMetaShow = true
}

const resumeHide = () => {
  inControlArea.value = false
  if (settingStore.autoHidePlayerMeta) {
    startShow()
  }
}

const playerLeave = () => {
  if (settingStore.autoHidePlayerMeta) {
    uiStore.playerMetaShow = false
    stopShow()
  }
}

watch(
  () => themeStore.mainColor,
  (newVal) => {
    mainCoverColor.value = newVal
  },
)

onBeforeUnmount(() => {
  stopShow()
})
</script>

<template>
  <Teleport to="body">
    <Transition :name="settingStore.playerExpandAnimation" mode="out-in">
      <div
        v-if="uiStore.showFullPlayer"
        :style="{
          cursor: uiStore.playerMetaShow ? 'auto' : 'none',
          '--lyric-blend-mode': settingStore.lyricsBlendMode,
        }"
        class="full-player"
        @mouseleave="playerLeave"
        @mousemove="playerMove"
        @click="playerMove"
      >
        <!-- 背景 -->
        <PlayerBackground />
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped lang="scss">
.full-player {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: rgb(var(--main-cover-color));
  background-color: #00000060;
  backdrop-filter: blur(80px);
  overflow: hidden;
  z-index: 1000;
}
</style>
