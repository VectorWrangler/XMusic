<template>
  <div class="player-test">
    <h2>🎵 音频播放器测试</h2>

    <!-- 频谱可视化 - 左右对称 -->
    <canvas
      ref="canvasRef"
      width="800"
      height="200"
      class="visualizer"
      style="background: #0a0a14; border-radius: 8px"
    ></canvas>

    <!-- 播放状态显示 -->
    <div class="status">
      <div>当前歌曲: {{ store.playSong.name }}</div>
      <div>
        状态:
        {{ store.playLoading ? '加载中...' : store.playStatus ? '播放中' : '已暂停' }}
      </div>
      <div>进度: {{ store.progress.toFixed(1) }}%</div>
      <div>音量: {{ (spectrumData.average * 100).toFixed(1) }}%</div>
    </div>

    <!-- 歌曲列表 -->
    <div class="song-list">
      <div class="list-header">
        <span>歌曲列表 ({{ songs.length }} 首)</span>
      </div>
      <div class="list-container">
        <div
          v-for="(song, index) in songs"
          :key="song.id"
          class="song-item"
          :class="{ active: store.playSong.id === song.id }"
          @click="playSongByIndex(index)"
        >
          <span class="song-index">{{ index + 1 }}</span>
          <span class="song-name">{{ song.name }}</span>
          <span class="song-artist">{{ formatArtists(song.artists) }}</span>
          <span class="song-status">
            {{ store.playSong.id === song.id && store.playStatus ? '▶️' : '' }}
          </span>
        </div>
      </div>
    </div>

    <!-- 控制按钮 -->
    <div class="controls">
      <button @click="playPrev" :disabled="songs.length === 0">⏮ 上一首</button>
      <button @click="store.playStatus ? pause() : resume()" :disabled="songs.length === 0">
        {{ store.playStatus ? '⏸ 暂停' : '▶ 播放' }}
      </button>
      <button @click="playNext" :disabled="songs.length === 0">⏭ 下一首</button>
      <button @click="stop" :disabled="songs.length === 0">⏹ 停止</button>
    </div>

    <!-- 循环模式 -->
    <div class="mode-controls">
      <button
        v-for="mode in loopModes"
        :key="mode.value"
        class="mode-btn"
        :class="{ active: store.loopMode === mode.value }"
        @click="setLoopMode(mode.value)"
      >
        {{ mode.label }}
      </button>
    </div>

    <!-- 音量控制 -->
    <div class="volume">
      <span>🔊</span>
      <input
        type="range"
        min="0"
        max="1"
        step="0.01"
        v-model="store.playVolume"
        @input="setVolume(store.playVolume)"
      />
      <span>{{ (store.playVolume * 100).toFixed(0) }}%</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { usePlayStore } from '@/stores/play'
import { useAudioPlayer } from '@/composables/useAudioPlayer'
import type { SongType } from '@/types/main'
import type { LoopMode } from '@/stores/play'

// ✅ 直接导入 JSON 文件
import songsData from '@/test-data/playList.json'

const store = usePlayStore()
const { play, pause, resume, stop, setVolume, setLoopMode, spectrumData } = useAudioPlayer()

const canvasRef = ref<HTMLCanvasElement>()

// ✅ 直接使用导入的数据
const songs = ref<SongType[]>(songsData as SongType[])

// 循环模式选项
const loopModes: { value: LoopMode; label: string }[] = [
  { value: 'listLoop', label: '🔁 列表循环' },
  { value: 'singleLoop', label: '🔂 单曲循环' },
  { value: 'shuffle', label: '🔀 随机播放' },
]

// 格式化歌手名
function formatArtists(artists: string | any[]): string {
  if (Array.isArray(artists)) {
    return artists.map(a => a.name || a).join(' & ')
  }
  return String(artists)
}

// 初始化播放列表
onMounted(() => {
  if (songs.value.length > 0) {
    store.setPlayList(songs.value)
    console.log(`✅ 加载了 ${songs.value.length} 首歌曲`)
  }
})

// 播放指定索引的歌曲
async function playSongByIndex(index: number) {
  if (index < 0 || index >= songs.value.length) return

  store.playIndex = index
  await play(songs.value[index])
}

