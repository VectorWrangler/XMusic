// core/audio-player/SpectrumAnalyzer.ts


import { SpectrumData } from '@/types/player'

export class SpectrumAnalyzer {
  private analyser: AnalyserNode
  private dataArray: Uint8Array<ArrayBuffer>

  constructor(context: AudioContext, sourceNode: AudioNode, fftSize: number = 256) {
    this.analyser = context.createAnalyser()
    this.analyser.fftSize = fftSize
    this.analyser.smoothingTimeConstant = 0.8
    sourceNode.connect(this.analyser)

    const bufferLength = this.analyser.frequencyBinCount
    this.dataArray = new Uint8Array(bufferLength)
  }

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

  connectDestination(destination: AudioNode): void {
    this.analyser.connect(destination)
  }

  disconnect(): void {
    this.analyser.disconnect()
  }
}
