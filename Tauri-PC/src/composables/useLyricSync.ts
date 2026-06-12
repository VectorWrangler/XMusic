import { usePlayStore } from '@/stores/play'
import { useLyricStore } from '@/stores/lyric'

export function useLyricSync(offset = 0) {
  const playStore = usePlayStore()
  const lyricStore = useLyricStore()

  // 直接从 store 获取，不需要 .value
  const currentLine = computed(() => lyricStore.currentLine)
  const lyricIndex = computed(() => lyricStore.lyricIndex)
  const hasLrc = computed(() => lyricStore.hasLrc)
  const loading = computed(() => lyricStore.loading)

  let rafId: number | null = null

  const startSync = () => {
    if (rafId) return

    const sync = () => {
      lyricStore.updateIndex(playStore.currentTime, offset)
      rafId = requestAnimationFrame(sync)
    }
    rafId = requestAnimationFrame(sync)
  }

  const stopSync = () => {
    if (rafId) {
      cancelAnimationFrame(rafId)
      rafId = null
    }
  }

  // 监听歌曲切换
  watch(
    () => playStore.playSong.id,
    async (newId) => {
      stopSync()

      if (newId && newId !== 0) {
        await lyricStore.loadLyric(newId)
      }

      if (playStore.playStatus && hasLrc.value) {
        startSync()
      }
    },
    { immediate: true },
  )

  // 监听播放状态
  watch(
    () => playStore.playStatus,
    (isPlaying) => {
      if (isPlaying && hasLrc.value) {
        startSync()
      } else {
        stopSync()
      }
    },
  )

  onUnmounted(() => {
    stopSync()
  })

  return {
    currentLine,
    lyricIndex,
    hasLrc,
    loading,
  }
}
