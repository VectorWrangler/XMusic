<script setup lang="ts">
import { usePlayStore, useSettingStore } from '@/stores'
import AMLyric from '@/components/player/lyric/AMLyric.vue'

const playStore = usePlayStore()
const settingStore = useSettingStore()
</script>

<template>
  <div class="player-lyric">
    <AMLyric v-if="settingStore.useAMLyrics" :currentTime="playStore.currentTime" />
    <!--<DefaultLyric v-else :currentTime="playStore.currentTime" />-->
  </div>
</template>

<style scoped lang="scss">
.player-lyric {
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 0;
  filter: drop-shadow(0px 4px 6px rgba(0, 0, 0, 0.2));
  mask: linear-gradient(
    180deg,
    hsla(0, 0%, 100%, 0) 0,
    hsla(0, 0%, 100%, 0.6) 5%,
    #fff 10%,
    #fff 75%,
    hsla(0, 0%, 100%, 0.6) 85%,
    hsla(0, 0%, 100%, 0)
  );
}
</style>