// 播放上一首
function playPrev() {
  if (songs.value.length === 0) return

  const currentIndex = store.playIndex
  let prevIndex: number

  if (store.loopMode === 'shuffle') {
    prevIndex = Math.floor(Math.random() * songs.value.length)
  } else {
    prevIndex = currentIndex <= 0 ? songs.value.length - 1 : currentIndex - 1
  }

  playSongByIndex(prevIndex)
}

// 播放下一首
function playNext() {
  if (songs.value.length === 0) return

  const currentIndex = store.playIndex
  let nextIndex: number

  if (store.loopMode === 'shuffle') {
    nextIndex = Math.floor(Math.random() * songs.value.length)
  } else {
    nextIndex = currentIndex === -1 ? 0 : (currentIndex + 1) % songs.value.length
  }

  playSongByIndex(nextIndex)
}

// 绘制频谱 - 左右对称版本
watch(spectrumData, ({ frequency }) => {
  const canvas = canvasRef.value
  if (!canvas) return

  const ctx = canvas.getContext('2d')
  if (!ctx) return

  const w = canvas.width
  const h = canvas.height
  const centerX = w / 2
  const barWidth = w / frequency.length / 2

  ctx.clearRect(0, 0, w, h)

  const gradientLeft = ctx.createLinearGradient(centerX, h, 0, h)
  gradientLeft.addColorStop(0, '#00bcd4')
  gradientLeft.addColorStop(1, '#ff4081')

  const gradientRight = ctx.createLinearGradient(centerX, h, w, h)
  gradientRight.addColorStop(0, '#00bcd4')
  gradientRight.addColorStop(1, '#ff4081')

  for (let i = 0; i < frequency.length; i++) {
    const value = frequency[i]
    const barHeight = (value / 255) * h

    ctx.fillStyle = gradientLeft
    const leftX = centerX - (i + 1) * barWidth
    ctx.fillRect(leftX, h - barHeight, barWidth - 1, barHeight)

    ctx.fillStyle = gradientRight
    const rightX = centerX + i * barWidth
    ctx.fillRect(rightX, h - barHeight, barWidth - 1, barHeight)
  }

  ctx.strokeStyle = 'rgba(255, 255, 255, 0.2)'
  ctx.lineWidth = 1
  ctx.beginPath()
  ctx.moveTo(centerX, 0)
  ctx.lineTo(centerX, h)
  ctx.stroke()
})
</script>

<style scoped>
.player-test {
  touch-action: pan-y;
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  background: #1e1e2f;
  border-radius: 16px;
  color: white;
}

.visualizer {
  width: 100%;
  height: auto;
  margin-bottom: 20px;
}

.status {
  background: #2a2a40;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.status div {
  margin: 4px 0;
}

.song-list {
  margin-bottom: 20px;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding: 0 8px;
  font-weight: bold;
  color: #aaa;
}

.list-container {
  max-height: 200px;
  overflow-y: auto;
  background: #2a2a40;
  border-radius: 8px;
}

.song-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  cursor: pointer;
  border-bottom: 1px solid #3a3a5c;
  transition: background 0.2s;
}

.song-item:hover {
  background: #3a3a5c;
}

.song-item.active {
  background: #00bcd4;
  color: white;
}

.song-index {
  width: 40px;
  color: #888;
}

.song-item.active .song-index {
  color: white;
}

.song-name {
  flex: 2;
  font-weight: 500;
}

.song-artist {
  flex: 1;
  color: #aaa;
  font-size: 0.9em;
}

.song-item.active .song-artist {
  color: rgba(255, 255, 255, 0.8);
}

.song-status {
  width: 30px;
  text-align: center;
}

.controls {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  justify-content: center;
}

.controls button {
  background: #3a3a5c;
  border: none;
  color: white;
  padding: 10px 20px;
  border-radius: 24px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.controls button:hover:not(:disabled) {
  background: #5a5a8c;
}

.controls button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.mode-controls {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  justify-content: center;
}

.mode-btn {
  background: #2a2a40;
  border: none;
  color: #aaa;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.mode-btn:hover {
  background: #3a3a5c;
  color: white;
}

.mode-btn.active {
  background: #00bcd4;
  color: white;
}

.volume {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 8px;
}

.volume input {
  flex: 1;
  height: 4px;
  -webkit-appearance: none;
  background: #3a3a5c;
  border-radius: 2px;
}

.volume input::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 16px;
  height: 16px;
  background: #00bcd4;
  border-radius: 50%;
  cursor: pointer;
}
</style>