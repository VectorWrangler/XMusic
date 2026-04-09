import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import { SongLyric, SongType } from '@/types/main'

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
  // state
  /** 播放状态 */
  const playStatus = ref<boolean>(false)
  /** 播放加载状态 */
  const playLoading = ref<boolean>(true)
  /** 播放速度 */
  const playRate = ref<number>(1)
  /** 播放音量 */
  const playVolume = ref<number>(0.7)
  /** 静音前音量 */
  const playVolumeMute = ref<number>(0)
  /** 当前播放歌曲 */
  const playSong = ref<SongType>({ ...defaultSongData })
  /**  当前播放歌单*/
  const playlistId = ref<number>(0)
  /** 当前歌曲歌词 */
  const songLyric = ref<SongLyric>({ lrcData: [], yrcData: [] })

  // getters
  const isHasLrc = computed((): boolean => {
    return songLyric.value.lrcData.length > 0
  })
  const isHasYrc = computed((): boolean => {
    return songLyric.value.yrcData.length > 0
  })
  const songCover = computed(() => {
    return playSong.value.path
      ? playSong.value.cover
      : playSong.value.coverSize?.s || playSong.value.cover
  })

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

    // getters
    isHasLrc,
    isHasYrc,
    songCover,
  }
})
