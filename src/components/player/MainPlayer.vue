<script setup lang="ts">
import {
  usePlayStore,
  useSettingStore,
  useStatusStore,
  useUIStore,
  useUserStore,
} from '@/stores'
import PlayerSlider from '@/components/player/player-components/PlayerSlider.vue'
import { coverLoaded } from '@/utils/helper'
import { openChangeRate } from '@/utils/modal'
import { useAudioPlayer } from '@/composables/useAudioPlayer'
import { useTimeFormat } from '@/composables/useTimeFormat'

const uiStore = useUIStore()
const userStore = useUserStore()
const playStore = usePlayStore()
const statusStore = useStatusStore()
const settingStore = useSettingStore()

const player = useAudioPlayer()

const { timeDisplay, toggleTimeFormat } = useTimeFormat()

const playerRef = ref<HTMLElement | null>(null)

// 是否展示歌词
const isShowLyrics = computed(() => {
  const isHasLrc = playStore.isHasLrc
  return (
    isHasLrc &&
    !playStore.playLoading &&
    settingStore.barLyricShow &&
    playStore.playStatus &&
    playStore.lyricIndex !== -1
  )
})

// 当前实时歌词
const instantLyrics = computed(() => {
  const isYrc = playStore.songLyric.yrcData?.length
  const content = isYrc
    ? playStore.songLyric.yrcData[playStore.lyricIndex]
    : playStore.songLyric.lrcData[playStore.lyricIndex]
  const contentStr = content?.words?.map((v) => v.word).join('') || ''
  return content?.translatedLyric && settingStore.showTran
    ? `${contentStr}（ ${content?.translatedLyric} ）`
    : contentStr || ''
})

const playVolumeIcon = computed(() => {
  const volume = playStore.playVolume
  return volume === 0
    ? 'VolumeOff'
    : volume < 0.4
      ? 'VolumeMute'
      : volume < 0.7
        ? 'VolumeDown'
        : 'VolumeUp'
})
</script>

