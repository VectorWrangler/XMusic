// stores/data.ts
import localforage from 'localforage'
import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import type { CoverType, SongType, UserLikeDataType } from '@/typings/main'
import { cloneDeep } from 'lodash-es'
import { useAuthStore } from '@/stores/auth'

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
  artists: [
    {
      id: -1,
      name: '未知歌手',
    },
  ],
  album: { id: -1, name: '未知专辑' },
  cover: '/images/song.jpg?asset',
  duration: 0,
  free: 0,
  mv: null,
}

export const useDataStore = defineStore(
  SetupStoreId.Data,
  () => {
    const authStore = useAuthStore()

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

    const userLikeData = ref<UserLikeDataType>({
      songs: [],
      playlists: [],
      artists: [],
      albums: [],
      mvs: [],
    })

    // 我喜欢的音乐
    const likeSongsList = ref<{ detail: CoverType; data: SongType[] }>({
      detail: {
        id: 0,
        name: '我喜欢的音乐',
        cover: '/img/album.jpg?asset',
      },
      data: [],
    })

    // getters
    const personalFMSong = computed(() => {
      return personalFM.value.list?.[personalFM.value.playIndex] || defaultMusicData
    })

    const isLikeSong = (id: number) => {
      return computed(() => userLikeData.value.songs.includes(id)).value
    }

    // actions
    async function saveBackgroundImage(blob: Blob): Promise<void> {
      try {
        await backgroundDB.setItem('image', blob)
      } catch (error) {
        console.error('Error saving background image:', error)
        throw error
      }
    }

    /**
     * 获取背景图
     * @returns Blob 数据
     */
    async function getBackgroundImage(): Promise<Blob | null> {
      try {
        const data = await backgroundDB.getItem<Blob>('image')
        return data || null
      } catch (error) {
        console.error('Error getting background image:', error)
        return null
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

    async function setLikeSongsList(detail: CoverType, data: SongType[]) {
      const listData = {
        detail: { ...detail },
        data: toRaw(data),
      }
      likeSongsList.value = { detail: detail, data: markRaw(data) }
      await musicDB.setItem('likeSongsList', cloneDeep(toRaw(listData)))
    }

    /**
     * 获取我喜欢的歌单数据
     * @returns 我喜欢的歌单数据
     */
    async function getUserLikePlaylist() {
      if (!authStore.isLogin) return
      const result = await musicDB.getItem('likeSongsList')
      return result as { detail: CoverType; data: SongType[] } | null
    }

    return {
      // state
      personalFM,
      dailySongsData,
      userLikeData,
      likeSongsList,
      // getters
      personalFMSong,
      isLikeSong,
      // actions
      saveBackgroundImage,
      getBackgroundImage,
      clearBackgroundImage,
      setLikeSongsList,
      getUserLikePlaylist,

      setPersonalFMList,
      setDailySongsList,
    }
  },
  {
    persist: {
      storage: localStorage,
      pick: ['userLikeData', 'likeSongsList'],
    },
  },
)
