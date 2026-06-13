// stores/lyric.ts
import { defineStore } from 'pinia'
import { fetchLyric } from '@/service/api/song'
import type { SongLyric } from '@/typings/main'
import { LyricLine, parseLrc, parseYrc } from '@applemusic-like-lyrics/lyric'
import { SetupStoreId } from '@/enum'
import { alignLyricLines, alignLyrics } from '@/utils/lyricParser'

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

        // ── 歌词解析与翻译合并（两轮对齐）─────────────────────────────
        //
        // 后端可能返回两种格式：
        //   A. 原文和译文交错在 original.content 中（同本地 LRC）
        //   B. 原文在 original.content，译文在 translated.content（独立字段）
        //   C. 两者都有（交错 + 独立翻译互补）
        //
        // 处理流程：
        //   第 1 轮：alignLyricLines 合并 original 内部的交错译文
        //   第 2 轮：alignLyrics     补充合并 translated 字段的独立译文
        //   两轮幂等，不会互相覆盖已填充的 translatedLyric ─────────────

        let lrcData: LyricLine[] = []
        let yrcData: LyricLine[] = []

        if (original?.content) {
          if (original.format === 'yrc') {
            yrcData = parseLyricContent(original.content, 'yrc')
            lrcData = yrcData
          } else {
            // 第 1 轮：合并原文内部的交错译文（相同时间戳 → translatedLyric）
            lrcData = parseLyricContent(original.content, 'lrc')
            lrcData = alignLyricLines(lrcData, { maxTimeDiff: 1 })
          }
        }

        // 第 2 轮：补充合并独立翻译字段（300ms 容差双指针对齐）
        if (translated?.content && lrcData.length > 0) {
          const translatedLines = parseLyricContent(translated.content, 'lrc')
          lrcData = alignLyrics(lrcData, translatedLines, 'translatedLyric')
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

    // 立即清除旧歌词，防止并发读取（如 pushFull）获取到上一首歌的歌词
    currentLyric.value = { lrcData: [], yrcData: [], currentIndex: -1 }
    lyricIndex.value = -1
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
   *
   * 本地 LRC 文件内原文和译文交错排列，通过相同时间戳关联：
   *   [00:10.00] 原文行
   *   [00:10.00] 译文行
   *
   * 使用 alignLyricLines 单数组合并：group[0]=原文，group[1]=译文，group[2]=音译
   */
  const setLocalLyric = (rawLrc: string) => {
    if (!rawLrc) {
      currentLyric.value = { lrcData: [], yrcData: [], currentIndex: -1 }
      return
    }
    try {
      const rawLines = parseLrc(rawLrc)
      const aligned = alignLyricLines(rawLines, { maxTimeDiff: 1 })
      currentLyric.value = {
        lrcData: aligned.filter((l) => l.words.length > 0),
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
