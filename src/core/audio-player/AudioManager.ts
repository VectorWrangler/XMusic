// core/audio-player/AudioManager.ts
import { usePlayStore } from '@/stores/play'
import type { SongType } from '@/types/main'
import { AudioEngine } from './AudioEngine'
import { SpectrumManager } from './SpectrumManager'
import type { LoopMode, SpectrumData } from '@/types/player'

class AudioManager {
  private static instance: AudioManager | null = null
  private store: ReturnType<typeof usePlayStore> | null = null
  private engine: AudioEngine | null = null
  private spectrumManager: SpectrumManager | null = null
  private rafId: number | null = null
  private isRestoringPersisted: boolean = false
  private spectrumRefCount: number = 0
  private initialized: boolean = false

  private constructor() {}

  private init(): void {
    if (this.initialized) return

    this.store = usePlayStore()
    this.engine = new AudioEngine({
      volume: this.store.playVolume,
      playbackRate: this.store.playRate,
    })

    this.setupEngineCallbacks()
    this.setupPlayUrlGetter()
    this.startProgressLoop()
    this.setupStoreWatchers()
    this.handlePersistedState()

    this.initialized = true
  }

  ensureInitialized(): void {
    if (!this.initialized) {
      this.init()
    }
  }

  static getInstance(): AudioManager {
    if (!AudioManager.instance) {
      AudioManager.instance = new AudioManager()
    }
    return AudioManager.instance
  }

  private setupPlayUrlGetter(): void {
    this.engine!.setPlayUrlGetter(async (song: SongType) => {
      if (song.path) return song.path
      const response = await fetch(`/api/song/url?id=${song.id}`)
      const data = await response.json()
      return data.url
    })
  }

  private setupEngineCallbacks(): void {
    const engine = this.engine!
    const store = this.store!

    engine.onPlay = () => {
      store.playStatus = true
      store.playLoading = false
    }

    engine.onPause = () => {
      store.playStatus = false
    }

    engine.onStop = () => {
      store.playStatus = false
    }

    engine.onEnded = () => {
      this.handleSongEnded()
    }

    engine.onLoadStart = () => {
      store.playLoading = true
    }

    engine.onLoadEnd = () => {
      store.playLoading = false
    }

    engine.onError = () => {
      store.playLoading = false
      store.playStatus = false
    }
  }

  private startProgressLoop(): void {
    const loop = () => {
      const store = this.store!
      const engine = this.engine!

      if (store.playStatus) {
        const currentSec = engine.getCurrentTime()
        const durationSec = engine.getDuration()

        if (durationSec > 0 && currentSec >= 0) {
          store.currentTime = currentSec * 1000
          store.duration = durationSec * 1000
          store.progress = (currentSec / durationSec) * 100
        }
      }
      this.rafId = requestAnimationFrame(loop)
    }
    this.rafId = requestAnimationFrame(loop)
  }

  private setupStoreWatchers(): void {
    const store = this.store!
    const engine = this.engine!

    watch(
      () => store.playVolume,
      (newVolume) => engine.setVolume(newVolume),
    )

    watch(
      () => store.isMuted,
      (isMuted) => (isMuted ? engine.setMute(true) : engine.setMute(false)),
    )

    watch(
      () => store.playRate,
      (rate) => engine.setPlaybackRate(rate),
    )
  }

  private handlePersistedState(): void {
    const store = this.store!
    const engine = this.engine!

    if (store.playSong.id !== 0) {
      this.isRestoringPersisted = true

      const savedTime = store.currentTime
      const wasPlaying = store.playStatus

      store.playLoading = true

      const loop = store.loopMode === 'singleLoop'

      engine.playSong(store.playSong, loop).then(() => {
        if (savedTime > 0) {
          engine.seek(savedTime / 1000)
        }

        if (!wasPlaying) {
          engine.pause()
          store.playStatus = false
        } else {
          store.playStatus = true
        }

        store.playLoading = false
        this.isRestoringPersisted = false
      })
    }
  }

  private handleSongEnded(): void {
    const store = this.store!
    const { loopMode } = store

    console.log('🎬 歌曲播放结束，当前模式:', loopMode)

    switch (loopMode) {
      case 'singleLoop':
        console.log('🔄 单曲循环，重新播放')
        this.play(store.playSong)
        break

      case 'listLoop':
        console.log('⏭️ 列表循环，播放下一首')
        this.next()
        break

      case 'shuffle':
        console.log('🎲 随机播放，播放下一首')
        this.next()
        break
    }
  }

