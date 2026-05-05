<script setup lang="ts">
import { usePlayStore, useSettingStore } from '@/stores'

const props = defineProps<{
  /** 数据居中 */
  center?: boolean
  /** 少量数据模式 */
  light?: boolean
}>()

const playStore = usePlayStore()
const settingStore = useSettingStore()

// 左侧外边距
const leftMargin = computed(() => {
  if (props.center || !props.light) return '0'
  return '50px'
})
</script>

<template>
  <div
    :class="['player-data', settingStore.playerType, { center, light }]"
    :style="{ marginLeft: leftMargin }"
  >
    <div class="name">
      <n-text class="name-text text-hidden">
        {{ playStore.playSong.name || '未知曲目' }}
      </n-text>
    </div>
    <n-flex :align="center ? 'center' : undefined" size="small" vertical>
      <!--歌手-->
      <div class="artists">
        <SvgIcon :depth="3" name="Artist" size="20" />
        <n-text
          v-for="(item, index) in playStore.playSong.artists"
          :key="index"
          class="ar-item"
        >
          {{ item.name }}
        </n-text>
      </div>
      <!--专辑-->
      <div class="album">
        <SvgIcon :depth="3" name="Album" size="20" />
        <n-text class="name-text text-hidden">
          {{ playStore.playSong.album.name }}
        </n-text>
      </div>
    </n-flex>
  </div>
</template>

<style scoped lang="scss">
.player-data {
  display: flex;
  flex-direction: column;
  width: 70%;
  max-width: 50vh;
  margin-top: 24px;
  padding: 0 2px;
  .n-icon {
    color: rgb(var(--main-cover-color));
  }
  .name {
    position: relative;
    display: flex;
    align-items: center;
    margin-left: 4px;
    .name-text {
      font-size: 26px;
      font-weight: bold;
    }
  }
  .artists {
    display: flex;
    align-items: center;
    .n-icon {
      margin-right: 4px;
    }
    .ar-item {
      font-size: 16px;
      opacity: 0.7;
      display: inline-flex;
      transition: opacity 0.3s;
      cursor: pointer;
      &::after {
        content: '/';
        margin: 0 4px;
        transition: none;
      }
      &:last-child {
        &::after {
          display: none;
        }
      }
      &:hover {
        opacity: 1;
      }
    }
  }
  .album {
    font-size: 16px;
    display: flex;
    align-items: center;
    .n-icon {
      margin-right: 4px;
    }
    .name-text {
      opacity: 0.7;
      transition: opacity 0.3s;
      line-clamp: 1;
      -webkit-line-clamp: 1;
      cursor: pointer;
      &:hover {
        opacity: 1;
      }
    }
  }
  &.record {
    width: 100%;
    padding: 0 80px 0 24px;
    .name {
      .name-text {
        font-size: 30px;
      }
      .extra-info {
        position: absolute;
        right: -34px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
  }
  &.center {
    align-items: center;
    padding: 0 40px;
    .name {
      text-align: center;
    }
  }
  &.light {
    .name {
      .name-text {
        line-clamp: 1;
        -webkit-line-clamp: 1;
      }
    }
  }
}
</style>
