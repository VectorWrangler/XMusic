// core/audio-player/SpectrumAnalyzer.ts
import type { SpectrumData } from '@/typings/player'

/**
 * 频谱分析器
 * 封装 Web Audio API 的 AnalyserNode，提供频域数据提取
 */
export class SpectrumAnalyzer {
  private analyser: AnalyserNode
  private dataArray: Uint8Array<ArrayBuffer>

  /**
   * @param context AudioContext 实例
   * @param sourceNode 音频源节点
   * @param fftSize FFT 窗口大小，决定频率分辨率，必须为 2 的幂
   */
  constructor(context: AudioContext, sourceNode: AudioNode, fftSize: number = 256) {
    this.analyser = context.createAnalyser()
    this.analyser.fftSize = fftSize
    this.analyser.smoothingTimeConstant = 0.8
    sourceNode.connect(this.analyser)

    const bufferLength = this.analyser.frequencyBinCount
    this.dataArray = new Uint8Array(bufferLength)
  }

  /**
   * 获取当前频谱数据
   * @returns 包含频域数组和平均音量的对象
   */
  getSpectrumData(): SpectrumData {
    this.analyser.getByteFrequencyData(this.dataArray)
    const frequency = new Uint8Array(this.dataArray)

    let sum = 0
    for (let i = 0; i < this.dataArray.length; i++) {
      sum += this.dataArray[i]
    }
    const average = sum / this.dataArray.length / 255

    return { frequency, average }
  }

  /**
   * 连接到目标节点
   */
  connectDestination(destination: AudioNode): void {
    this.analyser.connect(destination)
  }

  /**
   * 断开连接
   */
  disconnect(): void {
    this.analyser.disconnect()
  }
}
