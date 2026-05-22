<script setup lang="ts">
import { getCurrentWindow } from '@tauri-apps/api/window'
import { invoke } from '@tauri-apps/api/core'
import { useDebounceFn } from '@vueuse/core'
import type { DesktopLyricSettings } from '@shared/lyric_window'
import { DEFAULT_DESKTOP_LYRIC } from '@shared/lyric_window'
import { useHoverState } from '@windows/desktop-lyric/composables/useHoverState'
import { useNowPlayingSync } from '@windows/shared/useNowPlayingSync'
import { pickPrimaryIndex } from '@windows/shared/utils/lyric_sync'
import { getArtistsText } from '@windows/shared/utils/track-helper'

const appWindow = getCurrentWindow()

const config = reactive<DesktopLyricSettings>({ ...DEFAULT_DESKTOP_LYRIC })

const { track, lyric, playing, primaryIndex } = useNowPlayingSync({
  pickIndex: pickPrimaryIndex,
  logTag: 'desktop-lyric',
})

const { isHovered } = useHoverState()

// 原始异步保存函数（与之前完全一致）
async function saveWindowState(
  x: number | null,
  y: number | null,
  width: number | null,
  height: number | null,
): Promise<void> {
  const pos = x != null ? { x, y: y! } : await appWindow.outerPosition()
  const size = width != null ? { width, height: height! } : await appWindow.innerSize()

  await invoke('save_lyric_window_state', {
    x: pos.x,
    y: pos.y,
    width: size.width,
    height: size.height,
  })
}

// 创建防抖版本，300ms 内多次调用只执行最后一次
const debouncedSave = useDebounceFn(saveWindowState, 300)

appWindow.onMoved(({ payload }) => {
  console.log('[DesktopLyric] 移动事件')
  debouncedSave(payload.x, payload.y, null, null)
})

appWindow.onResized(({ payload }) => {
  console.log('[DesktopLyric] 尺寸改变事件')
  debouncedSave(null, null, payload.width, payload.height)
})

const artistsText = computed<string>(() => getArtistsText(track.value))

const resolvedFontFamily = computed<string>(() => {
  const ff = config.fontFamily?.trim()
  if (!ff || ff === 'system-ui') return 'system-ui, sans-serif'
  return `${ff}, system-ui, sans-serif`
})

const rootStyle = computed(() => ({
  '--dl-played': config.playedColor,
  '--dl-unplayed': config.unplayedColor,
  '--dl-stroke': config.strokeColor,
  '--dl-mask': config.backgroundMaskColor,
  '--dl-anim': config.animation ? '0.6s' : '0s',
  fontFamily: resolvedFontFamily.value,
}))
const persistentTextAlign = computed<'left' | 'center' | 'right'>(() =>
  config.align === 'justify' ? 'center' : config.align,
)
</script>

<template>
  <div
    class="root"
    data-tauri-drag-region
    :class="{ hovered: isHovered, locked: config.locked }"
    :style="rootStyle"
    @contextmenu.prevent
  >
    <div
      v-if="track && config.alwaysShowSongInfo"
      class="persistent-info"
      :class="{ hidden: isHovered }"
      :style="{ textAlign: persistentTextAlign }"
    >
      <div class="info-box" :class="{ 'has-mask': config.backgroundMask }">
        <div class="name">{{ track.name }}</div>
        <div v-if="artistsText" class="artist">{{ artistsText }}</div>
      </div>
    </div>
    <div class="header">
      <div class="header-section header-left">
        <div class="song-info">
          <div class="song-title">{{ track?.name ?? 'XMusic Desktop Lyric' }}</div>
          <div v-if="track" class="song-artist">{{ artistsText || '未知艺术家' }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.root {
  height: 100%;
  width: 100%;
}
</style>
