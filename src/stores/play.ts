import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import type { SongLyric, SongType } from '@/typings/main'
import { LoopMode } from '@/typings/player'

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

export const usePlayStore = defineStore(
  SetupStoreId.Play,
  () => {
    // status
    const playStatus = ref<boolean>(false)
    const playLoading = ref<boolean>(false)
    const playRate = ref<number>(1)
    const playVolume = ref<number>(0.7)
    const playVolumeMute = ref<number>(0.7)
    const isMuted = ref<boolean>(false)

    const playSong = ref<SongType>({ ...defaultSongData })
    const playlistId = ref<number>(0)

    const songLyric = ref<SongLyric>({ lrcData: [], yrcData: [] })
    const lyricIndex = ref<number>(-1)
    const lyricLoading = ref<boolean>(false)

    const currentTime = ref<number>(0)
    const duration = ref<number>(0)
    const progress = ref<number>(0)

    const playIndex = ref<number>(-1)
    const playList = ref<SongType[]>([])
    const originalPlayList = ref<SongType[]>([])
    const loopMode = ref<LoopMode>('listLoop')

    const isHasLrc = computed(() => songLyric.value.lrcData.length > 0)
    const isHasYrc = computed(() => songLyric.value.yrcData.length > 0)
    const isHasPlayer = computed(() => playSong.value.id !== 0)
    const songCover = computed(() => {
      return playSong.value.path
        ? playSong.value.cover
        : playSong.value.coverSize?.s || playSong.value.cover
    })
    // getters
    const playVolumeIcon = computed(() => {
      const volume = playVolume.value
      return volume === 0
        ? 'VolumeOff'
        : volume < 0.4
          ? 'VolumeMute'
          : volume < 0.7
            ? 'VolumeDown'
            : 'VolumeUp'
    })

    const playVolumePercent = computed(() => {
      return Math.round(playVolume.value * 100)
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

    function setPlaySong(song: SongType, resetProgress: boolean = true) {
      playSong.value = song
      duration.value = song.duration || 0
      playLoading.value = true
      lyricIndex.value = -1

      if (resetProgress) {
        currentTime.value = 0
        progress.value = 0
      }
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

    async function setNextPlaySong(
      song: SongType,
      currentIndex: number,
    ): Promise<number> {
      const newList = [...playList.value]
      const insertIndex = currentIndex + 1
      newList.splice(insertIndex, 0, song)
      setPlayList(newList)
      return insertIndex
    }

    return {
      // status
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
      isHasLrc,
      isHasYrc,
      isHasPlayer,
      songCover,

      //getters
      playVolumeIcon,
      playVolumePercent,

      // actions
      resetPlayState,
      setPlaySong,
      setLoopMode,
      setPlayList,
      setOriginalPlayList,
      clearOriginalPlayList,
      setNextPlaySong,
    }
  },
  {
    persist: {
      key: SetupStoreId.Play,
      storage: localStorage,
      pick: [
        'playRate',
        'playVolume',
        'playVolumeMute',
        'isMuted',
        'playSong',
        'playlistId',
        'playIndex',
        'currentTime',
        'duration',
        'progress',
        'playList',
        'originalPlayList',
        'loopMode',
      ],
    },
  },
)
