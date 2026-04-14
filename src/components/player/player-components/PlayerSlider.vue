<script setup lang="ts">
import { usePlayStore, useSettingStore } from '@/stores'
import { LyricLine } from '@applemusic-like-lyrics/lyric'
import { useAudioPlayer } from '@/composables/useAudioPlayer'
import { msToTime } from '@/utils/time'

withDefaults(defineProps<{ showTooltip?: boolean }>(), { showTooltip: true })

const player = useAudioPlayer()
const playStore = usePlayStore()
const settingStore = useSettingStore()

// 拖动时的临时值
const dragValue = ref(0)
// 是否拖动
const isDragging = ref(false)
const sliderProgress = computed({
  // 获取进度
  get: () => {
    return isDragging.value ? dragValue.value : playStore.currentTime
  },
  // 设置进度
  set: (newValue) => {
    if (isDragging.value) {
      dragValue.value = newValue
      return
    }
    // 结束或者为点击
    useThrottleFn((value: number) => setSeek(value), 30)
  },
})

// 开始拖拽
const startDrag = () => {
  isDragging.value = true
  // 立即赋值当前时间
  dragValue.value = playStore.currentTime
}

// 结束拖拽
const endDrag = () => {
  isDragging.value = false
  // 直接更改进度
  setSeek(dragValue.value)
}

/**
 * 二分查找当前时间对应的歌词索引
 */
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

/**
 * 获取当前时间最近一句歌词
 * @param value 当前时间
 * @returns 最近一句歌词的开始时间和内容
 */
const getCurrentLyric = (value: number) => {
  const lyric = toRaw(playStore.songLyric.lrcData)
  if (!lyric?.length) return null
  const idx = getLyricIndex(lyric, value)
  const nearestLyric = idx !== -1 ? lyric[idx] : null

  return {
    time: nearestLyric?.startTime,
    text: nearestLyric?.words?.[0]?.word || '',
  }
}

// 调节进度
const setSeek = (value: number) => {
  // 歌词吸附
  if (settingStore.progressAdjustLyric) {
    const lyric = toRaw(playStore.songLyric.lrcData)
    if (lyric?.length) {
      const currentLineIdx = getLyricIndex(lyric, value)

      // 优先检查下一行（预备开始）
      // 无论当前是否有行，只要下一行够近，就吸附到下一行
      const nextLineIdx = currentLineIdx + 1
      if (nextLineIdx < lyric.length) {
        const nextLine = lyric[nextLineIdx]
        if (nextLine.startTime - value <= 2500) {
          player.seek(nextLine.startTime)
          return
        }
      }
      // 查当前行（重新开始）
      // 解决纯音乐被拉回的问题：如果距离当前行开头太远（>10s），则视为 Instrumental 或 Gap，不吸附
      if (currentLineIdx !== -1) {
        const currentLine = lyric[currentLineIdx]
        const offset = value - currentLine.startTime
        if (offset <= 10000) {
          player.seek(currentLine.startTime)
          return
        }
      }
    }
  }
  player.seek(value)
}

// 格式化提示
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
