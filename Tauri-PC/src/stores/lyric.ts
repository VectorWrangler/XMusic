// stores/lyric.ts
import { defineStore } from 'pinia'
import { fetchLyric } from '@/service/api/song'
import type { SongLyric } from '@/typings/main'
import { LyricLine, parseLrc, parseYrc } from '@applemusic-like-lyrics/lyric'
import { SetupStoreId } from '@/enum'

interface CacheItem {
  lyric: SongLyric
  timestamp: number
}

const CACHE_DURATION = 10 * 60 * 1000 // 10分钟

export const useLyricStore = defineStore(SetupStoreId.Lyrics, () => {
  // 状态
  const currentLyric = ref<SongLyric>({ lrcData: [], yrcData: [], currentIndex: -1 })
  const lyricIndex = ref(-1)
  const loading = ref(false)
  const error = ref<string | null>(null)

  // 缓存
  const cache = new Map<number, CacheItem>()
  let pendingRequest: Promise<SongLyric> | null = null
  let pendingSongId = 0

  // 计算属性
  const hasLrc = computed(() => currentLyric.value.lrcData.length > 0)
  const hasYrc = computed(() => currentLyric.value.yrcData.length > 0)

  const currentLine = computed(() => {
    if (lyricIndex.value === -1) return null
    if (hasYrc.value && currentLyric.value.yrcData[lyricIndex.value]) {
      return currentLyric.value.yrcData[lyricIndex.value]
    }
    return currentLyric.value.lrcData[lyricIndex.value] || null
  })

  /**
   * 解析歌词内容
   */
  const parseLyricContent = (content: string, format?: string): LyricLine[] => {
    if (!content) return []
    try {
      if (format === 'yrc') {
        return parseYrc(content)
      }
      return parseLrc(content)
    } catch (error) {
      console.error('解析歌词失败:', error)
      return []
    }
  }

  /**
   * 获取并解析歌词
   */
  const fetchLyricData = async (
    songId: number,
    forceRefresh = false,
  ): Promise<SongLyric> => {
    // 检查缓存
    if (!forceRefresh && cache.has(songId)) {
      const cached = cache.get(songId)!
      if (Date.now() - cached.timestamp < CACHE_DURATION) {
        return cached.lyric
      } else {
        cache.delete(songId)
      }
    }

    // 检查正在进行的请求
    if (pendingRequest && pendingSongId === songId) {
      return pendingRequest
    }

    pendingSongId = songId
    pendingRequest = (async () => {
      try {
        const response = await fetchLyric(songId)

        if (response.error || !response.data) {
          return { lrcData: [], yrcData: [], currentIndex: -1 }
        }

        const { original, translated } = response.data

        // 解析原文歌词
        let lrcData: LyricLine[] = []
        let yrcData: LyricLine[] = []

        if (original?.content) {
          if (original.format === 'yrc') {
            yrcData = parseLyricContent(original.content, 'yrc')
            lrcData = yrcData
          } else {
            lrcData = parseLyricContent(original.content, 'lrc')
          }
        }

        // 合并翻译歌词
        if (translated?.content && lrcData.length > 0) {
          const translatedLines = parseLyricContent(translated.content, 'lrc')
          for (let i = 0; i < Math.min(lrcData.length, translatedLines.length); i++) {
            lrcData[i].translatedLyric =
              translatedLines[i].words?.map((w) => w.word).join('') || ''
          }
        }

        const lyric: SongLyric = {
          lrcData,
          yrcData,
          currentIndex: -1,
        }

        cache.set(songId, { lyric, timestamp: Date.now() })
        return lyric
      } finally {
        pendingRequest = null
      }
    })()

    return pendingRequest
  }

  /**
   * 加载歌词
   */
  const loadLyric = async (songId: number, forceRefresh = false) => {
    if (!songId || songId === 0) {
      currentLyric.value = { lrcData: [], yrcData: [], currentIndex: -1 }
      lyricIndex.value = -1
      return
    }

    loading.value = true
    error.value = null

    try {
      const lyric = await fetchLyricData(songId, forceRefresh)
      currentLyric.value = lyric
      lyricIndex.value = lyric.currentIndex ?? -1
    } catch (err) {
      error.value = err instanceof Error ? err.message : '加载歌词失败'
      console.error('加载歌词失败:', err)
      currentLyric.value = { lrcData: [], yrcData: [], currentIndex: -1 }
    } finally {
      loading.value = false
    }
  }

  /**
   * 从原始 LRC 文本加载本地歌曲歌词
   * 两行时间相同时，第一行为原文，第二行为译文
   */
  const setLocalLyric = (rawLrc: string) => {
    if (!rawLrc) {
      currentLyric.value = { lrcData: [], yrcData: [], currentIndex: -1 }
      return
    }
    try {
      const rawLines = parseLrc(rawLrc)
      const merged: LyricLine[] = []

      for (let i = 0; i < rawLines.length; i++) {
        const curr = rawLines[i]
        const next = rawLines[i + 1]

        if (
          next &&
          Math.abs(curr.startTime - next.startTime) < 0.001 &&
          !curr.translatedLyric
        ) {
          // 相同时间戳：当前行原文 + 下一行译文
          const translatedText = next.words.map((w) => w.word).join('')
          const afterNext = rawLines[i + 2]
          merged.push({
            ...curr,
            translatedLyric: translatedText,
            endTime: afterNext?.startTime ?? (curr.startTime + 5),
          })
          i++ // 跳过译文行
        } else {
          merged.push({
            ...curr,
            endTime: next?.startTime ?? (curr.startTime + 5),
          })
        }
      }

      currentLyric.value = {
        lrcData: merged.filter((l) => l.words.length > 0),
        yrcData: [],
        currentIndex: -1,
      }
      lyricIndex.value = -1
    } catch {
      currentLyric.value = { lrcData: [], yrcData: [], currentIndex: -1 }
    }
  }

  /**
   * 更新歌词索引
   */
  const updateIndex = (time: number, offset = 0) => {
    const lines = hasYrc.value ? currentLyric.value.yrcData : currentLyric.value.lrcData

    if (!lines.length) {
      if (lyricIndex.value !== -1) {
        lyricIndex.value = -1
      }
      return
    }

    const adjustedTime = time + offset
    let newIndex = -1

    for (let i = 0; i < lines.length; i++) {
      if (adjustedTime >= lines[i].startTime) {
        newIndex = i
      } else {
        break
      }
    }

    if (newIndex !== lyricIndex.value) {
      lyricIndex.value = newIndex
      currentLyric.value.currentIndex = newIndex
    }
  }

  /**
   * 重置
   */
  const reset = () => {
    currentLyric.value = { lrcData: [], yrcData: [], currentIndex: -1 }
    lyricIndex.value = -1
    loading.value = false
    error.value = null
  }

  return {
    currentLyric,
    lyricIndex,
    loading,
    error,
    hasLrc,
    hasYrc,
    currentLine,
    loadLyric,
    setLocalLyric,
    updateIndex,
    reset,
  }
})
