import { inTauri } from '@/utils/env'
import { useLyricStore, usePlayStore } from '@/stores'

export const useSyncPlayerState = () => {
  let rafId: number | null = null
  let syncFrameCounter = 0
  let unwatchLyric: (() => void) | null = null
  let pushFullInProgress = false
  const SYNC_EVERY_N_FRAMES = 12

  const playStore = usePlayStore()
  const lyricStore = useLyricStore()

  const getInvoke = async () => {
    const { invoke } = await import('@tauri-apps/api/core')
    return invoke
  }

  const pushFull = async (): Promise<void> => {
    if (!inTauri) return
    // 未播放时不推送全量状态，避免启动时5次无效IPC调用
    if (!playStore.playStatus) return
    // 防止并发调用堆积（多个 watch 同时触发）
    if (pushFullInProgress) return
    pushFullInProgress = true
    try {
      const invoke = await getInvoke()
      const track = playStore.playSong

      let lines = lyricStore.hasYrc
        ? lyricStore.currentLyric.yrcData
        : lyricStore.currentLyric.lrcData

      if (lines.length === 0 && track.id !== 0) {
        if (!lyricStore.loading) {
          await lyricStore.loadLyric(track.id as number)
          lines = lyricStore.hasYrc
            ? lyricStore.currentLyric.yrcData
            : lyricStore.currentLyric.lrcData
        }
      }

      const firstLine = lines[0]?.words?.map((w) => w.word).join('') || ''
      console.log(
        `[SyncPlayerState] pushFull: track=${track.name}, ` +
          `lyric=${lines.length}行, 首行="${firstLine}"`,
      )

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
    } finally {
      pushFullInProgress = false
    }
  }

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
    console.log('[SyncPlayerState] start')
    syncFrameCounter = 0
    rafId = requestAnimationFrame(loop)
  }

  const stop = (): void => {
    if (rafId !== null) {
      console.log('[SyncPlayerState] stop')
      cancelAnimationFrame(rafId)
      rafId = null
    }
    if (unwatchLyric) {
      unwatchLyric()
      unwatchLyric = null
    }
  }

  return { pushFull, pushPosition, start, stop }
}
