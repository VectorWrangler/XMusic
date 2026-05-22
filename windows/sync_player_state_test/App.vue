<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import { invoke } from '@tauri-apps/api/core'
import { listen, type UnlistenFn } from '@tauri-apps/api/event'
import type { NowPlayingPositionSync, NowPlayingSnapshot } from '@shared/now_playing'
import type { LyricLine, LyricWord } from '@shared/lyrics'
const snapshot = ref<NowPlayingSnapshot | null>(null)
const positionSync = ref<NowPlayingPositionSync | null>(null)
const primaryIndex = ref(-1)
const currentTimeMs = ref(0)
const lyricContainerRef = ref<HTMLElement | null>(null)
let unlisteners: UnlistenFn[] = []
let rafId: number | null = null

let anchorPosition = 0
let anchorPerf = 0
const DRIFT_THRESHOLD = 300

const trackName = computed(() => snapshot.value?.track?.name || '等待播放...')
const isPlaying = computed(() => snapshot.value?.playing || false)
const lyricLines = computed(() => snapshot.value?.lyric || [])
const currentTime = computed(() => Math.round(currentTimeMs.value / 1000))
const duration = computed(() => Math.round((snapshot.value?.track?.duration || 0) / 1000))
const progress = computed(() => {
  const dur = snapshot.value?.track?.duration || 1
  return Math.min((currentTimeMs.value / dur) * 100, 100)
})

function getPrimaryIndex(lines: LyricLine[], timeMs: number): number {
  if (!lines.length) return -1
  for (let i = lines.length - 1; i >= 0; i--) {
    if (timeMs >= lines[i].startTime) {
      return i
    }
  }
  return -1
}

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

function updateAll() {
  if (!snapshot.value) return

  if (snapshot.value.playing) {
    const elapsed = performance.now() - anchorPerf
    currentTimeMs.value = anchorPosition + elapsed
  }

  const idx = getPrimaryIndex(lyricLines.value, currentTimeMs.value)
  if (idx !== primaryIndex.value) {
    primaryIndex.value = idx
  }
}

function startRAF() {
  if (rafId !== null) return
  const loop = () => {
    updateAll()
    rafId = requestAnimationFrame(loop)
  }
  rafId = requestAnimationFrame(loop)
}

function stopRAF() {
  if (rafId !== null) {
    cancelAnimationFrame(rafId)
    rafId = null
  }
}

onMounted(async () => {
  try {
    const u1 = await listen<NowPlayingSnapshot>('now-playing-lyric-change', (event) => {
      snapshot.value = event.payload
      anchorPosition = event.payload.position
      anchorPerf = performance.now()
      currentTimeMs.value = event.payload.position
      primaryIndex.value = getPrimaryIndex(event.payload.lyric, event.payload.position)
    })
    unlisteners.push(u1)
  } catch {}

  try {
    const u2 = await listen<NowPlayingPositionSync>(
      'now-playing-position-sync',
      (event) => {
        positionSync.value = event.payload
        if (snapshot.value) {
          snapshot.value.playing = event.payload.playing
        }

        if (!event.payload.playing) {
          currentTimeMs.value = event.payload.position
          anchorPosition = event.payload.position
          anchorPerf = performance.now()
        } else {
          const elapsed = performance.now() - anchorPerf
          const projected = anchorPosition + elapsed
          const drift = Math.abs(event.payload.position - projected)
          if (drift > DRIFT_THRESHOLD) {
            anchorPosition = event.payload.position
            anchorPerf = performance.now()
          }
        }
      },
    )
    unlisteners.push(u2)
  } catch {}

  try {
    const snap = await invoke<NowPlayingSnapshot>('request_now_playing_snapshot')
    if (snap) {
      snapshot.value = snap
      anchorPosition = snap.position
      anchorPerf = performance.now()
      currentTimeMs.value = snap.position
      primaryIndex.value = getPrimaryIndex(snap.lyric, snap.position)
    }
  } catch {}
  startRAF()
})

onBeforeUnmount(() => {
  stopRAF()
  for (const unlisten of unlisteners) unlisten()
  unlisteners = []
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
                active: isWordActive(w, currentTimeMs),
                passed: isWordPassed(w, currentTimeMs),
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
  background: #ff9800;
  flex-shrink: 0;
}

.dot.playing {
  background: #4caf50;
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
