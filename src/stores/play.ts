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
  const isMuted = ref<boolean>(false)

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
  // 播放列表
  const playList = ref<SongType[]>([])
  // 原始播放列表（用于随机播放时还原顺序）
  const originalPlayList = ref<SongType[]>([])
  // 循环模式（随机播放、列表循环、单曲循环）
  const loopMode = ref<LoopMode>('listLoop')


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

  function setPlayList(list: SongType[]) {
    playList.value = list
  }

  function setOriginalPlayList(list: SongType[]) {
    originalPlayList.value = list
  }

  function clearOriginalPlayList() {
    originalPlayList.value = []
  }

  async function setNextPlaySong(song: SongType, currentIndex: number): Promise<number> {
    // 在播放列表的当前播放歌曲之后插入歌曲
    const newList = [...playList.value]
    const insertIndex = currentIndex + 1
    newList.splice(insertIndex, 0, song)
    setPlayList(newList)
    return insertIndex
  }



  return {
    // state
    playStatus,
    playLoading,
    playRate,
    playVolume,
    playVolumeMute,
    isMuted,
    playSong,
    playlistId,
    songLyric,
    playIndex,
    lyricIndex,
    lyricLoading,
    currentTime,
    duration,
    progress,
    playList,
    originalPlayList,
    loopMode,

    // getters
    isHasLrc,
    isHasYrc,
    isHasPlayer,
    songCover,
    // actions
    resetPlayState,
    setLoopMode,
    setPlayList,
    setOriginalPlayList,
    clearOriginalPlayList,
    setNextPlaySong,
  }
})
