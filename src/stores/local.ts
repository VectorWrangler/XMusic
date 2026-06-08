import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import type { SongType } from '@/typings/main'
import { cloneDeep } from 'lodash-es'

export const useLocalStore = defineStore(SetupStoreId.Local, () => {
  const localSongs = ref<SongType[]>([])

  function updateLocalSong(songs: SongType[]) {
    localSongs.value = cloneDeep(songs)
  }

  return { localSongs, updateLocalSong }
})
