// audio-engine/types.ts
import type { SongType } from '@/types/main'

export interface AudioEngineOptions {
  /** 音量 0-1 */
  volume?: number
  /** 播放速率 0.5-2 */
  playbackRate?: number
  /** FFT 大小（频谱精度） */
  fftSize?: 32 | 64 | 128 | 256 | 512 | 1024 | 2048
}

export interface SpectrumData {
  /** 频域数据 (0-255) */
  frequency: Uint8Array<ArrayBufferLike>
  /** 平均能量 0-1 */
  average: number
}

export type PlayUrlGetter = (song: SongType) => Promise<string>
