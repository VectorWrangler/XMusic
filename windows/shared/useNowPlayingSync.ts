import { shallowRef, ref, onMounted, onBeforeUnmount } from 'vue'
import type { Ref, ShallowRef } from 'vue'
import { invoke } from '@tauri-apps/api/core'
import { listen, type UnlistenFn } from '@tauri-apps/api/event'
import type { LyricLine } from '@shared/lyrics'
import type { NowPlayingSnapshot, NowPlayingTrack } from '@shared/now_playing'
import { clampLastLineEnd } from '@windows/shared/utils/lyric_sync'

/** 同步偏差阈值；偏差超过此值才重置锚点，避免每次 5Hz 同步都打断动画 */
const SYNC_DRIFT_THRESHOLD = 300

/** 提供给逐字高亮的非响应式当前播放时间 */
let currentNowPlayingMs = 0

export const getNowPlayingCurrentMs = (): number => currentNowPlayingMs

export interface NowPlayingSyncOptions {
  /** 选择当前主行索引的算法 */
  pickIndex: (lyric: LyricLine[], time: number) => number
  /** 日志 / 错误前缀 */
  logTag: string
}

export interface NowPlayingSync {
  track: ShallowRef<NowPlayingTrack | null>
  lyric: ShallowRef<LyricLine[]>
  playing: Ref<boolean>
  primaryIndex: Ref<number>
}

/**
 * 播放状态同步：拉取/订阅快照、维护播放锚点、RAF 高频更新 currentMs 与 primaryIndex
 */
export const useNowPlayingSync = (options: NowPlayingSyncOptions): NowPlayingSync => {
  const { pickIndex, logTag } = options

  const track = shallowRef<NowPlayingTrack | null>(null)
  const lyric = shallowRef<LyricLine[]>([])
  const playing = ref(false)
  const primaryIndex = ref(-1)

  let anchorPos = 0
  let anchorPerf = 0
  let anchorInitialized = false
  let rafId: number | null = null

  const resetAnchor = (positionMs: number, sendTimestamp: number): void => {
    const ipcDelay = Math.max(0, Date.now() - sendTimestamp)
    anchorPos = positionMs + (playing.value ? ipcDelay : 0)
    anchorPerf = performance.now()
    currentNowPlayingMs = anchorPos
    anchorInitialized = true
  }

  // 仅当与 RAF 插值的偏差超过阈值时才重置锚点
  const applyAnchor = (positionMs: number, sendTimestamp: number): void => {
    if (!anchorInitialized || !playing.value) {
      resetAnchor(positionMs, sendTimestamp)
      return
    }
    const ipcDelay = Math.max(0, Date.now() - sendTimestamp)
    const candidate = positionMs + ipcDelay
    const projected = anchorPos + (performance.now() - anchorPerf)
    if (Math.abs(candidate - projected) > SYNC_DRIFT_THRESHOLD) {
      resetAnchor(positionMs, sendTimestamp)
    }
  }

  const applySnapshot = (snap: NowPlayingSnapshot): void => {
    track.value = snap.track
    const mainLines = snap.lyric.filter((line) => !line.isBG)
    lyric.value = clampLastLineEnd(mainLines, snap.track?.duration)
    playing.value = snap.playing
    primaryIndex.value = -1
    resetAnchor(snap.position, snap.sendTimestamp)
    // 日志
    const firstLine = snap.lyric[0]?.words?.map((w) => w.word).join('') || ''
    const lastLine =
      snap.lyric[snap.lyric.length - 1]?.words?.map((w) => w.word).join('') || ''
    console.log(
      `[${logTag}] 收到快照: track=${snap.track?.name ?? '无'}, ` +
        `lyric=${snap.lyric.length}行, ` +
        `首行="${firstLine}", 尾行="${lastLine}"`,
    )
  }

  const syncOnce = (): void => {
    const next = playing.value ? anchorPos + (performance.now() - anchorPerf) : anchorPos
    currentNowPlayingMs = next
    const idx = pickIndex(lyric.value, next)
    if (idx !== primaryIndex.value) primaryIndex.value = idx
  }

  const tick = (): void => {
    syncOnce()
    rafId = playing.value ? requestAnimationFrame(tick) : null
  }

  const kickTick = (): void => {
    if (rafId !== null) return
    rafId = requestAnimationFrame(tick)
  }

  const unsubscribers: UnlistenFn[] = []
  /** 实时事件已先行覆盖快照后，丢弃晚到的初始 snapshot 结果 */
  let liveSnapshotApplied = false

  onMounted(async () => {
    // 先订阅事件
    try {
      const unlisten1 = await listen<NowPlayingSnapshot>(
        'now-playing-lyric-change',
        (event) => {
          liveSnapshotApplied = true
          applySnapshot(event.payload)
          kickTick()
        },
      )
      unsubscribers.push(unlisten1)

      const unlisten2 = await listen<{
        playing: boolean
        position: number
        sendTimestamp: number
      }>('now-playing-position-sync', (event) => {
        playing.value = event.payload.playing
        applyAnchor(event.payload.position, event.payload.sendTimestamp)
        kickTick()
      })
      unsubscribers.push(unlisten2)
    } catch (error) {
      console.error(`[${logTag}] Failed to subscribe to events`, error)
    }

    // 再请求快照
    try {
      const snap = await invoke<NowPlayingSnapshot>('request_now_playing_snapshot')
      if (!liveSnapshotApplied && snap.lyric.length > 0) {
        applySnapshot(snap)
      }
    } catch (error) {
      console.error(`[${logTag}] requestSnapshot failed`, error)
    }

    kickTick()
  })

  onBeforeUnmount(() => {
    if (rafId !== null) {
      cancelAnimationFrame(rafId)
      rafId = null
    }
    for (const off of unsubscribers) off()
  })

  return { track, lyric, playing, primaryIndex }
}
