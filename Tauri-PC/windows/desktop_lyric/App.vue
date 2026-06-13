<script setup lang="ts">
import type {DesktopLyricSettings} from '@shared/lyric_window'
import {DEFAULT_DESKTOP_LYRIC} from '@shared/lyric_window'
import {useHoverState} from '@windows/desktop_lyric/composables/useHoverState'
import {useLineTickProvider} from '@windows/desktop_lyric/composables/useLineTick'
import {useNowPlayingSync} from '@windows/shared/useNowPlayingSync'
import {pickPrimaryIndex} from '@windows/shared/utils/lyric_sync'
import {getArtistsText} from '@windows/shared/utils/track-helper'
import {TransitionGroup} from 'vue'
import {invoke} from '@tauri-apps/api/core'
import LyricLine from '@windows/desktop_lyric/components/LyricLine.vue'
import {
  type DisplayItem,
  getLineTop,
  makePlaceholderLine,
  resolveAlign,
  resolveWordByWord,
} from '@windows/desktop_lyric/utils'
import {WebviewWindow} from "@tauri-apps/api/webviewWindow";
import {emit} from "@tauri-apps/api/event";

const config = reactive<DesktopLyricSettings>({...DEFAULT_DESKTOP_LYRIC})

// 启动单 RAF 循环：子组件 LyricLine 通过 useLineTick 注册更新回调
useLineTickProvider()

const {track, lyric, playing, primaryIndex} = useNowPlayingSync({
  pickIndex: pickPrimaryIndex,
  logTag: 'desktop-lyric',
})

const {isHovered} = useHoverState()

const placeholder = (key: string, text: string): DisplayItem[] => [
  {
    key,
    index: -1,
    line: makePlaceholderLine(text),
    align: config.align === 'justify' ? 'center' : config.align,
    isPlaceholder: true,
  },
]

const artistsText = computed<string>(() => getArtistsText(track.value))

const displayItems = computed<DisplayItem[]>(() => {
  const lines = lyric.value
  const cur = track.value
  if (!cur) return placeholder('ph-idle', 'XMusic，听你想听')
  if (lines.length === 0) return placeholder('ph-inst', '暂无歌词')
  const primary = primaryIndex.value
  if (primary < 0) {
    return placeholder(`ph-title-${cur.id ?? cur.name}`, cur.name)
  }
  const items: DisplayItem[] = [
    {
      key: `m-${primary}`,
      index: primary,
      line: lines[primary],
      align: resolveAlign(primary, config.align),
    },
  ]
  const current = lines[primary]
  if (config.showTranslation && current.translatedLyric) {
    items.push({
      key: `t-${primary}`,
      index: primary,
      line: makePlaceholderLine(current.translatedLyric),
      align: resolveAlign(primary, config.align),
      isPlaceholder: true,
      isNext: true,
    })
    return items
  }
  if (config.doubleLine) {
    const nextIdx = primary + 1
    if (nextIdx < lines.length) {
      items.push({
        key: `m-${nextIdx}`,
        index: nextIdx,
        line: lines[nextIdx],
        align: resolveAlign(nextIdx, config.align),
        isNext: true,
      })
    }
  }
  return items
})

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

const onHeaderAction = async (
    action:
        | 'focus-main'
        | 'prev'
        | 'next'
        | 'toggle-play'
        | 'open-settings'
        | 'toggle-locked'
        | 'close',
): Promise<void> => {
  switch (action) {
    case 'focus-main':
      const mainWindow = await WebviewWindow.getByLabel('main')
        if (mainWindow) {
        await mainWindow.unminimize()
        await mainWindow.show()
        await mainWindow.setFocus()
      }
      break
     case 'prev':
      await emit('player:prev')
      break

    case 'next':
      await emit('player:next')
      break

    case 'toggle-play':
      await emit('player:toggle')
      break

    case 'open-settings':
      await emit('window:open-settings')
      break

    case 'toggle-locked':
      config.locked = !config.locked
      localStorage.setItem('desktop-lyric-settings', JSON.stringify(config))
      await setMouseIgnore(config.locked)
      break

    case 'close':
      await emit('window:close_desktop_lyric')
      break
  }
}

