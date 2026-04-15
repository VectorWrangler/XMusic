// stores/data.ts
import localforage from 'localforage'
import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import type { SongType } from '@/types/main'

const musicDB = localforage.createInstance({
  name: 'music-data',
  description: 'List data of the application',
  storeName: 'music',
})

const userDB = localforage.createInstance({
  name: 'user-data',
  description: 'User data of the application',
  storeName: 'user',
})

const backgroundDB = localforage.createInstance({
  name: 'background-data',
  description: 'Background image data',
  storeName: 'background',
})

const defaultMusicData: SongType = {
  id: 0,
  name: '未播放歌曲',
  artists: '未知歌手',
  album: '未知专辑',
  cover: '/images/song.jpg?asset',
  duration: 0,
  free: 0,
  mv: null,
}

export const useDataStore = defineStore(SetupStoreId.Data, () => {


  // 私人FM数据
  const personalFM = ref<{ playIndex: number; list: SongType[] }>({
    playIndex: 0,
    list: [],
  })

  // 每日推荐
  const dailySongsData = ref<{ timestamp: number | null; list: SongType[] }>({
    timestamp: null,
    list: [],
  })

  // getters
  const personalFMSong = computed(() => {
    return personalFM.value.list?.[personalFM.value.playIndex] || defaultMusicData
  })

  // actions
  async function saveBackgroundImage(blob: Blob): Promise<void> {
    try {
      await backgroundDB.setItem('image', blob)
    } catch (error) {
      console.error('Error saving background image:', error)
      throw error
    }
  }

  async function clearBackgroundImage(): Promise<void> {
    try {
      await backgroundDB.removeItem('image')
    } catch (error) {
      console.error('Error clearing background image:', error)
      throw error
    }
  }



  function setPersonalFMList(list: SongType[]) {
    personalFM.value.list = list
    personalFM.value.playIndex = 0
  }

  function setDailySongsList(list: SongType[], timestamp?: number) {
    dailySongsData.value.list = list
    dailySongsData.value.timestamp = timestamp ?? Date.now()
  }



  return {
    // state
    personalFM,
    dailySongsData,
    // getters
    personalFMSong,
    // actions
    saveBackgroundImage,
    clearBackgroundImage,

    setPersonalFMList,
    setDailySongsList,
  }
})
