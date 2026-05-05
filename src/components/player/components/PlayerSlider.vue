<script setup lang="ts">
import { usePlayStore, useSettingStore } from '@/stores'
import { LyricLine } from '@applemusic-like-lyrics/lyric'
import { useAudioManager } from '@/service/audio-player/AudioManager'
import { msToTime } from '@/utils/time'
import { useThrottleFn } from '@vueuse/core'
import { useLyricStore } from '@/stores/lyric'

withDefaults(defineProps<{ showTooltip?: boolean }>(), { showTooltip: true })

const { seek } = useAudioManager()
const playStore = usePlayStore()
const lyricStore = useLyricStore()
const settingStore = useSettingStore()

const dragValue = ref(0)
const isDragging = ref(false)

const throttledSeek = useThrottleFn((value: number) => {
  setSeek(value)
}, 30)

const sliderProgress = computed({
  get: () => (isDragging.value ? dragValue.value : playStore.currentTime),
  set: (newValue) => {
    if (isDragging.value) {
      dragValue.value = newValue
      return
    }
    throttledSeek(newValue)
  },
})

const startDrag = () => {
  isDragging.value = true
  dragValue.value = playStore.currentTime
}

const endDrag = () => {
  isDragging.value = false
  setSeek(dragValue.value)
}

const getLyricIndex = (lyric: LyricLine[], value: number) => {
  let low = 0
  let high = lyric.length - 1
  let idx = -1
  while (low <= high) {
    const mid = Math.floor((low + high) / 2)
    if (lyric[mid].startTime <= value) {
      idx = mid
      low = mid + 1
    } else {
      high = mid - 1
    }
  }
  return idx
}

const getCurrentLyric = (value: number) => {
  const lyric = toRaw(lyricStore.currentLyric.lrcData)
  if (!lyric?.length) return null
  const idx = getLyricIndex(lyric, value)
  const nearestLyric = idx !== -1 ? lyric[idx] : null

  return {
    time: nearestLyric?.startTime,
    text: nearestLyric?.words?.[0]?.word || '',
  }
}

const setSeek = (value: number) => {
  if (settingStore.progressAdjustLyric) {
    const lyric = toRaw(lyricStore.currentLyric.lrcData)
    if (lyric?.length) {
      const currentLineIdx = getLyricIndex(lyric, value)

      const nextLineIdx = currentLineIdx + 1
      if (nextLineIdx < lyric.length) {
        const nextLine = lyric[nextLineIdx]
        if (nextLine.startTime - value <= 2500) {
          seek(nextLine.startTime)
          return
        }
      }
      if (currentLineIdx !== -1) {
        const currentLine = lyric[currentLineIdx]
        const offset = value - currentLine.startTime
        if (offset <= 10000) {
          seek(currentLine.startTime)
          return
        }
      }
    }
  }
  seek(value)
}

const formatTooltip = (value: number) => {
  const nearestLyric = getCurrentLyric(value)
  return nearestLyric?.text?.length
    ? `${msToTime(value)} / ${nearestLyric.text.length > 30 ? nearestLyric.text.slice(0, 30) + '...' : nearestLyric.text}`
    : msToTime(value)
}
</script>

<template>
  <n-slider
    v-model:value="sliderProgress"
    :key="playStore.playSong?.id"
    :step="0.01"
    :min="0"
    :max="playStore.duration"
    :keyboard="false"
    :format-tooltip="formatTooltip"
    :tooltip="showTooltip"
    :class="['player-slider', { drag: isDragging }]"
    @dragstart="startDrag"
    @dragend="endDrag"
  />
</template>

<style scoped lang="scss">
.player-slider {
  width: 100%;
  &:not(.drag) {
    :deep(.n-slider-rail) {
      .n-slider-rail__fill {
        transition: width 0.3s;
      }
      .n-slider-handle-wrapper {
        will-change: auto;
        transition: left 0.3s;
      }
    }
  }
  :deep(.n-slider-handles) {
    .n-slider-handle {
      opacity: 0;
      transform: scale(0.6);
    }
  }
  &:hover,
  &.drag {
    :deep(.n-slider-handles) {
      .n-slider-handle {
        opacity: 1;
        transform: scale(1);
      }
    }
  }
}
</style>