const setMouseIgnore = async (ignore: boolean): Promise<void> => {
  try {
    await invoke('set_desktop_lyric_mouse_ignore', {ignore})
  } catch (error) {
    console.error('Failed to set mouse ignore:', error)
  }
}

// 鼠标进入锁定按钮
const onLockBtnEnter = (): void => {
  if (config.locked) {
    setMouseIgnore(false)
  }
}

// 鼠标离开锁定按钮
const onLockBtnLeave = (): void => {
  if (config.locked) {
    setMouseIgnore(true)
  }
}
</script>

<template>
  <div
      class="root"
      :class="{ hovered: isHovered, locked: config.locked }"
      :style="{
        ...rootStyle,
        '-webkit-app-region': config.locked ? 'no-drag' : 'drag'
      }"
      @contextmenu.prevent
      @dblclick.prevent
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
        <button
            class="header-btn logo-btn"
            :title="track?.name ?? '回到主窗口'"
            @click="onHeaderAction('focus-main')"
        >
          <Logo/>
        </button>
        <div class="song-info">
          <div class="song-title">{{ track?.name ?? 'XMusic Desktop Lyric' }}</div>
          <div v-if="track" class="song-artist">{{ artistsText || '未知艺术家' }}</div>
        </div>
      </div>
      <div class="header-section header-center">
        <button class="header-btn" title="上一曲" @click="onHeaderAction('prev')">
          <SvgIcon name="SkipPrev"/>
        </button>
        <button
            class="header-btn"
            :title="playing ? '暂停' : '播放'"
            @click="onHeaderAction('toggle-play')"
        >
          <SvgIcon :name="playing ? 'Pause' : 'Play'"/>
        </button>
        <button class="header-btn" title="下一曲" @click="onHeaderAction('next')">
          <SvgIcon name="SkipNext"/>
        </button>
      </div>
      <div class="header-section header-right">
        <button
            class="header-btn"
            title="主窗口"
            @click="onHeaderAction('open-settings')"
        >
          <SvgIcon name="Settings"/>
        </button>
        <button
            class="header-btn lock-btn"
            :title="config.locked ? '解锁窗口' : '锁定窗口'"
            @click="onHeaderAction('toggle-locked')"
            @mouseenter="onLockBtnEnter"
            @mouseleave="onLockBtnLeave"
        >
          <SvgIcon :name="config.locked ? 'Lock' : 'LockOpen'"/>
        </button>
        <button class="header-btn" title="关闭桌面歌词" @click="onHeaderAction('close')">
          <SvgIcon name="Close"/>
        </button>
      </div>
    </div>
    <component
        :is="config.animation ? TransitionGroup : 'div'"
        tag="div"
        name="dl-line"
        class="stage"
    >
      <LyricLine
          v-for="(item, index) in displayItems"
          :key="item.key"
          :line="item.line"
          :font-size="item.isNext ? Math.round(config.fontSize * 0.8) : config.fontSize"
          :font-weight="config.fontWeight"
          :align="item.align"
          :word-by-word="resolveWordByWord(config, item)"
          :is-next="!!item.isNext"
          :background-mask="config.backgroundMask"
          :style="{
          '--dl-y': getLineTop(index, config.fontSize),
        }"
      />
    </component>
  </div>
</template>

