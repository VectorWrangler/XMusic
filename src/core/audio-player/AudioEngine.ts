// core/audio-player/AudioEngine.ts
import { SpectrumAnalyzer } from '@/core/audio-player/SpectrumAnalyzer'
import type { SongType } from '@/types/main'
import type { AudioEngineOptions, PlayUrlGetter, SpectrumData } from '@/types/player'

/**
 * 音频引擎
 * 封装 Web Audio API，提供音频加载、播放、暂停、进度控制等核心功能
 * 支持音量控制、静音、倍速播放、频谱分析
 */
export class AudioEngine {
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
  private isMuted: boolean = false
  private preMuteVolume: number = 0.7
  private playbackRate: number = 1
  private fftSize: number = 256

  private getPlayUrl: PlayUrlGetter | null = null
  private abortController: AbortController | null = null
  private loadId: number = 0

  public onPlay: (() => void) | null = null
  public onPause: (() => void) | null = null
  public onStop: (() => void) | null = null
  public onEnded: (() => void) | null = null
  public onError: ((error: Error) => void) | null = null
  public onLoadStart: (() => void) | null = null
  public onLoadEnd: (() => void) | null = null

  constructor(options?: AudioEngineOptions) {
    this.volume = options?.volume ?? 0.7
    this.playbackRate = options?.playbackRate ?? 1
    this.fftSize = options?.fftSize ?? 256
    this.initContext()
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

  private cleanupSourceNode(): void {
    if (this.sourceNode) {
      this.sourceNode.onended = null
      try {
        this.sourceNode.stop()
      } catch (e) {}
      this.sourceNode.disconnect()
      this.sourceNode = null
    }
  }

  private cleanupAnalyzer(): void {
    if (this.analyzer) {
      this.analyzer.disconnect()
      this.analyzer = null
    }
  }

  /**
   * 加载并播放歌曲
   * @param song 歌曲信息
   * @param loop 是否循环播放
   */
  async playSong(song: SongType, loop: boolean = false): Promise<void> {
    if (!this.getPlayUrl) {
      throw new Error('PlayUrlGetter is not set')
    }

    if (this.abortController) {
      this.abortController.abort()
      this.abortController = null
    }

    const currentLoadId = ++this.loadId
    this.abortController = new AbortController()

    this.cleanupSourceNode()
    this.cleanupAnalyzer()
    this.audioBuffer = null
    this.isPlaying = false
    this.isPaused = false
    this.pausedAt = 0

    this.onLoadStart?.()

    try {
      if (this.context?.state === 'closed') {
        this.initContext()
      }

      const url = await this.getPlayUrl(song)

      const response = await fetch(url, {
        signal: this.abortController.signal,
      })

      if (currentLoadId !== this.loadId) {
        return
      }

      const arrayBuffer = await response.arrayBuffer()

      if (currentLoadId !== this.loadId) {
        return
      }

      this.audioBuffer = await this.context!.decodeAudioData(arrayBuffer)

      if (currentLoadId !== this.loadId) {
        this.audioBuffer = null
        return
      }

      this.onLoadEnd?.()
      this.startPlayback(loop)
    } catch (error) {
      if (error instanceof Error && error.name === 'AbortError') {
        return
      }
      this.onError?.(error as Error)
    }
  }

  private startPlayback(loop: boolean): void {
    if (!this.context || !this.gainNode || !this.audioBuffer) return

    this.cleanupSourceNode()
    this.cleanupAnalyzer()

    this.sourceNode = this.context.createBufferSource()
    this.sourceNode.buffer = this.audioBuffer
    this.sourceNode.loop = loop
    this.sourceNode.playbackRate.value = this.playbackRate

    this.analyzer = new SpectrumAnalyzer(this.context, this.sourceNode, this.fftSize)
    this.analyzer.connectDestination(this.gainNode)

    let isEnded = false
    this.sourceNode.onended = () => {
      if (isEnded) return

      const currentTime = this.context?.currentTime || 0
      const expectedEndTime = this.startedAt + (this.audioBuffer?.duration || 0)

      if (currentTime < expectedEndTime - 0.5) {
        return
      }

      isEnded = true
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
    this.onPlay?.()
  }

  pause(): void {
    if (!this.context || !this.sourceNode || !this.isPlaying) return

    this.pausedAt = this.context.currentTime - this.startedAt

    this.cleanupSourceNode()
    this.cleanupAnalyzer()

    this.isPlaying = false
    this.isPaused = true
    this.onPause?.()
  }

  resume(): void {
    if (!this.isPaused || !this.audioBuffer) return
    this.startPlayback(false)
  }

  canResume(): boolean {
    return this.isPaused && !!this.audioBuffer
  }

  stop(): void {
    this.cleanupSourceNode()
    this.cleanupAnalyzer()

    const wasPlaying = this.isPlaying
    this.isPlaying = false
    this.isPaused = false

    if (wasPlaying) {
      this.onStop?.()
    }
  }

  reset(): void {
    this.cleanupSourceNode()
    this.cleanupAnalyzer()
    this.audioBuffer = null
    this.pausedAt = 0
    this.isPlaying = false
    this.isPaused = false
  }

  /**
   * 跳转到指定位置
   * @param time 目标时间（秒）
   */
  seek(time: number): void {
    if (!this.audioBuffer) return

    const clampedTime = Math.max(0, Math.min(time, this.audioBuffer.duration))
    const wasPlaying = this.isPlaying

    this.cleanupSourceNode()
    this.cleanupAnalyzer()

    this.isPlaying = false
    this.isPaused = false
    this.pausedAt = clampedTime

    if (wasPlaying) {
      this.startPlayback(false)
    }
  }

  /**
   * 设置音量
   * @param value 音量值 0-1
   */
  setVolume(value: number): void {
    this.volume = Math.max(0, Math.min(1, value))
    if (!this.isMuted && this.gainNode) {
      this.gainNode.gain.value = this.volume
    }
  }

  /**
   * 切换静音状态
   * @returns 当前静音状态
   */
  toggleMute(): boolean {
    this.isMuted = !this.isMuted

    if (this.isMuted) {
      this.preMuteVolume = this.volume
      if (this.gainNode) {
        this.gainNode.gain.value = 0
      }
    } else {
      if (this.gainNode) {
        this.gainNode.gain.value = this.preMuteVolume
      }
    }

    return this.isMuted
  }

  getMuteState(): boolean {
    return this.isMuted
  }

  setMute(muted: boolean): void {
    if (this.isMuted === muted) return
    this.toggleMute()
  }

  /**
   * 设置播放速率
   * @param rate 播放速率 0.5-2
   */
  setPlaybackRate(rate: number): void {
    this.playbackRate = Math.max(0.5, Math.min(2, rate))
    if (this.sourceNode) {
      this.sourceNode.playbackRate.value = this.playbackRate
    }
  }

  /**
   * 获取当前播放时间（秒）
   */
  getCurrentTime(): number {
    if (!this.isPlaying || !this.context || !this.sourceNode) {
      return this.pausedAt
    }
    const current = this.context.currentTime - this.startedAt
    return Math.max(0, Math.min(current, this.audioBuffer?.duration || 0))
  }

  /**
   * 获取总时长（秒）
   */
  getDuration(): number {
    return this.audioBuffer?.duration || 0
  }

  getSpectrumData(): SpectrumData | null {
    return this.analyzer?.getSpectrumData() || null
  }

  destroy(): void {
    if (this.abortController) {
      this.abortController.abort()
      this.abortController = null
    }
    this.reset()
    if (this.context) {
      this.context.close()
      this.context = null
      this.gainNode = null
    }
  }
}
