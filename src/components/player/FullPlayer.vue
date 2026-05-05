<script setup lang="ts">
import {
  useLyricStore,
  usePlayStore,
  useSettingStore,
  useThemeStore,
  useUIStore,
} from '@/stores'
import PlayerCover from '@/components/player/components/PlayerCover.vue'
import PlayerData from '@/components/player/components/PlayerData.vue'
import PlayerControl from '@/components/player/components/PlayerControl.vue'

const uiStore = useUIStore()
const playStore = usePlayStore()
const themeStore = useThemeStore()
const lyricStore = useLyricStore()
const settingStore = useSettingStore()

/** 封面主颜色 */
const mainCoverColor = useCssVar('--main-cover-color', document.documentElement)

/** 播放器样式是否为全屏封面 */
const isFullscreenType = computed(() => settingStore.playerType === 'fullscreen')

/** 没有歌词 */
const noLrc = computed<boolean>(() => {
  const noNormalLrc = !lyricStore.hasLrc
  const noYrcAvailable = !lyricStore.hasYrc
  return noNormalLrc && noYrcAvailable
})

/** 是否处于纯净歌词模式 */
const pureLyricMode = computed<boolean>(() => uiStore.pureLyricMode && lyricStore.hasLrc)

/** 主内容 key */
const playerContentKey = computed(
  () => `${playStore.playSong.id}-${uiStore.pureLyricMode}`,
)

/** 主内容 class */
const playerContentClasses = computed(() => ({
  'no-lrc': noLrc.value,
  'full-screen': isFullscreenType.value,
  pure: pureLyricMode.value && lyricStore.hasLrc,
}))

/** 是否显示左侧封面区域 */
const showLeftContent = computed(() => !pureLyricMode.value && !isFullscreenType.value)

/** 是否显示右侧 PlayerData */
const showRightPlayerData = computed(
  () => (pureLyricMode.value && lyricStore.hasLrc) || isFullscreenType.value,
)

/** 是否显示全屏封面 */
const showFullScreenCover = computed(() => isFullscreenType.value && !pureLyricMode.value)

/** 数据是否居中 */
const playerDataCenter = computed<boolean>(
  () =>
    !lyricStore.hasLrc || uiStore.pureLyricMode || settingStore.playerType === 'record',
)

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

onMounted(() => {
  mainCoverColor.value = themeStore.mainColor
})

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
        <!--顶部菜单-->
        <PlayerTopMenu @mouseenter.stop="stopHide" @mouseleave.stop="resumeHide" />
        <!-- 全屏封面 -->
        <PlayerCover v-if="showFullScreenCover" />
        <!--主内容-->
        <Transition name="zoom" mode="out-in">
          <div
            :key="playerContentKey"
            :class="['player-content', playerContentClasses]"
            @mousemove="playerMove"
          >
            <!--左侧封面和数据-->
            <Transition name="zoom">
              <div
                v-if="showLeftContent"
                :key="playStore.playSong.id"
                class="content-left"
                style="width: 50%; max-width: 50%"
              >
                <PlayerCover />
                <PlayerData :center="playerDataCenter" />
              </div>
            </Transition>
            <!-- 右侧歌词 -->
            <div class="content-right" style="width: 50%; max-width: 50%">
              <PlayerData
                v-if="showRightPlayerData"
                :center="pureLyricMode || noLrc"
                :light="!(isFullscreenType && noLrc)"
              />
              <LyricPlayer v-if="!noLrc" />
            </div>
          </div>
        </Transition>
        <PlayerControl @mouseenter.stop="stopHide" @mouseleave.stop="resumeHide" />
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
  .player-content {
    position: absolute;
    display: flex;
    flex-direction: row;
    justify-content: center;
    align-items: center;
    width: 100%;
    height: calc(100vh - 160px);
    transition:
      opacity 0.3s cubic-bezier(0.34, 1.56, 0.64, 1),
      transform 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
    .content-left {
      position: absolute;
      left: 0;
      flex: 1;
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      transition:
        width 0.5s cubic-bezier(0.34, 1.56, 0.64, 1),
        opacity 0.5s cubic-bezier(0.34, 1.56, 0.64, 1),
        transform 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
    }
    .content-right {
      position: absolute;
      right: 0;
      flex: 1;
      height: 100%;
      display: flex;
      flex-direction: column;
      mix-blend-mode: var(--lyric-blend-mode);
      transition:
        width 0.5s cubic-bezier(0.34, 1.56, 0.64, 1) 0.5s,
        opacity 0.3s ease;
      .player-data {
        margin-top: 0;
        margin-bottom: 26px;
      }
      &.hidden {
        opacity: 0;
        pointer-events: none;
      }
    }
    &.pure {
      .content-right {
        align-items: center;
        width: 100% !important;
        max-width: 100% !important;
      }
    }
    &.no-lrc {
      &:not(.full-screen) {
        .content-left {
          width: 50% !important;
          transform: translateX(50%);
        }
        .content-right {
          opacity: 0;
          pointer-events: none;
        }
      }
      &.full-screen {
        .content-right {
          .player-data {
            width: 100%;
            max-width: 100%;
            transform: translateY(30vh);
          }
        }
      }
    }
  }
}
</style>