  enableSpectrum(): SpectrumManager {
    this.ensureInitialized()
    if (!this.spectrumManager) {
      this.spectrumManager = new SpectrumManager(this.engine!)
    }
    this.spectrumRefCount++
    return this.spectrumManager
  }

  disableSpectrum(): void {
    if (this.spectrumRefCount > 0) {
      this.spectrumRefCount--
    }
    if (this.spectrumRefCount === 0 && this.spectrumManager) {
      this.spectrumManager.destroy()
      this.spectrumManager = null
    }
  }

  getSpectrumManager(): SpectrumManager | null {
    return this.spectrumManager
  }

  async play(song: SongType, resetProgress: boolean = true): Promise<void> {
    const store = this.store!
    const engine = this.engine!

    const index = store.playList.findIndex((s) => s.id === song.id)
    if (index !== -1) {
      store.playIndex = index
    }
    store.setPlaySong(song, resetProgress)

    if (!this.isRestoringPersisted) {
      store.playStatus = true
    }

    const loop = store.loopMode === 'singleLoop'
    await engine.playSong(song)
  }

  togglePlay(): void {
    const store = this.store!
    store.playStatus ? this.pause() : this.resume()
  }

  pause(): void {
    this.store!.playStatus = false
    this.engine!.pause()
  }

  resume(): void {
    const store = this.store!
    const engine = this.engine!

    if (engine.canResume()) {
      store.playStatus = true
      engine.resume()
      return
    }

    if (store.playSong.id !== 0) {
      const savedTime = store.currentTime
      store.playStatus = true

      this.play(store.playSong, false).then(() => {
        if (savedTime > 0) {
          this.seek(savedTime)
        }
      })
      return
    }
  }

  stop(): void {
    const store = this.store!
    store.playStatus = false
    store.currentTime = 0
    store.progress = 0
    this.engine!.stop()
  }

  next(): void {
    const store = this.store!
    const { playList, loopMode, playSong } = store

    if (playList.length === 0) return

    let nextIndex: number
    const currentIndex = playList.findIndex((s) => s.id === playSong.id)

    if (loopMode === 'shuffle') {
      nextIndex = Math.floor(Math.random() * playList.length)
    } else {
      nextIndex = currentIndex === -1 ? 0 : (currentIndex + 1) % playList.length
    }

    store.playIndex = nextIndex
    this.play(playList[nextIndex], true)
  }

  prev(): void {
    const store = this.store!
    const { playList, playSong } = store

    if (playList.length === 0) return

    const currentIndex = playList.findIndex((s) => s.id === playSong.id)
    const prevIndex = currentIndex <= 0 ? playList.length - 1 : currentIndex - 1

    store.playIndex = prevIndex
    this.play(playList[prevIndex], true)
  }

  /**
   * 从播放列表中移除歌曲
   * @param index 要移除的歌曲索引
   * @returns 被移除的歌曲，如果索引无效则返回 null
   */
  removeFromPlaylist(index: number): SongType | null {
    this.ensureInitialized()
    const store = this.store!
    const { playList, playSong, playIndex } = store

    if (index < 0 || index >= playList.length) {
      console.warn('⚠️ 移除歌曲失败：索引无效', index)
      return null
    }

    const removedSong = playList[index]
    const newList = [...playList]
    newList.splice(index, 1)

    // 如果移除的是当前播放的歌曲
    if (removedSong.id === playSong.id) {
      // 如果列表为空，停止播放
      if (newList.length === 0) {
        this.stop()
        store.setPlayList([])
        store.playIndex = -1
      } else {
        // 否则播放下一首（自动处理索引）
        store.setPlayList(newList)
        this.next()
      }
    } else {
      // 更新播放列表
      store.setPlayList(newList)

      // 更新当前播放索引
      if (index < playIndex) {
        store.playIndex = playIndex - 1
      }
    }

    console.log('🗑️ 已从播放列表移除:', removedSong.name)
    return removedSong
  }

  /**
   * 清空播放列表
   */
  clearPlaylist(): void {
    this.ensureInitialized()
    const store = this.store!

    this.stop()
    store.setPlayList([])
    store.playIndex = -1
    store.originalPlayList = []

    console.log('🗑️ 播放列表已清空')
  }

  toggleMute(): boolean {
    const store = this.store!
    const engine = this.engine!

    const isMuted = engine.toggleMute()

    store.isMuted = isMuted
    if (isMuted) {
      store.playVolumeMute = store.playVolume
      store.playVolume = 0
    } else {
      store.playVolume = store.playVolumeMute
    }

    return isMuted
  }

