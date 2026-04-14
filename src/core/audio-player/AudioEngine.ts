// audio-engine/AudioEngine.ts
import type { SongType } from '@/types/main'
import type { AudioEngineOptions, PlayUrlGetter, SpectrumData } from './types'
import { SpectrumAnalyzer } from './SpectrumAnalyzer'

export class AudioEngine {
  private static instance: AudioEngine | null = null

  private context: AudioContext | null = null
  private gainNode: GainNode | null = null
  private sourceNode: AudioBufferSourceNode | null = null
  private audioBuffer: AudioBuffer | null = null
  private analyzer: SpectrumAnalyzer | null = null

  private isPlaying: boolean = false
  private isPaused: boolean = false
  private pausedAt: number = 0
  private startedAt: number = 0
  private volume: number = 0.7
  private playbackRate: number = 1
  private fftSize: number = 256

  private currentSong: SongType | null = null
  private getPlayUrl: PlayUrlGetter | null = null

  // 回调函数
  public onPlay: (() => void) | null = null
  public onPause: (() => void) | null = null
  public onStop: (() => void) | null = null
  public onEnded: (() => void) | null = null
  public onError: ((error: Error) => void) | null = null
  public onLoadStart: (() => void) | null = null
  public onLoadEnd: (() => void) | null = null

  private constructor(options?: AudioEngineOptions) {
    this.volume = options?.volume ?? 0.7
    this.playbackRate = options?.playbackRate ?? 1
    this.fftSize = options?.fftSize ?? 256
    this.initContext()
  }

  public static getInstance(options?: AudioEngineOptions): AudioEngine {
    if (!AudioEngine.instance) {
      AudioEngine.instance = new AudioEngine(options)
    }
    return AudioEngine.instance
  }

  private initContext(): void {
    if (this.context) return
    this.context = new AudioContext()
    this.gainNode = this.context.createGain()
    this.gainNode.gain.value = this.volume
    this.gainNode.connect(this.context.destination)
  }

  setPlayUrlGetter(getter: PlayUrlGetter): void {
    this.getPlayUrl = getter
  }

  async playSong(song: SongType, loop: boolean = false): Promise<void> {
    if (!this.getPlayUrl) {
      throw new Error('PlayUrlGetter is not set')
    }

    console.log('🛑 停止当前播放，准备播放:', song.name)
    this.stop()

    this.currentSong = song
    this.onLoadStart?.()

    try {
      if (this.context?.state === 'closed') {
        this.initContext()
      }

      const url = await this.getPlayUrl(song)
      console.log('📥 加载音频:', url)

      const response = await fetch(url)
      const arrayBuffer = await response.arrayBuffer()
      this.audioBuffer = await this.context!.decodeAudioData(arrayBuffer)

      this.onLoadEnd?.()
      this.startPlayback(loop)
    } catch (error) {
      console.error('❌ 播放失败:', error)
      this.onError?.(error as Error)
    }
  }

  private startPlayback(loop: boolean): void {
    if (!this.context || !this.gainNode || !this.audioBuffer) return

    this.sourceNode = this.context.createBufferSource()
    this.sourceNode.buffer = this.audioBuffer
    this.sourceNode.loop = loop
    this.sourceNode.playbackRate.value = this.playbackRate

    this.analyzer = new SpectrumAnalyzer(this.context, this.sourceNode, this.fftSize)
    this.analyzer.connectDestination(this.gainNode)

    this.sourceNode.onended = () => {
      console.log('⏹️ 播放结束')
      this.isPlaying = false
      this.isPaused = false
      this.onEnded?.()
    }

    if (this.context.state === 'suspended') {
      this.context.resume()
    }

    this.sourceNode.start(0, this.pausedAt)
    this.startedAt = this.context.currentTime - this.pausedAt
    this.isPlaying = true
    this.isPaused = false

    console.log('▶️ 开始播放')
    this.onPlay?.()
  }

  pause(): void {
    if (!this.context || !this.sourceNode || !this.isPlaying) return

    this.pausedAt = this.context.currentTime - this.startedAt
    this.sourceNode.stop()
    this.sourceNode.disconnect()
    this.sourceNode = null
    this.isPlaying = false
    this.isPaused = true

    console.log('⏸️ 播放暂停')
    this.onPause?.()
  }

  resume(): void {
    if (!this.isPaused || !this.audioBuffer) return
    this.startPlayback(false)
    console.log('▶️ 恢复播放')
  }

  stop(): void {
    if (this.sourceNode) {
      try {
        this.sourceNode.stop()
      } catch (e) {}
      this.sourceNode.disconnect()
      this.sourceNode = null
    }

    if (this.analyzer) {
      this.analyzer.disconnect()
      this.analyzer = null
    }

    const wasPlaying = this.isPlaying

    this.isPlaying = false
    this.isPaused = false
    this.pausedAt = 0
    this.audioBuffer = null

    console.log('⏹️ 播放已停止')

    if (wasPlaying) {
      this.onStop?.()
    }
  }

  setVolume(value: number): void {
    this.volume = Math.max(0, Math.min(1, value))
    if (this.gainNode) {
      this.gainNode.gain.value = this.volume
    }
  }

  setPlaybackRate(rate: number): void {
    this.playbackRate = Math.max(0.5, Math.min(2, rate))
    if (this.sourceNode) {
      this.sourceNode.playbackRate.value = this.playbackRate
    }
  }

  getCurrentTime(): number {
    if (!this.context || !this.isPlaying) return this.pausedAt
    return this.context.currentTime - this.startedAt
  }

  getDuration(): number {
    return this.audioBuffer?.duration || 0
  }

  seek(time: number): void {
    if (!this.audioBuffer) return
    const clampedTime = Math.max(0, Math.min(time, this.audioBuffer.duration))

    const wasPlaying = this.isPlaying
    this.stop()
    this.pausedAt = clampedTime

    if (wasPlaying) {
      this.startPlayback(false)
    }

    console.log('⏩ 跳转到:', clampedTime.toFixed(2), '秒')
  }

  getSpectrumData(): SpectrumData | null {
    return this.analyzer?.getSpectrumData() || null
  }

  getCurrentSong(): SongType | null {
    return this.currentSong
  }

  destroy(): void {
    this.stop()
    if (this.context) {
      this.context.close()
      this.context = null
      this.gainNode = null
    }
    console.log('💥 引擎已销毁')
  }
}
