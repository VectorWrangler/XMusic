// core/audio-player/SpectrumManager.ts
import type { AudioEngine } from './AudioEngine'
import type { SpectrumData } from '@/typings/player'

export class SpectrumManager {
  private engine: AudioEngine
  private rafId: number | null = null
  private _spectrumData: SpectrumData = { frequency: new Uint8Array(0), average: 0 }
  private callbacks: ((data: SpectrumData) => void)[] = []
  private isActive: boolean = false

  constructor(engine: AudioEngine) {
    this.engine = engine
  }

  private startIfNeeded(): void {
    if (this.isActive) return
    if (this.callbacks.length === 0) return

    this.isActive = true
    console.log('🎵 频谱计算已启动')

    const loop = () => {
      const spectrum = this.engine.getSpectrumData()
      if (spectrum) {
        this._spectrumData = spectrum
        this.callbacks.forEach((cb) => cb(spectrum))
      }
      this.rafId = requestAnimationFrame(loop)
    }
    this.rafId = requestAnimationFrame(loop)
  }

  private stopIfNeeded(): void {
    if (this.callbacks.length > 0) return
    if (!this.isActive) return

    this.isActive = false
    if (this.rafId) {
      cancelAnimationFrame(this.rafId)
      this.rafId = null
    }
    console.log('🎵 频谱计算已停止')
  }

  onUpdate(callback: (data: SpectrumData) => void): () => void {
    console.log(`📊 频谱订阅者增加，当前订阅数: ${this.callbacks.length + 1}`)
    this.callbacks.push(callback)
    this.startIfNeeded()

    return () => {
      const idx = this.callbacks.indexOf(callback)
      if (idx !== -1) this.callbacks.splice(idx, 1)
      console.log(`📊 频谱订阅者减少，当前订阅数: ${this.callbacks.length}`)
      this.stopIfNeeded()
    }
  }

  getData(): SpectrumData {
    return this._spectrumData
  }

  destroy(): void {
    console.log('💥 SpectrumManager 已销毁')
    this.callbacks = []
    this.stopIfNeeded()
  }
}
