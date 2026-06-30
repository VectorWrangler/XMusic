import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import type { SongType } from '@/typings/main'
import { cloneDeep } from 'lodash-es'

export const useLocalStore = defineStore(SetupStoreId.Local, () => {
  const localSongs = ref<SongType[]>([])

  function updateLocalSong(songs: SongType[]) {
    localSongs.value = cloneDeep(songs)
  }

  /** 检查给定 ID 是否为本地歌单（暂未实现本地歌单功能，始终返回 false） */
  function isLocalPlaylist(_id: number): boolean {
    return false
  }

  return { localSongs, updateLocalSong, isLocalPlaylist }
})
