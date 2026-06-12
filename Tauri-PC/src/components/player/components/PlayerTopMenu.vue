<script setup lang="ts">
import { useLyricStore, useUIStore } from '@/stores'

const uiStore = useUIStore()
const lyricStore = useLyricStore()

const { isFullscreen, toggle: toggleFullscreen } = useFullscreen()
</script>

<template>
  <div class="full-player-top-menu">
    <Transition name="fade" mode="out-in">
      <div v-show="uiStore.playerMetaShow" class="menu-content" data-tauri-drag-region>
        <n-flex class="left" data-tauri-no-drag-region>
          <div
            v-if="lyricStore.hasLrc"
            :class="['menu-icon', { open: uiStore.pureLyricMode }]"
            @click="uiStore.pureLyricMode = !uiStore.pureLyricMode"
          >
            <SvgIcon name="TextPlay" />
          </div>
        </n-flex>
        <n-flex class="right" justify="end" data-tauri-no-drag-region>
          <div class="menu-icon" @click="toggleFullscreen">
            <SvgIcon :name="isFullscreen ? 'FullscreenExit' : 'Fullscreen'" />
          </div>
          <div
            v-if="!isFullscreen"
            class="menu-icon"
            @click="uiStore.showFullPlayer = false"
          >
            <SvgIcon name="Down" />
          </div>
        </n-flex>
      </div>
    </Transition>
  </div>
</template>

<style scoped lang="scss">
.full-player-top-menu {
  position: absolute;
  top: 0;
  width: 100%;
  min-height: 80px;
  overflow: hidden;
  z-index: 100;
  cursor: pointer;
  .menu-content {
    display: flex;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
    width: 100%;
    height: 100%;
  }
  .left,
  .right {
    padding: 20px;
    transition: opacity 0.3s;
    .menu-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 40px;
      height: 40px;
      border-radius: 8px;
      transition:
        opacity 0.3s,
        background-color 0.3s,
        transform 0.3s;
      cursor: pointer;
      .n-icon {
        font-size: 28px;
        color: rgb(var(--main-cover-color));
      }
      &:hover {
        transform: scale(1.05);
        background-color: rgba(var(--main-cover-color), 0.14);
        opacity: 1;
      }
      &:active {
        transform: scale(1);
      }
    }
  }
  .left {
    .menu-icon {
      opacity: 0.6;
      &.open {
        opacity: 1;
        &:hover {
          opacity: 1;
        }
      }
      &:hover {
        opacity: 0.6;
      }
    }
  }
}
</style>
