import { defineStore } from 'pinia'
import type { SongType, UserDataType } from '@/types/main'
import { SetupStoreId } from '@/enum'

export const useUserStore = defineStore(SetupStoreId.User, () => {
  const likeSongList = ref<SongType[]>([])

  const isLikeSong = (id: number) => {
    return likeSongList.value.some((item) => item.id === id)
  }

  return {
    likeSongList,

    // getter
    isLikeSong,
  }
})