  isMuted(): boolean {
    return this.engine!.getMuteState()
  }

  setLoopMode(mode: LoopMode): void {
    this.store!.setLoopMode(mode)
  }

  /**
   * 循环切换播放模式
   * 顺序：listLoop -> singleLoop -> shuffle -> listLoop
   * @returns 切换后的模式
   */
  changeLoopMode(): LoopMode {
    this.ensureInitialized()
    const store = this.store!
    const currentMode = store.loopMode

    const modeOrder: LoopMode[] = ['listLoop', 'singleLoop', 'shuffle']
    const currentIndex = modeOrder.indexOf(currentMode)
    const nextIndex = (currentIndex + 1) % modeOrder.length
    const nextMode = modeOrder[nextIndex]

    store.setLoopMode(nextMode)
    console.log('🔄 切换循环模式:', currentMode, '->', nextMode)

    return nextMode
  }

  setVolume(actions: number | 'up' | 'down' | WheelEvent): void {
    const store = this.store!

    const increment = 0.05
    let newVolume: number

    if (typeof actions === 'number') {
      newVolume = Math.max(0, Math.min(actions, 1))
    } else if (actions === 'up' || actions === 'down') {
      newVolume = Math.max(
        0,
        Math.min(store.playVolume + (actions === 'up' ? increment : -increment), 1),
      )
    } else {
      const deltaY = actions.deltaY
      const volumeChange = deltaY > 0 ? -increment : increment
      newVolume = Math.max(0, Math.min(store.playVolume + volumeChange, 1))
    }

    store.playVolume = newVolume
  }

  setPlaybackRate(rate: number): void {
    this.store!.playRate = rate
  }

  seek(time: number): void {
    this.engine!.seek(time / 1000)
  }

  destroy(): void {
    if (this.rafId) {
      cancelAnimationFrame(this.rafId)
      this.rafId = null
    }
    if (this.spectrumManager) {
      this.spectrumManager.destroy()
      this.spectrumManager = null
    }
    if (this.engine) {
      this.engine.destroy()
      this.engine = null
    }
    AudioManager.instance = null
    this.initialized = false
  }
}

const audioManagerInstance = AudioManager.getInstance()

export const audioManager = new Proxy({} as AudioManager, {
  get(_, prop) {
    audioManagerInstance.ensureInitialized()
    const value = audioManagerInstance[prop as keyof AudioManager]
    if (typeof value === 'function') {
      return value.bind(audioManagerInstance)
    }
    return value
  },
})

export function useAudioManager(options?: { enableSpectrum?: boolean }) {
  const spectrumData = ref<SpectrumData>({ frequency: new Uint8Array(0), average: 0 })
  let unsubscribe: (() => void) | null = null
  let isSpectrumActive = false

  const startSpectrum = () => {
    if (isSpectrumActive) return
    const manager = audioManager.enableSpectrum()
    spectrumData.value = manager.getData()
    unsubscribe = manager.onUpdate((data) => {
      spectrumData.value = data
    })
    isSpectrumActive = true
  }

  const stopSpectrum = () => {
    if (!isSpectrumActive) return
    unsubscribe?.()
    audioManager.disableSpectrum()
    unsubscribe = null
    isSpectrumActive = false
  }

  if (options?.enableSpectrum) {
    startSpectrum()
  }

  onDeactivated(() => stopSpectrum())
  onActivated(() => {
    if (options?.enableSpectrum) startSpectrum()
  })
  onUnmounted(() => stopSpectrum())

  return {
    play: (song: SongType) => audioManager.play(song),
    pause: () => audioManager.pause(),
    resume: () => audioManager.resume(),
    stop: () => audioManager.stop(),
    next: () => audioManager.next(),
    prev: () => audioManager.prev(),
    togglePlay: () => audioManager.togglePlay(),
    setVolume: (actions: number | 'up' | 'down' | WheelEvent) =>
      audioManager.setVolume(actions),
    setPlaybackRate: (r: number) => audioManager.setPlaybackRate(r),
    changeLoopMode: () => audioManager.changeLoopMode(),
    setLoopMode: (m: LoopMode) => audioManager.setLoopMode(m),
    seek: (t: number) => audioManager.seek(t),
    toggleMute: () => audioManager.toggleMute(),
    isMuted: () => audioManager.isMuted(),
    removeFromPlaylist: (index: number) => audioManager.removeFromPlaylist(index),
    clearPlaylist: () => audioManager.clearPlaylist(),
    spectrumData,
  }
}