<template>
  <div
    ref="playerRef"
    :class="[
      'main-player',
      {
        show: playStore.isHasPlayer && uiStore.showPlayBar,
        player: uiStore.showFullPlayer,
      },
    ]"
  >
    <!-- 进度条 -->
    <PlayerSlider />
    <!-- 信息 -->
    <div :class="['play-data', { 'hidden-cover': settingStore.hiddenCovers.player }]">
      <!-- 封面 -->
      <Transition name="fade">
        <div
          v-if="!settingStore.hiddenCovers.player"
          :key="playStore.playSong.cover"
          class="cover"
          @click.stop="uiStore.showFullPlayer = true"
        >
          <n-image
            :src="playStore.songCover"
            :alt="playStore.songCover"
            class="cover-img"
            preview-disabled
            @load="coverLoaded"
          >
            <template #placeholder>
              <div class="cover-loading">
                <img src="/img/song.jpg?asset" class="loading-img" alt="loading-img" />
              </div>
            </template>
          </n-image>
          <!-- 打开播放器 -->
          <SvgIcon name="Expand" :size="30" />
        </div>
      </Transition>
      <!-- 歌曲信息 -->
      <Transition name="left-sm" mode="out-in">
        <div :key="playStore.playSong.id" class="info">
          <div class="data">
            <!-- 名称 -->
            <TextContainer
              :key="playStore.playSong.name"
              :text="playStore.playSong.name"
              :speed="0.2"
              class="name"
              style="cursor: pointer"
              @click.stop="
                settingStore.hiddenCovers.player && (uiStore.showFullPlayer = true)
              "
            />
            <!-- 倍速 -->
            <n-tag
              v-if="playStore.playRate !== 1"
              type="primary"
              size="small"
              round
              @click="openChangeRate"
            >
              {{ playStore.playRate }}
            </n-tag>
            <!-- 喜欢 -->
            <SvgIcon
              :name="
                userStore.isLikeSong(playStore.playSong.id)
                  ? 'Favorite'
                  : 'FavoriteBorder'
              "
              :size="20"
              class="like"
            />
          </div>
          <!-- 更多操作TODO -->
          <div class="lyric-container">
            <Transition name="lyric-slide">
              <!-- 歌词 -->
              <TextContainer
                v-if="isShowLyrics && !!instantLyrics"
                :key="instantLyrics"
                :text="instantLyrics"
                :speed="0.5"
                :delay="500"
                class="lyric"
              />
              <!-- 歌手 -->
              <div v-else class="artists">
                <TextContainer :speed="0.5" class="artists-container">
                  <template v-if="Array.isArray(playStore.playSong.artists)">
                    <n-text
                      v-for="(item, index) in playStore.playSong.artists"
                      :key="index"
                      class="ar-item"
                    >
                      {{ item.name }}
                    </n-text>
                  </template>
                  <n-text v-else class="ar-item">
                    {{ playStore.playSong.artists }}
                  </n-text>
                </TextContainer>
              </div>
            </Transition>
          </div>
        </div>
      </Transition>
    </div>
    <!-- 控制 -->
    <n-flex :size="8" align="center" justify="center" class="play-control">
      <!--上一曲-->
      <div class="play-icon" v-debounce="() => player.prev()">
        <SvgIcon :size="26" name="SkipPrev" />
      </div>
      <!--播放暂停-->
      <n-button
        :loading="playStore.playLoading"
        :focusable="false"
        :keyboard="false"
        class="play-pause"
        type="primary"
        strong
        secondary
        circle
        @click.stop="player.togglePlay()"
      >
        <template #icon>
          <Transition name="fade" mode="out-in">
            <SvgIcon
              :key="playStore.playStatus ? 'Pause' : 'Play'"
              :name="playStore.playStatus ? 'Pause' : 'Play'"
              :size="28"
            />
          </Transition>
        </template>
      </n-button>
      <!--下一曲-->
      <div class="play-icon" v-debounce="() => player.next()">
        <SvgIcon :size="26" name="SkipNext" />
      </div>
    </n-flex>
    <!--功能-->
    <div id="operation">
      <n-flex
        :key="statusStore.isPersonalFmMode ? 'fm' : 'normal'"
        :size="[8, 0]"
        class="play-menu"
        justify="end"
      >
        <!--时间相关-->
        <Transition name="fade" mode="out-in">
          <div class="time" @click="toggleTimeFormat">
            <n-text depth="2">{{ timeDisplay[0] }}</n-text>
            <n-text depth="2">{{ timeDisplay[1] }}</n-text>
          </div>
        </Transition>
        <n-popover :show-arrow="false" :style="{ padding: 0 }">
          <template #trigger>
            <div class="menu-icon" @click.stop="player.toggleMute()">
              <SvgIcon :name="playVolumeIcon" />
            </div>
          </template>
        </n-popover>
      </n-flex>
    </div>
  </div>
</template>

