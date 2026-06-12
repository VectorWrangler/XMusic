<script setup lang="ts">
import { AMLyricRenderRef } from '@/components/AMLL/AMLyricRender.vue'
import { useLyricStore, usePlayStore, useUIStore } from '@/stores'
import { LyricLine } from '@applemusic-like-lyrics/core'
import { LyricLineMouseEvent } from '@applemusic-like-lyrics/core'
import { useAudioManager } from '@/service/audio-player/AudioManager'
import { cloneDeep } from 'lodash-es'

defineProps({
  currentTime: {
    type: Number,
    default: 0,
  },
})

const uiStore = useUIStore()
const playStore = usePlayStore()
const lyricStore = useLyricStore()
const { seek } = useAudioManager()

const amLyricRenderRef = ref<AMLyricRenderRef | null>(null)

// 当前歌词
const amLyricData = computed((): LyricLine[] => {
  const { currentLyric } = lyricStore
  if (!currentLyric) return []

  const useYrc = currentLyric.yrcData.length
  const lyrics = useYrc ? currentLyric.yrcData : currentLyric.lrcData

  if (!Array.isArray(lyrics) || lyrics.length === 0) return []

  return cloneDeep(lyrics) as LyricLine[]
})

// 是否有对唱行
const hasDuet = computed(() => amLyricData.value?.some((line) => line.isDuet) ?? false)

const jumpSeek = (line: LyricLineMouseEvent) => {
  const lineContent = line.line.getLine()
  const lyricTargetTime = lineContent?.startTime
  if (
    typeof lyricTargetTime !== 'number' ||
    !Number.isFinite(lyricTargetTime) ||
    lyricTargetTime < 0
  ) {
    return
  }
  amLyricRenderRef.value?.setCurrentTime(lyricTargetTime, true)
  seek(lyricTargetTime)
}
</script>

<template>
  <Transition name="fade" mode="out-in">
    <div
      :key="playStore.playSong.id"
      :class="[
        'lyric-am',
        {
          pure: uiStore.pureLyricMode,
          duet: hasDuet,
        },
      ]"
      :style="{
        '--amll-lp-color': 'rgb(var(--main-cover-color, 239 239 239))',
        '--amll-lp-hover-bg-color': uiStore.playerMetaShow
          ? 'rgba(var(--main-cover-color), 0.08)'
          : 'transparent',
        '--amll-lyric-right-padding': '10px',
      }"
    >
      <div v-if="lyricStore.loading" class="lyric-loading">歌词加载中...</div>
      <AMLyricRender
        v-else
        ref="amLyricRenderRef"
        :lyric-lines="amLyricData"
        :current-time="currentTime"
        :playing="playStore.playStatus"
        :enable-blur="false"
        :align-position="0.25"
        :align-anchor="'top'"
        :word-fade-width="0.5"
        :style="{
          '--display-count-down-show': 'flex',
          '--amll-lp-font-size': 'calc(46 / 1080 * 100vh)',
          'font-weight': '700',
        }"
        class="am-lyric"
        @line-click="jumpSeek"
      />
    </div>
  </Transition>
</template>

<style scoped lang="scss">
.lyric-am {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  isolation: isolate;
  :deep(.am-lyric) {
    width: 100%;
    height: 100%;
  }
}
</style>
