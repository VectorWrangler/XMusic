import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import { SongType, SortField, SortOrder } from '@/types/main'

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

export const useStatusStore = defineStore(SetupStoreId.Status, () => {
  // state
  /** 列表排序字段 */
  const listSortField  = ref<SortField>('default')
  /** 列表排序方式 */
  const listSortOrder = ref<SortOrder>('default')

  // getters

  return {
    // state
    listSortField,
    listSortOrder
    // getters
  }
})
