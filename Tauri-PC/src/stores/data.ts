// stores/data.ts
import localforage from 'localforage'
import { defineStore } from 'pinia'
import { SetupStoreId } from '@/enum'
import type { CoverType, SongType, UserLikeDataType } from '@/typings/main'
import { cloneDeep } from 'lodash-es'
import { useAuthStore } from '@/stores/auth'
import {
  fetchUserLikeDetail,
  fetchUserLikeSongIds,
  fetchUserLikeSongs,
} from '@/service/api/like'
import { fetchUserPlaylists } from '@/service/api/playlist'
import { fetchDailySongs } from '@/service/api/home'
import { fetchRecentList, clearRecentHistory } from '@/service/api/recent'
import { formatSongsList } from '@/utils/format'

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

    // 搜索历史
    const searchHistory = ref<string[]>([])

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

    // 最近播放
    const historyList = ref<SongType[]>([])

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

    // 用户创建的歌单（菜单用）
    const userCreatedPlaylists = ref<CoverType[]>([])

    // 上一次登录的用户名
    const lastUsername = ref('')

    // 歌单封面版本号（递增以强制刷新浏览器缓存）
    const coverVersion = ref(0)
    function bumpCoverVersion() {
      coverVersion.value++
    }
    function getCoverUrl(url?: string) {
      if (!url) return url
      const sep = url.includes('?') ? '&' : '?'
      return `${url}${sep}v=${coverVersion.value}`
    }

    // getters
    const personalFMSong = computed(() => {
      return personalFM.value.list?.[personalFM.value.playIndex] || defaultMusicData
    })

    // 喜欢数据加载状态（防止 liked 页面在加载中时重复请求）
    const likeDataLoading = ref(false)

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

    /** 检查每日推荐是否需要刷新（无缓存或跨天） */
    function isDailyStale(): boolean {
      if (!dailySongsData.value.timestamp || dailySongsData.value.list.length === 0) return true
      const cached = new Date(dailySongsData.value.timestamp)
      const now = new Date()
      return cached.getFullYear() !== now.getFullYear()
        || cached.getMonth() !== now.getMonth()
        || cached.getDate() !== now.getDate()
    }

    /**
     * 加载每日歌曲推荐到 store（跨天自动刷新）
     */
    async function loadDailySongsData() {
      if (!isDailyStale()) return

      try {
        const { data, error } = await fetchDailySongs()
        if (error || !data) {
          console.warn('加载每日推荐失败:', error)
          return
        }
        const list = formatSongsList(data as any[])
        setDailySongsList(list)
        console.log(`✅ 已加载每日推荐: ${list.length} 首歌曲`)
      } catch (err) {
        console.error('loadDailySongsData 失败:', err)
      }
    }

    /**
     * 登录后加载"我喜欢的音乐"数据到 store
     * 拉取 detail + song IDs + 第一页歌曲
     */
    async function loadLikeSongsData() {
      if (!authStore.isLogin || likeDataLoading.value) return
      likeDataLoading.value = true

      try {
        const [detailRes, idsRes] = await Promise.all([
          fetchUserLikeDetail(),
          fetchUserLikeSongIds(),
        ])

        if (detailRes.error || idsRes.error) {
          console.warn('加载喜欢数据失败:', detailRes.error || idsRes.error)
          return
        }

        const detail = detailRes.data!
        const serverIds: number[] = idsRes.data || []

        // 更新 userLikeData.songs 为服务器 ID 列表
        userLikeData.value.songs = serverIds

        // 加载第一页歌曲数据
        const songsRes = await fetchUserLikeSongs({ current: 1, size: 50 })
        if (!songsRes.error && songsRes.data?.records) {
          setLikeSongsList(detail, songsRes.data.records)
        } else {
          // 至少更新 detail
          likeSongsList.value.detail = { ...detail }
          await musicDB.setItem('likeSongsList', cloneDeep(toRaw(likeSongsList.value)))
        }

        console.log(`✅ 已加载喜欢数据: ${serverIds.length} 首歌曲`)
      } catch (error) {
        console.error('loadLikeSongsData 失败:', error)
      } finally {
        likeDataLoading.value = false
      }
    }

    /**
     * 差异同步喜欢歌曲：比较本地 vs 服务器 ID，增量增删
     * 用于 liked 页面打开时快速同步
     */
    async function syncLikeSongs(): Promise<{ added: number; removed: number }> {
      if (!authStore.isLogin) return { added: 0, removed: 0 }

      const localIds = new Set(likeSongsList.value.data.map((s) => s.id))

      try {
        const idsRes = await fetchUserLikeSongIds()
        if (idsRes.error) throw idsRes.error

        const serverIds: number[] = idsRes.data || []
        const serverIdSet = new Set(serverIds)

        // 更新 userLikeData.songs
        userLikeData.value.songs = serverIds

        // 找出新增的 ID（服务器有、本地没有）
        const addedIds = serverIds.filter((id) => !localIds.has(id))
        // 找出移除的 ID（本地有、服务器没有）
        const removedIds = [...localIds].filter((id) => !serverIdSet.has(id))

        // 移除已取消喜欢的歌曲
        if (removedIds.length > 0) {
          const removedSet = new Set(removedIds)
          likeSongsList.value.data = likeSongsList.value.data.filter(
            (s) => !removedSet.has(s.id),
          )
        }

        // 分页遍历拉取新增歌曲（一次遍历所有页，筛选出 addedIds 中的）
        if (addedIds.length > 0) {
          const addedIdSet = new Set(addedIds)
          const fetchedSongs: SongType[] = []
          const pageSize = 100
          let current = 1

          while (current <= 50) {
            const res = await fetchUserLikeSongs({ current, size: pageSize })
            if (res.error || !res.data?.records) break

            for (const song of res.data.records) {
              if (addedIdSet.has(song.id)) {
                fetchedSongs.push(song)
              }
            }

            if (current >= res.data.pages) break
            current++
          }

          if (fetchedSongs.length > 0) {
            likeSongsList.value.data = [...fetchedSongs, ...likeSongsList.value.data]
          }
        }

        // 更新 detail 中的 count
        if (likeSongsList.value.detail.count !== serverIds.length) {
          likeSongsList.value.detail = {
            ...likeSongsList.value.detail,
            count: serverIds.length,
          }
        }

        // 持久化
        await musicDB.setItem('likeSongsList', cloneDeep(toRaw(likeSongsList.value)))

        console.log(
          `🔄 同步喜欢歌曲: +${addedIds.length} 新增, -${removedIds.length} 移除`,
        )
        return { added: addedIds.length, removed: removedIds.length }
      } catch (error) {
        console.error('syncLikeSongs 失败:', error)
        return { added: 0, removed: 0 }
      }
    }

    /**
     * 登录后加载用户创建的歌单列表
     */
    async function loadUserCreatedPlaylists() {
      if (!authStore.isLogin) return

      try {
        const { data, error } = await fetchUserPlaylists()
        if (error || !data) {
          console.warn('加载用户歌单失败:', error)
          return
        }

        // API 返回 PlaylistDetailVO[]，字段已匹配 CoverType
        userCreatedPlaylists.value = data.map((item: any) => ({
          ...item,
          cover: item.cover || '/img/song.jpg?asset',
        })) as CoverType[]

        console.log(`✅ 已加载用户歌单: ${userCreatedPlaylists.value.length} 个`)
      } catch (err) {
        console.error('loadUserCreatedPlaylists 失败:', err)
      }
    }

    /** 添加用户创建的歌单（创建成功后调用） */
    function addCreatedPlaylist(playlist: CoverType) {
      const exists = userCreatedPlaylists.value.find((p) => p.id === playlist.id)
      if (!exists) {
        userCreatedPlaylists.value.unshift(playlist)
      }
    }

    /** 移除用户创建的歌单 */
    function removeCreatedPlaylist(playlistId: number | string) {
      userCreatedPlaylists.value = userCreatedPlaylists.value.filter(
        (p) => p.id !== playlistId,
      )
    }

    /** 加载最近播放列表（优先本地缓存，再服务端刷新） */
    async function loadHistory() {
      // 先从本地缓存恢复，实现即时渲染
      const cached = await musicDB.getItem<SongType[]>('historyList')
      if (cached && Array.isArray(cached) && cached.length > 0) {
        historyList.value = cached
      }

      // 再从服务端拉取最新数据
      try {
        const { data } = await fetchRecentList({ current: 1, size: 100 })
        if (data?.records) {
          historyList.value = data.records
          await musicDB.setItem('historyList', cloneDeep(toRaw(data.records)))
        }
      } catch (e) {
        console.error('loadHistory 失败:', e)
      }
    }

    /** 清空最近播放 */
    async function clearHistory() {
      try {
        await clearRecentHistory()
      } catch (e) {
        console.error('clearHistory API 失败:', e)
      }
      historyList.value = []
      await musicDB.removeItem('historyList')
    }

    /** 保存上一次登录的用户名 */
    function saveLastUsername(username: string) {
      lastUsername.value = username
    }

    /** 加载上一次登录的用户名 */
    function loadLastUsername(): string {
      return lastUsername.value
    }

    /** 清除所有用户数据（退出登录时调用） */
    async function clearUserData() {
      likeSongsList.value = {
        detail: {
          id: 0,
          name: '我喜欢的音乐',
          cover: '/img/album.jpg?asset',
        },
        data: [],
      }
      userLikeData.value = { songs: [], playlists: [], artists: [], albums: [], mvs: [] }
      userCreatedPlaylists.value = []
      personalFM.value = { playIndex: 0, list: [] }
      dailySongsData.value = { timestamp: null, list: [] }
      historyList.value = []
      // 注意：不清理 lastUsername，退出登录后仍保留以便下次自动填充

      await Promise.all([
        musicDB.removeItem('likeSongsList'),
        musicDB.removeItem('historyList'),
        backgroundDB.removeItem('image'),
      ])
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
      searchHistory,
      personalFM,
      dailySongsData,
      userLikeData,
      likeSongsList,
      userCreatedPlaylists,
      historyList,
      coverVersion,
      likeDataLoading,
      lastUsername,
      // getters
      personalFMSong,
      isLikeSong,
      // actions
      saveBackgroundImage,
      getBackgroundImage,
      clearBackgroundImage,
      setLikeSongsList,
      getUserLikePlaylist,
      loadLikeSongsData,
      syncLikeSongs,
      loadUserCreatedPlaylists,
      addCreatedPlaylist,
      removeCreatedPlaylist,
      saveLastUsername,
      loadLastUsername,
      clearUserData,
      bumpCoverVersion,
      getCoverUrl,

      setPersonalFMList,
      setDailySongsList,
      loadDailySongsData,
      loadHistory,
      clearHistory,
    }
  },
  {
    persist: {
      storage: localStorage,
      pick: ['searchHistory','userLikeData', 'likeSongsList', 'lastUsername'],
    },
  },
)
