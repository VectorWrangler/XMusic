// core/audio-player/AudioEngine.ts

import { SpectrumAnalyzer } from '@/core/audio-player/SpectrumAnalyzer'
import { SongType } from '@/types/main'
import { AudioEngineOptions, PlayUrlGetter, SpectrumData } from '@/types/player'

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

  private currentSong: SongType | null = null
  private getPlayUrl: PlayUrlGetter | null = null
  private abortController: AbortController | null = null

  // 回调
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

  async playSong(song: SongType, loop: boolean = false): Promise<void> {
    if (!this.getPlayUrl) {
      throw new Error('PlayUrlGetter is not set')
    }

    // ✅ 取消之前的请求
    if (this.abortController) {
      this.abortController.abort()
    }

    // ✅ 创建新的 AbortController
    this.abortController = new AbortController()

    console.log('🛑 停止当前播放，准备播放:', song.name)

    this.reset()
    this.currentSong = song
    this.onLoadStart?.()

    try {
      if (this.context?.state === 'closed') {
        this.initContext()
      }

      const url = await this.getPlayUrl(song)
      console.log('📥 加载音频:', url)

      // ✅ 使用 AbortController 的 signal
      const response = await fetch(url, {
        signal: this.abortController.signal,
      })

      const arrayBuffer = await response.arrayBuffer()
      this.audioBuffer = await this.context!.decodeAudioData(arrayBuffer)

      this.onLoadEnd?.()
      this.startPlayback(loop)
    } catch (error) {
      // ✅ 如果是取消请求，不报错，也不触发 onError
      if (error instanceof Error && error.name === 'AbortError') {
        console.log('🛑 请求已取消')
        return
      }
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

    let isEnded = false
    this.sourceNode.onended = (event) => {
      if (isEnded) {
        console.warn('⚠️ onended 重复触发，已忽略')
        return
      }

      const currentTime = this.context?.currentTime || 0
      const expectedEndTime = this.startedAt + (this.audioBuffer?.duration || 0)

      if (currentTime < expectedEndTime - 0.5) {
        console.warn('⚠️ onended 提前触发，已忽略')
        return
      }

      isEnded = true
      console.log('⏹️ 播放正常结束')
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
    this.sourceNode.stop()
    this.sourceNode.disconnect()
    this.sourceNode = null

    if (this.analyzer) {
      this.analyzer.disconnect()
      this.analyzer = null
    }

    this.isPlaying = false
    this.isPaused = true
    this.onPause?.()
    console.log('⏸️ 播放暂停')
  }

  resume(): void {
    if (!this.isPaused || !this.audioBuffer) {
      console.warn('⚠️ resume 失败')
      return
    }
    console.log('▶️ 恢复播放')
    this.startPlayback(false)
  }

  stop(): void {
    if (this.sourceNode) {
      this.sourceNode.onended = null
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

    console.log('⏹️ 播放已停止')

    if (wasPlaying) {
      this.onStop?.()
    }
  }

  reset(): void {
    if (this.sourceNode) {
      this.sourceNode.onended = null
    }
    this.stop()
    this.audioBuffer = null
    this.currentSong = null
    this.pausedAt = 0
    console.log('🔄 引擎已完全重置')
  }

  seek(time: number): void {
    if (!this.audioBuffer) {
      console.warn('⚠️ seek 失败')
      return
    }

    const clampedTime = Math.max(0, Math.min(time, this.audioBuffer.duration))
    const wasPlaying = this.isPlaying

    console.log('⏩ 跳转到:', clampedTime.toFixed(2), '秒')

    this.stop()
    this.pausedAt = clampedTime

    if (wasPlaying) {
      this.startPlayback(false)
    }
  }

  /**
   * 设置音量
   */
  setVolume(value: number): void {
    this.volume = Math.max(0, Math.min(1, value))
    if (!this.isMuted && this.gainNode) {
      this.gainNode.gain.value = this.volume
    }
  }

  /**
   * 切换静音状态
   */
  toggleMute(): boolean {
    this.isMuted = !this.isMuted

    if (this.isMuted) {
      // 静音：记录当前音量，然后设为 0
      this.preMuteVolume = this.volume
      if (this.gainNode) {
        this.gainNode.gain.value = 0
      }
    } else {
      // 取消静音：恢复之前的音量
      if (this.gainNode) {
        this.gainNode.gain.value = this.preMuteVolume
      }
    }

    return this.isMuted
  }

  /**
   * 获取静音状态
   */
  getMuteState(): boolean {
    return this.isMuted
  }

  /**
   * 设置静音状态（不切换，直接设置）
   */
  setMute(muted: boolean): void {
    if (this.isMuted === muted) return
    this.toggleMute()
  }

  setPlaybackRate(rate: number): void {
    this.playbackRate = Math.max(0.5, Math.min(2, rate))
    if (this.sourceNode) {
      this.sourceNode.playbackRate.value = this.playbackRate
    }
  }

  getCurrentTime(): number {
    if (!this.isPlaying || !this.context || !this.sourceNode) {
      return this.pausedAt
    }
    const current = this.context.currentTime - this.startedAt
    return Math.max(0, Math.min(current, this.audioBuffer?.duration || 0))
  }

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
    console.log('💥 引擎已销毁')
  }
}
