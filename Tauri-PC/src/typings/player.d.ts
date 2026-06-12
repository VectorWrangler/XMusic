import type { SongType } from '@/typings/main'

export interface AudioEngineOptions {
  volume?: number
  playbackRate?: number
  fftSize?: 32 | 64 | 128 | 256 | 512 | 1024 | 2048
}

export interface SpectrumData {
  frequency: Uint8Array<ArrayBufferLike>
  average: number
}

export type PlayUrlGetter = (song: SongType) => Promise<string>

export type LoopMode = 'shuffle' | 'listLoop' | 'singleLoop'
