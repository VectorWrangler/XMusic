<script setup lang="ts">
import type { DesktopLyricSettings } from '@shared/lyric_window'
import { DEFAULT_DESKTOP_LYRIC } from '@shared/lyric_window'
import { useHoverState } from '@windows/desktop_lyric/composables/useHoverState'
import { useNowPlayingSync } from '@windows/shared/useNowPlayingSync'
import { pickPrimaryIndex } from '@windows/shared/utils/lyric_sync'
import { getArtistsText } from '@windows/shared/utils/track-helper'
const config = reactive<DesktopLyricSettings>({ ...DEFAULT_DESKTOP_LYRIC })

const { track, lyric, playing, primaryIndex } = useNowPlayingSync({
  pickIndex: pickPrimaryIndex,
  logTag: 'desktop-lyric',
})

const { isHovered } = useHoverState()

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
