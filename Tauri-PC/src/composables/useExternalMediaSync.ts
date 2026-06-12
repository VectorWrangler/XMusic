import { inTauri } from '@/utils/env'
import { usePlayStore } from '@/stores'
import { useAudioManager } from '@/service/audio-player/AudioManager'
import { invoke } from '@tauri-apps/api/core'
import type { LoopMode } from '@/typings/player'
import { listen, UnlistenFn } from '@tauri-apps/api/event'

// ── 类型（与 backend model.rs 对应） ──

interface ExternalMediaEvent {
  type:
    | 'play'
    | 'pause'
    | 'stop'
    | 'nextSong'
    | 'previousSong'
    | 'toggleShuffle'
    | 'toggleRepeat'
    | 'setRate'
    | 'setVolume'
    | 'seek'
  positionMs?: number
  rate?: number
  volume?: number
}

// ── composable ──

export const useExternalMediaSync = () => {
  if (!inTauri) return

  const playStore = usePlayStore()
  const player = useAudioManager()

  let unlistenEvent: UnlistenFn | null = null
  let timelineTimer: ReturnType<typeof setInterval> | null = null
  const TIMELINE_INTERVAL_MS = 5000

  // ── 辅助函数 ──

  const getArtistsText = (): string =>
    playStore.playSong.artists?.map((a) => a.name).join(' / ') || ''

  const getCoverUrl = (): string | undefined => {
    return playStore.songCover || undefined
  }

  const getNcmId = (): number | undefined => {
    const id = playStore.playSong.id
    return id > 0 ? id : undefined
  }

  // ── 各命令调用 ──

  const callUpdateMetadata = async (): Promise<void> => {
    if (!inTauri) return
    const song = playStore.playSong
    if (song.id === 0) return

    try {
      await invoke('external_media_update_metadata', {
        payload: {
          songName: song.name,
          authorName: getArtistsText(),
          albumName: song.album?.name || '',
          originalCoverUrl: getCoverUrl(),
          ncmId: getNcmId(),
          duration: playStore.duration > 0 ? playStore.duration : undefined,
        },
      })
    } catch (e) {
      console.error('[ExternalMedia] updateMetadata 失败:', e)
    }
  }

  const callUpdatePlayState = async (): Promise<void> => {
    if (!inTauri) return
    try {
      await invoke('external_media_update_play_state', {
        payload: {
          status: playStore.playStatus ? 'playing' : 'paused',
        },
      })
    } catch (e) {
      console.error('[ExternalMedia] updatePlayState 失败:', e)
    }
  }

  const callUpdatePlayMode = async (): Promise<void> => {
    if (!inTauri) return
    const loopMode: LoopMode = playStore.loopMode
    const isShuffling = loopMode === 'shuffle'
    let repeatMode: 'none' | 'track' | 'list'

    switch (loopMode) {
      case 'singleLoop':
        repeatMode = 'track'
        break
      case 'shuffle':
        repeatMode = 'list'
        break
      default: // listLoop
        repeatMode = 'list'
        break
    }

    try {
      await invoke('external_media_update_play_mode', {
        payload: { isShuffling, repeatMode },
      })
    } catch (e) {
      console.error('[ExternalMedia] updatePlayMode 失败:', e)
    }
  }

  const callUpdateTimeline = async (seeked = false): Promise<void> => {
    if (!inTauri) return
    try {
      await invoke('external_media_update_timeline', {
        payload: {
          currentTime: playStore.currentTime,
          totalTime: playStore.duration,
          seeked,
        },
      })
    } catch (e) {
      console.error('[ExternalMedia] updateTimeline 失败:', e)
    }
  }

  const callUpdatePlaybackRate = async (): Promise<void> => {
    if (!inTauri) return
    try {
      await invoke('external_media_update_playback_rate', {
        rate: playStore.playRate,
      })
    } catch (e) {
      console.error('[ExternalMedia] updatePlaybackRate 失败:', e)
    }
  }

  const callUpdateVolume = async (): Promise<void> => {
    if (!inTauri) return
    try {
      await invoke('external_media_update_volume', {
        volume: playStore.playVolume,
      })
    } catch (e) {
      console.error('[ExternalMedia] updateVolume 失败:', e)
    }
  }

  // ── 事件处理 ──

  const handleSystemMediaEvent = (event: ExternalMediaEvent): void => {
    console.log('[ExternalMedia] 收到系统媒体事件:', event.type)

    try {
      switch (event.type) {
        case 'play':
          player.resume()
          break
        case 'pause':
          player.pause()
          break
        case 'stop':
          player.stop()
          break
        case 'nextSong':
          console.log('[ExternalMedia] 执行 next()')
          player.next()
          break
        case 'previousSong':
          console.log('[ExternalMedia] 执行 prev()')
          player.prev()
          break
        case 'seek':
          if (event.positionMs != null) {
            console.log('[ExternalMedia] 执行 seek()', event.positionMs)
            player.seek(event.positionMs)
          }
          break
        case 'setRate':
          if (event.rate != null) {
            player.setPlaybackRate(event.rate)
          }
          break
        case 'toggleShuffle':
        case 'toggleRepeat':
          player.changeLoopMode()
          break
        default:
          break
      }
    } catch (error) {
      console.error('[ExternalMedia] 事件处理异常:', event.type, error)
    }
  }

    // ── 生命周期 ──

  onMounted(async () => {
    // 1. 初始化服务
    try {
      await invoke('external_media_init')
      await invoke('external_media_enable')
      console.log('[ExternalMedia] 初始化完成')
    } catch (e) {
      console.error('[ExternalMedia] 初始化失败:', e)
      return
    }

    // 2. 监听 OS 系统媒体事件
    try {
      unlistenEvent = await listen<ExternalMediaEvent>(
        'system-media-event',
        (event) => {
          handleSystemMediaEvent(event.payload)
        },
      )
    } catch (e) {
      console.error('[ExternalMedia] 监听系统事件失败:', e)
    }

    // 3. 初始化完成后，推送当前全量状态（解决持久化恢复时 watcher 早于 init 的问题）
    await syncFullState()

    // 4. 定时同步 timeline（5 秒一次，不高频）
    timelineTimer = setInterval(() => {
      if (playStore.playSong.id !== 0) {
        callUpdateTimeline()
      }
    }, TIMELINE_INTERVAL_MS)
  })

  onBeforeUnmount(async () => {
    if (timelineTimer) {
      clearInterval(timelineTimer)
      timelineTimer = null
    }
    if (unlistenEvent) {
      unlistenEvent()
      unlistenEvent = null
    }
    try {
      await invoke('external_media_shutdown')
    } catch (e) {
      console.error('[ExternalMedia] shutdown 失败:', e)
    }
  })

  /** 推送所有当前状态（初始化完成后调用一次） */
  const syncFullState = async (): Promise<void> => {
    await callUpdateMetadata()
    await callUpdatePlayState()
    await callUpdatePlayMode()
    await callUpdatePlaybackRate()
    await callUpdateVolume()
    if (playStore.playSong.id !== 0) {
      await callUpdateTimeline()
    }
  }

  // ── Watcher 监听状态变化（无 immediate，全量状态由 syncFullState 推送） ──

  // 歌曲切换 → 更新元数据 + timeline
  watch(
    () => playStore.playSong.id,
    (newId, oldId) => {
      if (newId !== 0 && newId !== oldId) {
        callUpdateMetadata()
        callUpdateTimeline()
      }
    },
  )

  // 播放/暂停 → 更新播放状态
  watch(
    () => playStore.playStatus,
    () => {
      callUpdatePlayState()
    },
  )

  // 循环模式 → 更新播放模式
  watch(
    () => playStore.loopMode,
    () => {
      callUpdatePlayMode()
    },
  )

  // 播放速率
  watch(
    () => playStore.playRate,
    () => {
      callUpdatePlaybackRate()
    },
  )

  // 音量
  watch(
    () => playStore.playVolume,
    () => {
      callUpdateVolume()
    },
  )

  // 主动 seek / 进度跳转 → 同步 timeline（标记 seeked）
  watch(
    () => playStore.currentTime,
    (newTime, oldTime) => {
      if (playStore.playSong.id === 0) return
      const diff = Math.abs(newTime - (oldTime ?? 0))
      // 非自然变化（跳转 > 2秒）视为 seek 操作
      if (diff > 2000) {
        callUpdateTimeline(true)
      }
    },
  )
}
