<script setup lang="ts">
import { useAudioManager } from '@/service/audio-player/AudioManager'
import { usePlayStore, useStatusStore, useUIStore } from '@/stores'
import { LoopModeIcon } from '@/enum'
import { inTauri } from '@/utils/env'

const uiStore = useUIStore()
const playStore = usePlayStore()
const statusStore = useStatusStore()

const { toggleMute, setVolume, changeLoopMode } = useAudioManager()

const loopModeIcon = computed(() => {
  const mode = playStore.loopMode
  switch (mode) {
    case 'shuffle':
      return LoopModeIcon.Shuffle
    case 'listLoop':
      return LoopModeIcon.ListLoop
    case 'singleLoop':
      return LoopModeIcon.SingleLoop
    default:
      return LoopModeIcon.ListLoop
  }
})

if (inTauri) {
  watch(
    () => statusStore.showLyricSyncWindow,
    async (show) => {
      try {
        const { invoke } = await import('@tauri-apps/api/core')
        if (show) {
          await invoke('open_lyrics_sync_test_window')
        } else {
          await invoke('close_lyrics_sync_test_window')
        }
      } catch (e) {
        console.error('桌面歌词操作失败', e)
      }
    },
    { immediate: true, flush: 'post' },
  )
}
</script>

<template>
  <n-flex :size="8" align="center" class="right-menu">
    <!-- 桌面歌词 -->
    <n-badge
      v-if="inTauri"
      value="ON"
      :show="statusStore.showLyricSyncWindow"
      class="hidden"
      v-dev-only
    >
      <div class="menu-icon hidden" @click.stop="statusStore.toggleDesktopLyric()">
        <SvgIcon name="DesktopLyric" :depth="statusStore.showLyricSyncWindow ? 1 : 3" />
      </div>
    </n-badge>
    <!-- 桌面歌词 -->
    <n-badge
      v-if="inTauri"
      value="ON"
      :show="statusStore.showLyricSyncWindow"
      class="hidden"
    >
      <div class="menu-icon hidden" @click.stop="statusStore.toggleDesktopLyric()">
        <SvgIcon name="DesktopLyric" :depth="statusStore.showLyricSyncWindow ? 1 : 3" />
      </div>
    </n-badge>
    <!-- 音量 -->
    <n-popover :show-arrow="false" :style="{ padding: 0 }">
      <template #trigger>
        <div class="menu-icon hidden" @click.stop="toggleMute" @wheel="setVolume">
          <SvgIcon :name="playStore.playVolumeIcon" />
        </div>
      </template>
      <div class="volume-change" @wheel="setVolume">
        <n-slider
          v-model:value="playStore.playVolume"
          :tooltip="false"
          :min="0"
          :max="1"
          :step="0.01"
          vertical
          @update:value="(val: number) => setVolume(val)"
        />
        <n-text class="slider-num hidden">{{ playStore.playVolumePercent }}%</n-text>
      </div>
    </n-popover>

    <!--循环模式切换-->
    <div class="menu-icon" @click.stop="changeLoopMode">
      <SvgIcon :name="loopModeIcon" />
    </div>

    <!-- 播放列表 -->
    <n-badge
      :value="playStore.playList?.length ?? 0"
      :show="playStore.playList?.length !== 0"
      :max="9999"
      :style="{ marginRight: '12px' }"
    >
      <div class="menu-icon" @click.stop="uiStore.showPlaylist = !uiStore.showPlaylist">
        <SvgIcon name="PlayList" />
      </div>
    </n-badge>
  </n-flex>
</template>

<style scoped lang="scss">
.right-menu {
  .menu-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 8px;
    border-radius: 8px;
    transition:
      background-color 0.3s,
      transform 0.3s;
    cursor: pointer;
    .n-icon {
      font-size: 22px;
      color: var(--primary-hex);
    }
    &:hover {
      transform: scale(1.1);
      background-color: rgba(var(--primary), 0.28);
    }
    &:active {
      transform: scale(1);
    }
  }
  :deep(.n-badge-sup) {
    background-color: rgba(var(--primary), 0.28);
    backdrop-filter: blur(20px);
    // font-size: 10px;
    .n-base-slot-machine {
      color: var(--primary-hex);
    }
  }
  .quality-tag {
    height: 26px;
    padding: 0 8px;
    border-radius: 8px;
    cursor: pointer;
  }
}
.quality-title {
  .title {
    font-size: 14px;
    line-height: normal;
  }
  .tip {
    font-size: 12px;
    opacity: 0.6;
  }
}
.volume-change {
  padding: 12px;
  display: flex;
  flex-direction: column;
  height: 180px;
  width: 58px;
  align-items: center;
  .slider-num {
    margin-top: 8px;
    font-size: 13px;
    white-space: nowrap;
  }
}
</style>
