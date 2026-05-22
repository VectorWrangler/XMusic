import { inTauri } from '@/utils/env'
import { usePlayStore } from '@/stores/play'
import { useLyricStore } from '@/stores/lyric'

/**
 * 播放状态同步到 Tauri Rust 后端
 *
 * 使用方式：
 *   const sync = useNowPlayingSync()
 *   sync.start()    // 开始位置同步
 *   sync.pushFull() // 曲目/歌词变化时推送完整快照
 *   sync.stop()     // 停止位置同步
 */
export const useSyncPlayerState = () => {
  let rafId: number | null = null
  let syncFrameCounter = 0
  const SYNC_EVERY_N_FRAMES = 12 // ≈200ms (60fps × 0.2s)

  const playStore = usePlayStore()
  const lyricStore = useLyricStore()

  /** 获取 invoke（动态导入，非 Tauri 环境不加载） */
  const getInvoke = async () => {
    const { invoke } = await import('@tauri-apps/api/core')
    return invoke
  }

  /** 同步完整播放状态（曲目/歌词变化时调用） */
  const pushFull = async (): Promise<void> => {
    if (!inTauri) return
    try {
      const invoke = await getInvoke()
      const track = playStore.playSong
      const lines = lyricStore.hasYrc
        ? lyricStore.currentLyric.yrcData
        : lyricStore.currentLyric.lrcData

      await invoke('update_now_playing', {
        payload: {
          track:
            track.id !== 0
              ? {
                  id: track.id,
                  name: track.name,
                  artists: track.artists || '未知歌手',
                  album: track.album || null,
                  duration: track.duration || 0,
                  cover: track.cover || undefined,
                }
              : null,
          lyric: lines,
          source: null,
        },
      })
    } catch (error) {
      console.error('[SyncPlayerState] pushFull 失败:', error)
    }
  }

  /** 同步播放位置（高频，约 200ms 一次） */
  const pushPosition = async (): Promise<void> => {
    if (!inTauri) return
    try {
      const invoke = await getInvoke()
      await invoke('sync_now_playing_position', {
        position: playStore.currentTime,
        playing: playStore.playStatus,
      })
    } catch {}
  }

  /** RAF 循环 */
  const loop = (): void => {
    syncFrameCounter++
    if (syncFrameCounter >= SYNC_EVERY_N_FRAMES) {
      syncFrameCounter = 0
      pushPosition()
    }
    rafId = requestAnimationFrame(loop)
  }

  const start = (): void => {
    if (!inTauri || rafId !== null) return
    syncFrameCounter = 0
    rafId = requestAnimationFrame(loop)
  }

  const stop = (): void => {
    if (rafId !== null) {
      cancelAnimationFrame(rafId)
      rafId = null
    }
  }

  return { pushFull, pushPosition, start, stop }
}
