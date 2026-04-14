// stores/play.ts
import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import type { SongLyric, SongType } from '@/types/main'

export type LoopMode = 'shuffle' | 'listLoop' | 'singleLoop'

const defaultSongData: SongType = {
  id: 0,
  name: '未播放歌曲',
  artists: '未知艺人',
  album: '未知专辑',
  cover: '/img/song.jpg?asset',
  duration: 0,
  free: 0,
  mv: null,
}

export const usePlayStore = defineStore(SetupStoreId.Play, () => {
  // 播放状态
  const playStatus = ref<boolean>(false)
  const playLoading = ref<boolean>(true)

  // 播放速度
  const playRate = ref<number>(1)

  // 音量
  const playVolume = ref<number>(0.7)
  const playVolumeMute = ref<number>(0)

  // 当前播放歌曲
  const playSong = ref<SongType>({ ...defaultSongData })
  const playlistId = ref<number>(0)

  // 歌词
  const songLyric = ref<SongLyric>({ lrcData: [], yrcData: [] })
  const lyricIndex = ref<number>(-1)
  const lyricLoading = ref<boolean>(false)

  // 播放进度
  const currentTime = ref<number>(0) // 毫秒
  const duration = ref<number>(0) // 毫秒
  const progress = ref<number>(0) // 0-100

  // 播放列表索引
  const playIndex = ref<number>(-1)

  // 循环模式（随机播放、列表循环、单曲循环）
  const loopMode = ref<LoopMode>('listLoop')

  // 均衡器（可选，兼容旧逻辑）
  const eqBands = ref<number[]>([0, 0, 0, 0, 0, 0, 0, 0, 0, 0])
  const eqEnabled = ref<boolean>(false)

  // getters
  const isHasLrc = computed(() => songLyric.value.lrcData.length > 0)
  const isHasYrc = computed(() => songLyric.value.yrcData.length > 0)
  const isHasPlayer = computed(() => playSong.value.id !== 0)
  const songCover = computed(() => {
    return playSong.value.path
      ? playSong.value.cover
      : playSong.value.coverSize?.s || playSong.value.cover
  })

  // actions
  function resetPlayState() {
    playStatus.value = false
    playLoading.value = false
    playIndex.value = -1
    currentTime.value = 0
    duration.value = 0
    progress.value = 0
    lyricIndex.value = -1
    lyricLoading.value = false
    playSong.value = { ...defaultSongData }
  }

  function setLoopMode(mode: LoopMode) {
    loopMode.value = mode
  }

  function toggleLoopMode() {
    if (loopMode.value === 'listLoop') loopMode.value = 'singleLoop'
    else if (loopMode.value === 'singleLoop') loopMode.value = 'shuffle'
    else loopMode.value = 'listLoop'
  }

  // 获取歌词偏移量（默认0，可扩展）
  function getSongOffset(songId: number): number {
    return 0
  }

  return {
    // state
    playStatus,
    playLoading,
    playRate,
    playVolume,
    playVolumeMute,
    playSong,
    playlistId,
    songLyric,
    playIndex,
    lyricIndex,
    lyricLoading,
    currentTime,
    duration,
    progress,
    loopMode,
    // getters
    isHasLrc,
    isHasYrc,
    isHasPlayer,
    songCover,
    // actions
    resetPlayState,
    setLoopMode,
    toggleLoopMode,
    getSongOffset,
  }
})
