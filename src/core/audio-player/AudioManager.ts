// core/audio-player/AudioManager.ts
import { usePlayStore } from '@/stores/play'
import type { SongType } from '@/types/main'
import type { LoopMode } from '@/stores/play'
import { AudioEngine } from './AudioEngine'
import { SpectrumData } from '@/types/player'

export class AudioManager {
  private static instance: AudioManager | null = null
  private store: ReturnType<typeof usePlayStore> | null = null
  private engine: AudioEngine | null = null
  private rafId: number | null = null
  private _spectrumData: SpectrumData = { frequency: new Uint8Array(0), average: 0 }
  private spectrumCallbacks: ((data: SpectrumData) => void)[] = []
  private initialized: boolean = false

  private constructor() {}

  private init(): void {
    if (this.initialized) return

    this.store = usePlayStore()
    this.engine = new AudioEngine({
      volume: this.store.playVolume,
      playbackRate: this.store.playRate,
    })

    this.initEngineCallbacks()
    this.initPlayUrlGetter()
    this.startRafLoop()

    this.initialized = true
    console.log('✅ AudioManager 初始化完成')
  }

  static getInstance(): AudioManager {
    if (!AudioManager.instance) {
      AudioManager.instance = new AudioManager()
    }
    if (!AudioManager.instance.initialized) {
      AudioManager.instance.init()
    }
    return AudioManager.instance
  }

  private getStore(): ReturnType<typeof usePlayStore> {
    if (!this.store) {
      this.init()
    }
    return this.store!
  }

  private getEngine(): AudioEngine {
    if (!this.engine) {
      this.init()
    }
    return this.engine!
  }

  private initPlayUrlGetter(): void {
    this.getEngine().setPlayUrlGetter(async (song: SongType) => {
      if (song.path) return song.path
      const response = await fetch(`/api/song/url?id=${song.id}`)
      const data = await response.json()
      return data.url
    })
  }

  private initEngineCallbacks(): void {
    const engine = this.getEngine()
    const store = this.getStore()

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

    engine.onError = (error) => {
      console.error('播放错误:', error)
      store.playLoading = false
      store.playStatus = false
    }
  }

  private startRafLoop(): void {
    const loop = () => {
      const store = this.getStore()
      const engine = this.getEngine()

      if (store.playStatus) {
        const currentSec = engine.getCurrentTime()
        const durationSec = engine.getDuration()

        if (durationSec > 0 && currentSec >= 0) {
          store.currentTime = currentSec * 1000
          store.duration = durationSec * 1000
          store.progress = (currentSec / durationSec) * 100
        }

        const spectrum = engine.getSpectrumData()
        if (spectrum) {
          this._spectrumData = spectrum
          this.spectrumCallbacks.forEach((cb) => cb(spectrum))
        }
      }
      this.rafId = requestAnimationFrame(loop)
    }
    this.rafId = requestAnimationFrame(loop)
  }

  private handleSongEnded(): void {
    const store = this.getStore()
    const { loopMode } = store

    console.log('🎬 歌曲播放结束，当前模式:', loopMode)

    switch (loopMode) {
      case 'singleLoop':
        console.log('🔄 单曲循环，自动重播')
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

  // ========== 公开方法 ==========

  async play(song: SongType): Promise<void> {
    const store = this.getStore()

    if (store.playSong.id === song.id && store.playStatus) {
      console.log('🔄 重新播放当前歌曲')
    }

    store.playSong = song

    const loop = store.loopMode === 'singleLoop'
    await this.getEngine().playSong(song, loop)
  }

  togglePlay(): void {
    const store = this.getStore()
    store.playStatus ? this.pause() : this.resume()
  }

  pause(): void {
    this.getEngine().pause()
  }

  resume(): void {
    this.getEngine().resume()
  }

  stop(): void {
    const store = this.getStore()
    this.getEngine().stop()
    store.currentTime = 0
    store.progress = 0
  }

  next(): void {
    const store = this.getStore()
    const { playList, loopMode, playSong } = store

    if (playList.length === 0) {
      console.warn('⚠️ 播放列表为空')
      return
    }

    let nextIndex: number
    const currentIndex = playList.findIndex((s) => s.id === playSong.id)

    if (loopMode === 'shuffle') {
      nextIndex = Math.floor(Math.random() * playList.length)
    } else {
      nextIndex = currentIndex === -1 ? 0 : (currentIndex + 1) % playList.length
    }

    store.playIndex = nextIndex
    this.play(playList[nextIndex])
  }

  prev(): void {
    const store = this.getStore()
    const { playList, playSong } = store

    if (playList.length === 0) {
      console.warn('⚠️ 播放列表为空')
      return
    }

    const currentIndex = playList.findIndex((s) => s.id === playSong.id)
    const prevIndex = currentIndex <= 0 ? playList.length - 1 : currentIndex - 1

    store.playIndex = prevIndex
    this.play(playList[prevIndex])
  }

  /**
   * 切换静音状态
   * @returns 当前的静音状态
   */
  toggleMute(): boolean {
    const isMuted = this.getEngine().toggleMute()
    const store = this.getStore()

    store.isMuted = isMuted
    if (isMuted) {
      store.playVolumeMute = store.playVolume
      store.playVolume = 0
    } else {
      store.playVolume = store.playVolumeMute
    }

    console.log('🔇 静音状态:', isMuted)
    return isMuted
  }

  /**
   * 获取静音状态
   */
  isMuted(): boolean {
    return this.getEngine().getMuteState()
  }

  setLoopMode(mode: LoopMode): void {
    this.getStore().setLoopMode(mode)
    console.log('🔄 切换循环模式:', mode)
  }

  setVolume(value: number): void {
    const store = this.getStore()
    const engine = this.getEngine()

    engine.setVolume(value)
    store.playVolume = value

    // 如果当前是静音状态，更新静音前的音量记录
    if (engine.getMuteState()) {
      store.playVolumeMute = value
    }
  }

  setPlaybackRate(rate: number): void {
    this.getEngine().setPlaybackRate(rate)
    this.getStore().playRate = rate
  }

  seek(time: number): void {
    this.getEngine().seek(time / 1000)
  }

  onSpectrumUpdate(callback: (data: SpectrumData) => void): () => void {
    this.spectrumCallbacks.push(callback)
    return () => {
      const idx = this.spectrumCallbacks.indexOf(callback)
      if (idx !== -1) this.spectrumCallbacks.splice(idx, 1)
    }
  }

  getSpectrumData(): SpectrumData {
    return this._spectrumData
  }

  destroy(): void {
    if (this.rafId) {
      cancelAnimationFrame(this.rafId)
      this.rafId = null
    }
    if (this.engine) {
      this.engine.destroy()
      this.engine = null
    }
    AudioManager.instance = null
    this.initialized = false
    console.log('💥 AudioManager 已销毁')
  }
}
