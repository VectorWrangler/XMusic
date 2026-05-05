<script setup lang="ts">
import { usePlayStore, useSettingStore } from '@/stores'

const playStore = usePlayStore()
const settingStore = useSettingStore()

const getCoverUrl = () => {
  if (playStore.playSong.coverSize?.xl) {
    return playStore.playSong.coverSize?.xl
  } else {
    return playStore.playSong.cover
  }
}
</script>

<template>
  <!--全屏封面-->
  <div
    v-if="settingStore.playerType === 'fullscreen'"
    class="full-screen"
    style="--gradient-percent: 15%"
  >
    <XImg :src="getCoverUrl()" :alt="playStore.playSong.name" />
  </div>
  <!--普通封面-->
  <div
    v-else
    :class="['player-cover', settingStore.playerType, { playing: playStore.playStatus }]"
  >
    <!--封面图-->
    <XImg
      :key="getCoverUrl()"
      :src="getCoverUrl()"
      :observe-visibility="false"
      object-fit="cover"
      class="cover-img"
    />
  </div>
</template>

<style scoped lang="scss">
.full-screen {
  position: fixed;
  left: 0;
  top: 0;
  height: 100vh;
  width: 60vw;
  z-index: 0;
  mask-image: linear-gradient(to right, #000 var(--gradient-percent), transparent 100%);
  -webkit-mask-image: linear-gradient(
    to right,
    #000 var(--gradient-percent),
    transparent 100%
  );
  :deep(img) {
    object-fit: cover;
    width: 100%;
    height: 100%;
  }
}
.player-cover {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 70%;
  max-width: 50vh;
  height: auto;
  aspect-ratio: 1 / 1;
  transition:
    transform 0.5s cubic-bezier(0.34, 1.56, 0.64, 1),
    width 0.3s;
  .cover-img {
    width: 100%;
    height: 100%;
    z-index: 1;
    box-shadow: 0 0 20px 10px rgba(0, 0, 0, 0.1);
    transition: opacity 0.1s ease-in-out;
  }
  &.cover {
    border-radius: 32px;
    overflow: hidden;
    transform: scale(0.9);
    &.playing {
      transform: scale(1);
    }
  }
  &.playing {
    .pointer {
      transform: rotate(-8deg);
    }
    .cover-img {
      animation-play-state: running;
    }
  }
}
</style>
