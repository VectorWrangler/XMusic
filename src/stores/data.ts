import localforage from 'localforage'
import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'

const musicDB = localforage.createInstance({
  name: 'music-data',
  description: 'List data of the application',
  storeName: 'music',
})

// userDB
const userDB = localforage.createInstance({
  name: 'user-data',
  description: 'User data of the application',
  storeName: 'user',
})

// backgroundDB
const backgroundDB = localforage.createInstance({
  name: 'background-data',
  description: 'Background image data',
  storeName: 'background',
})

export const useDataStore = defineStore(SetupStoreId.Data, () => {
  const dailySongsData = ref({
    // 更新时间
    timestamp: null,
    // 歌曲数据
    list: [],
  })

  /**
   * 保存背景图
   * @param blob 图片 Blob 数据
   */
  async function saveBackgroundImage(blob: Blob): Promise<void> {
    try {
      await backgroundDB.setItem('image', blob)
    } catch (error) {
      console.error('Error saving background image:', error)
      throw error
    }
  }

  /** 清除背景图 */
  async function clearBackgroundImage(): Promise<void> {
    try {
      await backgroundDB.removeItem('image')
    } catch (error) {
      console.error('Error clearing background image:', error)
      throw error
    }
  }

  return {
    // state
    dailySongsData,
    // actions
    saveBackgroundImage,
    clearBackgroundImage,
  }
})
