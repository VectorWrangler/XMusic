<script setup lang="ts">
import { useDataStore, usePlayStore, useUIStore } from '@/stores'
import { toLikeSong } from '@/utils/like'
import { showMessage } from '@/utils/appEvents'
import { formatCommentCount } from '@/utils/format'
import { useAudioManager } from '@/service/audio-player/AudioManager'
import { useTimeFormat } from '@/composables/useTimeFormat'

const uiStore = useUIStore()
const playStore = usePlayStore()
const dataStore = useDataStore()

const { togglePlay, prev, next } = useAudioManager()

const { timeDisplay, toggleTimeFormat } = useTimeFormat()
</script>

<template>
  <div class="player-control">
    <Transition name="fade" mode="out-in">
      <div v-show="uiStore.playerMetaShow" class="control-content" @click.stop>
        <n-flex class="left" align="center">
          <!--收起-->
          <div class="menu-icon" @click.stop="uiStore.showFullPlayer = false">
            <SvgIcon name="Down" />
          </div>
          <div class="menu-icon" @click="toLikeSong(playStore.playSong)">
            <SvgIcon
              :name="
                dataStore.isLikeSong(playStore.playSong.id)
                  ? 'Favorite'
                  : 'FavoriteBorder'
              "
            />
          </div>
          <!-- 添加到歌单 -->
          <div class="menu-icon" @click.stop="showMessage('info', '开发中')">
            <SvgIcon name="AddList" />
          </div>
          <!-- 下载 -->
          <div
            class="menu-icon"
            v-if="!playStore.playSong.path"
            @click.stop="showMessage('info', '开发中')"
          >
            <SvgIcon name="Download" />
          </div>
          <!-- 显示评论 -->
          <n-badge :value="formatCommentCount(1)">
            <div class="menu-icon" @click.stop="showMessage('info', '开发中')">
              <SvgIcon name="Message" />
            </div>
          </n-badge>
        </n-flex>
        <div class="center">
          <div class="btn">
            <!-- 上一曲 -->
            <div class="btn-icon" v-debounce="() => prev()">
              <SvgIcon :size="26" name="SkipPrev" />
            </div>
            <n-button
              :loading="playStore.playLoading"
              :focusable="false"
              :keyboard="false"
              class="play-pause"
              type="primary"
              strong
              secondary
              circle
              @click.stop="togglePlay()"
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
            <div class="btn-icon" v-debounce="() => next()">
              <SvgIcon :size="26" name="SkipNext" />
            </div>
          </div>
          <!--进度条-->
          <div class="slider">
            <span @click="toggleTimeFormat">{{ timeDisplay[0] }}</span>
            <PlayerSlider :show-tooltip="false" />
            <span @click="toggleTimeFormat">{{ timeDisplay[1] }}</span>
          </div>
        </div>
        <!--右侧功能区-->
        <n-flex class="right" align="center" justify="end">
          <PlayerRightMenu />
        </n-flex>
      </div>
    </Transition>
  </div>
</template>

<style scoped lang="scss">
.player-control {
  position: absolute;
  bottom: 0;
  width: 100%;
  height: 80px;
  overflow: hidden;
  .control-content {
    width: 100%;
    height: 100%;
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    align-items: center;
  }
  .left,
  .right {
    opacity: 1;
    height: 100%;
    padding: 20px 20px;
    transition: opacity 0.3s;
    :deep(.menu-icon) {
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
        font-size: 24px;
        color: rgb(var(--main-cover-color));
      }
      &:hover {
        transform: scale(1.1);
        background-color: rgba(var(--main-cover-color), 0.14);
      }
      &:active {
        transform: scale(1);
      }
    }
    :deep(.n-badge-sup) {
      background-color: rgba(var(--main-cover-color), 0.14);
      .n-base-slot-machine {
        color: rgb(var(--main-cover-color));
      }
    }
    :deep(.right-menu) {
      .n-badge-sup {
        background-color: rgba(var(--main-cover-color), 0.14);
        .n-base-slot-machine {
          color: rgb(var(--main-cover-color));
        }
      }
    }
  }
  .center {
    height: 100%;
    max-height: 80px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    .btn {
      display: flex;
      flex-direction: row;
      align-items: center;
      .btn-icon {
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
        margin: 0 4px;
        .n-icon {
          color: rgb(var(--main-cover-color));
        }
        &:hover {
          transform: scale(1.1);
          background-color: rgba(var(--main-cover-color), 0.14);
        }
        &:active {
          transform: scale(1);
        }
      }
      .play-pause {
        --n-width: 44px;
        --n-height: 44px;
        --n-color: rgba(var(--main-cover-color), 0.14);
        --n-color-hover: rgba(var(--main-cover-color), 0.2);
        --n-color-focus: rgba(var(--main-cover-color), 0.2);
        --n-color-pressed: rgba(var(--main-cover-color), 0.12);
        margin: 0 12px;
        transition:
          background-color 0.3s,
          transform 0.3s;
        .n-icon {
          color: rgb(var(--main-cover-color));
          transition: opacity 0.1s ease-in-out;
        }
        :deep(.n-base-loading) {
          color: rgb(var(--main-cover-color));
        }
        &:hover {
          transform: scale(1.1);
        }
        &:active {
          transform: scale(1);
        }
      }
    }
    .slider {
      display: flex;
      flex-direction: row;
      align-items: center;
      width: 100%;
      max-width: 480px;
      font-size: 12px;
      position: relative;
      .n-slider {
        margin: 6px 8px;
        --n-handle-size: 12px;
        --n-rail-height: 4px;
      }
      span {
        opacity: 0.6;
        cursor: pointer;
      }
    }
  }
  &:hover {
    .left,
    .right {
      opacity: 1;
    }
  }
}
</style>
