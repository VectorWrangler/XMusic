<script setup lang="ts">
import { computed, watch, nextTick, ref, onMounted } from 'vue'
import type { LyricLine, LyricWord } from '@shared/lyrics'
import {
  useNowPlayingSync,
  getNowPlayingCurrentMs,
} from '@windows/shared/useNowPlayingSync'
import { pickPrimaryIndex } from '@windows/shared/utils/lyric_sync'

const { track, lyric, playing, primaryIndex } = useNowPlayingSync({
  pickIndex: pickPrimaryIndex,
  logTag: 'desktop-lyric',
})

const lyricContainerRef = ref<HTMLElement | null>(null)
const displayTimeMs = ref(0)
let rafId: number | null = null

const trackName = computed(() => track.value?.name || '等待播放...')
const isPlaying = computed(() => playing.value)
const lyricLines = computed(() => lyric.value)
const currentTime = computed(() => Math.round(displayTimeMs.value / 1000))
const duration = computed(() => Math.round((track.value?.duration || 0) / 1000))
const progress = computed(() => {
  const dur = track.value?.duration || 1
  return Math.min((displayTimeMs.value / dur) * 100, 100)
})

function isWordActive(word: LyricWord, timeMs: number): boolean {
  return timeMs >= word.startTime && timeMs < word.endTime
}

function isWordPassed(word: LyricWord, timeMs: number): boolean {
  return timeMs >= word.endTime
}

function getCurrentLineElement(index: number): HTMLElement | null {
  if (!lyricContainerRef.value) return null
  const lines = lyricContainerRef.value.querySelectorAll('.lyric-line')
  return lines[index] as HTMLElement | null
}

function scrollToLine(index: number) {
  const line = getCurrentLineElement(index)
  const container = lyricContainerRef.value
  if (!line || !container) return
  const containerHeight = container.clientHeight
  const lineTop = line.offsetTop
  const lineHeight = line.offsetHeight
  container.scrollTo({
    top: lineTop - containerHeight / 2 + lineHeight / 2,
    behavior: 'smooth',
  })
}

watch(primaryIndex, (newIdx) => {
  if (newIdx >= 0) {
    nextTick(() => scrollToLine(newIdx))
  }
})

onMounted(() => {
  const loop = () => {
    displayTimeMs.value = getNowPlayingCurrentMs()
    rafId = requestAnimationFrame(loop)
  }
  rafId = requestAnimationFrame(loop)
})

import { onBeforeUnmount } from 'vue'
onBeforeUnmount(() => {
  if (rafId !== null) {
    cancelAnimationFrame(rafId)
    rafId = null
  }
})
</script>

<template>
  <div class="desktop-lyric">
    <div class="header-bar">
      <span class="dot" :class="{ playing: isPlaying }" />
      <span class="track-name">{{ trackName }}</span>
      <span class="time">{{ currentTime }}s / {{ duration }}s</span>
    </div>
    <div class="progress-bar">
      <div class="progress-fill" :style="{ width: progress + '%' }" />
    </div>
    <div ref="lyricContainerRef" class="lyric-container">
      <div v-if="lyricLines.length === 0" class="placeholder">
        {{ trackName === '等待播放...' ? '等待播放...' : '纯音乐，请欣赏' }}
      </div>
      <div
        v-for="(line, index) in lyricLines"
        :key="index"
        class="lyric-line"
        :class="{ active: index === primaryIndex, inactive: index < primaryIndex }"
      >
        <p class="line-text">
          <template v-if="line.words?.length">
            <span
              v-for="(w, wi) in line.words"
              :key="wi"
              class="word"
              :class="{
                active: isWordActive(w, displayTimeMs),
                passed: isWordPassed(w, displayTimeMs),
              }"
              >{{ w.word }}</span
            >
          </template>
          <span v-else class="word">{{ line.words?.[0]?.word || '' }}</span>
        </p>
        <p v-if="line.translatedLyric" class="line-trans">{{ line.translatedLyric }}</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.desktop-lyric {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  background: black;
  color: #fff;
  font-size: 14px;
  user-select: none;
  -webkit-app-region: drag;
  overflow: hidden;
}

.header-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  flex-shrink: 0;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: red;
  flex-shrink: 0;
}

.dot.playing {
  background: green;
}

.track-name {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 13px;
}

.time {
  color: #aaa;
  font-size: 11px;
  flex-shrink: 0;
}

.progress-bar {
  height: 2px;
  background: rgba(255, 255, 255, 0.1);
  margin: 0 16px;
  flex-shrink: 0;
}

.progress-fill {
  height: 100%;
  background: #4caf50;
  transition: width 0.1s linear;
}

.lyric-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px 24px;
  scroll-behavior: smooth;
}

.lyric-container::-webkit-scrollbar {
  display: none;
}

.placeholder {
  text-align: center;
  color: rgba(255, 255, 255, 0.4);
  padding-top: 40px;
}

.lyric-line {
  padding: 6px 0;
  line-height: 1.6;
}

.lyric-line.inactive {
  opacity: 0.25;
}

.lyric-line.active {
  opacity: 1;
  font-size: 16px;
  font-weight: 500;
}

.line-text {
  display: block;
  word-break: keep-all;
}

.word {
  transition: color 0.15s ease;
  color: rgba(255, 255, 255, 0.35);
}

.lyric-line.active .word {
  color: rgba(255, 255, 255, 0.5);
}

.word.passed {
  color: #4caf50;
}

.lyric-line.active .word.passed {
  color: #4caf50;
}

.word.active {
  color: #fff;
  font-weight: 600;
}

.lyric-line.active .word.active {
  color: #fff;
}

.line-trans {
  display: block;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.45);
  margin-top: 2px;
}

.lyric-line.active .line-trans {
  color: rgba(255, 255, 255, 0.6);
}
</style>
