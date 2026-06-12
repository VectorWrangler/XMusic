import { useAudioManager } from '@/service/audio-player/AudioManager'
import { SongType } from '@/typings/main'
import { usePlayStore } from '@/stores'

/**
 * 歌单列表操作逻辑
 */
export const useListActions = () => {
  const playStore = usePlayStore()
  const { replacePlaylist, setLoopMode } = useAudioManager()

  /**
   * 播放全部歌曲
   */
  const playAllSongs = async (songs: SongType[]) => {
    if (!songs.length) return
    if (playStore.loopMode === 'singleLoop') {
      setLoopMode('listLoop')
    }

    replacePlaylist(songs, true)
  }

  return {
    playAllSongs,
  }
}
