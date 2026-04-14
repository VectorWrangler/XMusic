<script setup lang="ts">
import { usePlayStore, useSettingStore, useUIStore } from '@/stores'
import PlayerSlider from '@/components/player/player-components/PlayerSlider.vue'
import { coverLoaded } from '@/utils/helper'

const uiStore = useUIStore()
const playStore = usePlayStore()
const settingStore = useSettingStore()

const playerRef = ref<HTMLElement | null>(null)
</script>

<template>
  <div
    ref="playerRef"
    :class="[
      'main-player',
      {
        show: playStore.isHasPlayer && uiStore.showPlayBar,
        player: uiStore.showFullPlayer,
      },
    ]"
  >
    <!-- 进度条 -->
    <PlayerSlider />
    <!-- 信息 -->
    <div :class="['play-data', { 'hidden-cover': settingStore.hiddenCovers.player }]">
      <!-- 封面 -->
      <Transition name="fade">
        <div
          v-if="!settingStore.hiddenCovers.player"
          :key="playStore.playSong.cover"
          class="cover"
          @click.stop="uiStore.showFullPlayer = true"
        >
          <n-image
            :src="playStore.songCover"
            :alt="playStore.songCover"
            class="cover-img"
            preview-disabled
            @load="coverLoaded"
          >
            <template #placeholder>
              <div class="cover-loading">
                <img src="/img/song.jpg?asset" class="loading-img" alt="loading-img" />
              </div>
            </template>
          </n-image>
          <!-- 打开播放器 -->
          <SvgIcon name="Expand" :size="30" />
        </div>
      </Transition>
    </div>
  </div>
</template>

<style scoped lang="scss">
.main-player {
  position: fixed;
  left: 0;
  bottom: -90px;
  height: 80px;
  padding: 0 15px;
  width: 100%;
  background-color: var(--surface-container-hex);
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  transition: bottom 0.3s;
  z-index: 10;
  &.show {
    bottom: 0;
  }
  .player-slider {
    position: absolute;
    width: 100%;
    height: 16px;
    top: -8px;
    left: 0;
    margin: 0;
    --n-rail-height: 3px;
    --n-handle-size: 14px;
  }
}
</style>
