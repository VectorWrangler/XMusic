<script setup lang="ts">
import { usePlayStore } from '@/stores'
import { useAudioManager } from '@/service/audio-player/AudioManager'

const { setPlaybackRate } = useAudioManager()

const playStore = usePlayStore()
</script>
<template>
  <n-flex align="center" size="large" vertical>
    <n-flex align="center" justify="center">
      <n-tag
        v-for="(item, index) in [0.5, 0.75, 1, 1.25, 1.5, 1.75, 2]"
        :type="playStore.playRate === item ? 'primary' : 'default'"
        :bordered="playStore.playRate === item"
        :key="index"
        size="large"
        round
        @click="setPlaybackRate(item)"
      >
        {{ item }}x
      </n-tag>
    </n-flex>
    <n-text :depth="3"> 当前播放速度： {{ playStore.playRate }}x </n-text>
    <n-slider
      v-model:value="playStore.playRate"
      :step="0.1"
      :min="0.2"
      :max="2"
      :tooltip="false"
      :marks="{
        0.2: '0.2x',
        1: '1x',
        2: '2x',
      }"
      @update:value="(value) => setPlaybackRate(value)"
    />
  </n-flex>
</template>
