import { ref, watch, onUnmounted, Ref } from 'vue'
import { useRafFn } from '@vueuse/core'
import { usePlayStore } from '@/stores/play'
import type { SongType } from '@/types/main'
import { AudioEngine } from '@/core/audio-player/AudioEngine'
import type { SpectrumData } from '@/core/audio-player/types'

// 定义返回值类型（解决 TS 循环推导错误）
interface UseAudioPlayerReturn {
  play: (song: SongType) => Promise<void>
  pause: () => void
  resume: () => void
  stop: () => void
  setVolume: (value: number) => void
  setPlaybackRate: (rate: number) => void
  seek: (time: number) => void
  spectrumData: Ref<SpectrumData>
}

// 全局单例缓存
let playerSingleton: UseAudioPlayerReturn | null = null
let isInitialized = false

export function useAudioPlayer(): UseAudioPlayerReturn {
  // 如果已有实例，直接返回
  if (playerSingleton) {
    return playerSingleton
  }

  const store = usePlayStore()

  const engine = AudioEngine.getInstance({
    volume: store.playVolume,
    playbackRate: store.playRate,
  })

  const spectrumData = ref<SpectrumData>({
    frequency: new Uint8Array(0),
    average: 0,
  }) as Ref<SpectrumData>

  // 全局只初始化一次
  if (!isInitialized) {
    isInitialized = true

    engine.setPlayUrlGetter(async (song: SongType) => {
      if (song.path) return song.path
      const response = await fetch(`/api/song/url?id=${song.id}`)
      const data = await response.json()
      return data.url
    })

    engine.onPlay = () => {
      store.playStatus = true
      store.playLoading = false
    }
    engine.onPause = () => (store.playStatus = false)
    engine.onStop = () => (store.playStatus = false)
    engine.onEnded = handleSongEnded
    engine.onLoadStart = () => (store.playLoading = true)
    engine.onLoadEnd = () => {}
    engine.onError = () => {
      store.playLoading = false
      store.playStatus = false
    }
  }

  async function play(song: SongType) {
    store.playSong = song
    const loop = store.loopMode === 'singleLoop'
    await engine.playSong(song, loop)
    store.duration = engine.getDuration() * 1000
  }

  function pause() {
    engine.pause()
  }

  function resume() {
    engine.resume()
  }

  function stop() {
    engine.stop()
    store.currentTime = 0
    store.progress = 0
  }

  function setVolume(value: number) {
    engine.setVolume(value)
    store.playVolume = value
  }

  function setPlaybackRate(rate: number) {
    engine.setPlaybackRate(rate)
    store.playRate = rate
  }

  function seek(time: number) {
    engine.seek(time / 1000)
  }

  function handleSongEnded() {
    if (store.loopMode === 'singleLoop' && store.playSong.id !== 0) {
      play(store.playSong)
    }
  }

  // RAF 全局唯一
  const { pause: pauseRaf, resume: resumeRaf } = useRafFn(
    () => {
      if (!store.playStatus) return
      const currentSec = engine.getCurrentTime()
      const durationSec = engine.getDuration()

      store.currentTime = currentSec * 1000
      store.duration = durationSec * 1000
      store.progress = durationSec > 0 ? (currentSec / durationSec) * 100 : 0

      const spec = engine.getSpectrumData()
      if (spec) spectrumData.value = spec
    },
    { immediate: false },
  )

  // 监听
  watch(
    () => store.playStatus,
    (val) => (val ? resumeRaf() : pauseRaf()),
  )
  watch(() => store.playVolume, setVolume)
  watch(() => store.playRate, setPlaybackRate)

  // 组件卸载不销毁单例
  onUnmounted(() => {
    pauseRaf()
  })

  // 赋值单例
  playerSingleton = {
    play,
    pause,
    resume,
    stop,
    setVolume,
    setPlaybackRate,
    seek,
    spectrumData,
  }

  return playerSingleton
}
