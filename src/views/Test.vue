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

    <!-- 控制按钮 -->
    <div class="controls">
      <button @click="testPlay1">🧪 测试歌曲 1</button>
      <button @click="testPlay2">🧪 测试歌曲 2</button>
      <button @click="testPlay3">🧪 测试歌曲 3</button>
    </div>

    <div class="controls">
      <button @click="store.playStatus ? pause() : resume()">
        {{ store.playStatus ? '⏸ 暂停' : '▶ 播放' }}
      </button>
      <button @click="stop">⏹ 停止</button>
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
import { ref, watch } from 'vue'
import { usePlayStore } from '@/stores/play'
import { useAudioPlayer } from '@/composables/useAudioPlayer'
import type { SongType } from '@/types/main'

const store = usePlayStore()
const { play, pause, resume, stop, setVolume, spectrumData } = useAudioPlayer()

const canvasRef = ref<HTMLCanvasElement>()

// ========== 测试歌曲（URL 写死在这里）==========
const testSongs = [
  {
    id: 1,
    name: '992',
    artists: '橙汁&Micskr',
    album: '熬',
    cover: '',
    duration: 0,
    free: 0 as const,
    mv: null,
    path: 'http://127.0.0.1:8080/992%20-%20%E6%A9%99%E6%B1%81%26Micskr.mp3',
  },
  {
    id: 2,
    name: '霸王别姬',
    artists: '薛之谦&张靓颖',
    album: '霸王别姬',
    cover: '',
    duration: 0,
    free: 0 as const,
    mv: null,
    path: 'http://127.0.0.1:8080/%E9%9C%B8%E7%8E%8B%E5%88%AB%E5%A7%AC%20-%20%E8%96%9B%E4%B9%8B%E8%B0%A6%26%E5%BC%A0%E9%9D%93%E9%A2%96.mp3',
  },
  {
    id: 3,
    name: '本地测试音频',
    artists: '本地',
    album: '测试',
    cover: '',
    duration: 0,
    free: 0 as const,
    mv: null,
    path: '/audio/test.mp3',
  },
] as SongType[]

// 测试播放函数
async function testPlay1() {
  console.log('🎵 播放测试歌曲 1')
  await play(testSongs[0])
}

async function testPlay2() {
  console.log('🎵 播放测试歌曲 2')
  await play(testSongs[1])
}

async function testPlay3() {
  console.log('🎵 播放本地测试歌曲')
  await play(testSongs[2])
}

// 绘制频谱 - 左右对称版本
watch(spectrumData, ({ frequency }) => {
  const canvas = canvasRef.value
  if (!canvas) return

  const ctx = canvas.getContext('2d')
  if (!ctx) return

  const w = canvas.width
  const h = canvas.height
  const centerX = w / 2  // 中心线
  const barWidth = w / frequency.length / 2  // 每个半边的条宽度

  // 清空画布
  ctx.clearRect(0, 0, w, h)

  // 创建渐变（左右对称渐变）
  const gradientLeft = ctx.createLinearGradient(centerX, h, 0, h)
  gradientLeft.addColorStop(0, '#00bcd4')
  gradientLeft.addColorStop(1, '#ff4081')

  const gradientRight = ctx.createLinearGradient(centerX, h, w, h)
  gradientRight.addColorStop(0, '#00bcd4')
  gradientRight.addColorStop(1, '#ff4081')

  // 绘制频谱条（左右对称）
  for (let i = 0; i < frequency.length; i++) {
    const value = frequency[i]
    const barHeight = (value / 255) * h

    // 左侧频谱（镜像）
    ctx.fillStyle = gradientLeft
    const leftX = centerX - (i + 1) * barWidth
    ctx.fillRect(leftX, h - barHeight, barWidth - 1, barHeight)

    // 右侧频谱（正常）
    ctx.fillStyle = gradientRight
    const rightX = centerX + i * barWidth
    ctx.fillRect(rightX, h - barHeight, barWidth - 1, barHeight)
  }

  // 绘制中心线（可选）
  ctx.lineWidth = 1
  ctx.beginPath()
  ctx.moveTo(centerX, 0)
  ctx.lineTo(centerX, h)
  ctx.stroke()
})
</script>

<style scoped>
.player-test {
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

.controls button:hover {
  background: #5a5a8c;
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