<style scoped lang="scss">
.root {
  height: 100%;
  display: flex;
  flex-direction: column;
  color: var(--dl-played);
  box-sizing: border-box;
  border-radius: 12px;
  background: transparent;
  transition: background-color 0.2s ease;

  &.locked {
    cursor: default;
  }

  &.hovered:not(.locked) {
    background: rgba(0, 0, 0, 0.5);
  }

  .header {
    flex: 0 0 56px;
    display: grid;
    grid-template-columns: 1fr auto 1fr;
    align-items: center;
    gap: 12px;
    height: 56px;
    padding: 0 12px;
    box-sizing: border-box;
    color: #fff;

    .header-btn{
      -webkit-app-region: no-drag;
    }

    .header-btn,
    .song-info {
      opacity: 0;
      transition: opacity 0.2s ease;
    }
  }

  &.hovered:not(.locked) .header-btn,
  &.hovered:not(.locked) .song-info {
    opacity: 1;
  }

  &.locked.hovered .lock-btn {
    opacity: 1;

    :deep(svg) {
      filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.5));
    }
  }

  .persistent-info {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 56px;
    line-height: 56px;
    padding: 0 24px;
    box-sizing: border-box;
    color: #fff;
    pointer-events: none;
    z-index: 1;
    transition: opacity 0.2s ease;

    &.hidden {
      opacity: 0;
    }
  }

  .info-box {
    display: inline-block;
    vertical-align: middle;
    max-width: 100%;
    min-width: 0;
    line-height: 1.2;

    &.has-mask {
      padding: 4px 10px;
      border-radius: 6px;
      background-color: var(--dl-mask, transparent);
    }

    .name,
    .artist {
      max-width: 100%;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      text-shadow: 0 0 4px rgba(0, 0, 0, 0.8);
    }

    .name {
      font-size: 14px;
      font-weight: 500;
    }

    .artist {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.7);
    }
  }

  .header-section {
    display: flex;
    align-items: center;
    gap: 6px;
    min-width: 0;

    &.header-left {
      justify-content: flex-start;
    }

    &.header-center {
      justify-content: center;
    }

    &.header-right {
      justify-content: flex-end;
    }
  }

  .header-btn {
    width: 36px;
    min-width: 36px;
    height: 36px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    padding: 0;
    margin: 0;
    border: 0;
    border-radius: 8px;
    background: transparent;
    color: #fff;
    font: inherit;
    cursor: pointer;
    transition: opacity 0.2s ease,
    background-color 0.15s;
    -webkit-app-region: no-drag;

    :deep(svg),
    :deep(.svg-icon), {
      width: 20px !important;
      height: 20px !important;
      min-width: 20px;
      min-height: 20px;
      flex-shrink: 0;
    }

    &:hover {
      background-color: rgba(255, 255, 255, 0.2);
    }

    &:active {
      background-color: rgba(255, 255, 255, 0.3);
    }

    &.logo-btn :deep(svg) {
      width: 24px;
      height: 24px;
    }

    &.logo-btn :deep(.logo-primary),
    &.logo-btn :deep(.logo-secondary) {
      fill: currentColor;
      transition: fill 0.25s ease,
      fill-opacity 0.25s ease;
    }

    &.logo-btn :deep(.logo-primary) {
      fill-opacity: 0.3;
    }

    &.logo-btn:hover :deep(.logo-primary) {
      fill: #f55e55;
      fill-opacity: 1;
    }

    &.logo-btn:hover :deep(.logo-secondary) {
      fill: #f9bbb8;
    }
  }

  .song-info {
    flex: 1 1 auto;
    min-width: 0;
    display: flex;
    flex-direction: column;
    justify-content: center;
    line-height: 1.3;
    overflow: hidden;

    .song-title {
      font-size: 13px;
      font-weight: 500;
      color: #fff;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .song-artist {
      font-size: 11px;
      margin-top: 2px;
      color: rgba(255, 255, 255, 0.7);
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }

  .stage {
    flex: 1 1 0;
    min-height: 0;
    width: 100%;
    position: relative;
    pointer-events: none;
  }
}

.dl-line-enter-from {
  opacity: 0;
  transform: translate3d(0, var(--dl-y, 0px), 0) translateY(100%);
}

.dl-line-leave-to {
  opacity: 0;
  transform: translate3d(0, var(--dl-y, 0px), 0) translateY(-100%);
}
</style>