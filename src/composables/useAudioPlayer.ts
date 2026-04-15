// composables/useAudioPlayer.ts
import { ref, onUnmounted } from 'vue'
import { AudioManager } from '@/core/audio-player/AudioManager'
import type { SongType } from '@/types/main'
import type { LoopMode } from '@/stores/play'

export function useAudioPlayer() {
  const manager = AudioManager.getInstance()
  const spectrumData = ref(manager.getSpectrumData())

  let unsubscribe: (() => void) | null = null

  unsubscribe = manager.onSpectrumUpdate((data) => {
    spectrumData.value = data
  })

  onUnmounted(() => {
    unsubscribe?.()
    manager.destroy()
  })

  return {
    // 播放控制
    play: (song: SongType) => manager.play(song),
    pause: () => manager.pause(),
    resume: () => manager.resume(),
    stop: () => manager.stop(),
    next: () => manager.next(),
    prev: () => manager.prev(),
    togglePlay: () => manager.togglePlay(),
    toggleMute: () => manager.toggleMute(),
    isMuted: () => manager.isMuted(),

    // 设置
    setVolume: (v: number) => manager.setVolume(v),
    setPlaybackRate: (r: number) => manager.setPlaybackRate(r),
    setLoopMode: (m: LoopMode) => manager.setLoopMode(m),
    seek: (t: number) => manager.seek(t),

    // 状态
    spectrumData,
  }
}