<style scoped lang="scss">
.main-player {
  position: fixed;
  left: 0;
  bottom: -90px;
  height: 80px;
  padding: 0 15px;
  width: 100%;
  background-color: var(--surface-container-hex);
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  transition: bottom 0.3s;
  z-index: 10;
  &.show {
    bottom: 0;
  }
  .player-slider {
    position: absolute;
    width: 100%;
    height: 16px;
    top: -8px;
    left: 0;
    margin: 0;
    --n-rail-height: 3px;
    --n-handle-size: 14px;
  }
  .play-data {
    position: relative;
    display: flex;
    flex-direction: row;
    align-items: center;
    overflow: hidden;
    height: 100%;
    max-width: 640px;
    padding-left: 68px;
    .cover {
      position: absolute;
      display: flex;
      align-items: center;
      justify-content: center;
      left: 0;
      width: 56px;
      height: 56px;
      min-width: 56px;
      border-radius: 8px;
      overflow: hidden;
      margin-right: 12px;
      transition: opacity 0.2s;
      cursor: pointer;
      :deep(img) {
        width: 56px;
        height: 56px;
        opacity: 0;
        transition:
          transform 0.3s,
          opacity 0.3s,
          filter 0.3s;
      }
      .n-icon {
        position: absolute;
        color: #eee;
        opacity: 0;
        transform: scale(0.6);
        transition:
          opacity 0.3s,
          transform 0.3s;
      }
      &:hover {
        :deep(img) {
          transform: scale(1.2);
          filter: brightness(0.6) blur(2px);
        }
        .n-icon {
          opacity: 1;
          transform: scale(1);
        }
      }
      &:active {
        .n-icon {
          transform: scale(1.2);
        }
      }
    }
    .info {
      display: flex;
      flex-direction: column;
      flex: 1;
      min-width: 0;
      .data {
        display: flex;
        align-items: center;
        .name {
          font-weight: bold;
          font-size: 16px;
          flex: 0 1 auto;
          width: auto;
          min-width: 0;
          transition: color 0.3s;
        }
        .n-tag {
          margin-left: 8px;
          flex-shrink: 0;
        }
        .like {
          color: var(--primary-hex);
          margin-left: 8px;
          transition: transform 0.3s;
          cursor: pointer;
          flex-shrink: 0;
          &:hover {
            transform: scale(1.15);
          }
          &:active {
            transform: scale(1);
          }
        }
        .more {
          margin-left: 8px;
          cursor: pointer;
          flex-shrink: 0;
        }
      }
      .lyric-container {
        position: relative;
        height: 22px;
        margin-top: 2px;
        overflow: hidden;
        .lyric,
        .artists {
          margin-top: 0;
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          display: flex;
          align-items: center;
        }
      }
      .artists {
        width: 100%;
        overflow: hidden;

        .artists-container {
          .ar-item {
            display: inline-flex;
            transition: color 0.3s;
            cursor: pointer;
            white-space: nowrap;

            &::after {
              content: '/';
              margin: 0 6px;
              opacity: 0.6;
              transition: none;
            }
            &:last-child {
              &::after {
                display: none;
              }
            }
            &:hover {
              color: var(--primary-hex);
              &::after {
                color: var(--n-close-icon-color);
              }
            }
          }
        }
      }
    }
    &.hidden-cover {
      padding-left: 0;
    }
  }
  .play-control {
    margin: 0 60px;
    .play-pause {
      --n-width: 44px;
      --n-height: 44px;
      margin: 0 4px;
      transition:
        background-color 0.3s,
        transform 0.3s;
      .n-icon {
        transition: opacity 0.1s ease-in-out;
      }
      &:hover {
        transform: scale(1.1);
      }
      &:active {
        transform: scale(1);
      }
    }
    .play-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 38px;
      height: 38px;
      border-radius: 50%;
      will-change: transform;
      transition:
        background-color 0.3s,
        transform 0.3s;
      cursor: pointer;
      margin: 0 2px;
      .n-icon {
        color: var(--primary-hex);
      }
      &:hover {
        transform: scale(1.1);
        background-color: rgba(var(--primary), 0.16);
      }
      &:active {
        transform: scale(1);
      }
    }
  }
  .play-menu {
    margin-left: auto;
    max-width: 640px;
    .time-container {
      margin-right: 8px;
      .n-tag {
        justify-content: center;
        font-size: 12px;
      }
    }
    .time {
      cursor: pointer;
      display: flex;
      align-items: center;
      font-size: 12px;
      .n-text {
        color: var(--primary-hex);
        opacity: 0.8;
        &:nth-of-type(1) {
          &::after {
            content: '/';
            margin: 0 4px;
          }
        }
      }
      &:hover {
        text-decoration: underline;
        text-decoration-color: var(--primary-hex);
      }
    }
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
  }
}
</style>
