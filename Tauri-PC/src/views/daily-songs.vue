<!-- 每日推荐 -->
<template>
  <div class="daily-songs">
    <div class="title">
      <n-text class="name">每日推荐</n-text>
      <div class="tip">
        <n-text depth="3">
          根据你的音乐口味 · 每日 6:00 更新
        </n-text>
      </div>
      <n-flex class="menu">
        <n-button
          :focusable="false"
          type="primary"
          size="large"
          strong
          secondary
          round
          @click="playAll"
        >
          <template #icon>
            <SvgIcon name="Play" />
          </template>
          播放全部
        </n-button>
      </n-flex>
    </div>
    <!-- 列表 -->
    <SongList
      :data="dataStore.dailySongsData.list"
      :loading="true"
      height="auto"
      is-daily-recommend
      disabled-sort
    />
  </div>
</template>

<script setup lang="ts">
import SongList from '@/components/list/SongList.vue'
import SvgIcon from '@/components/global/SvgIcon.vue'
import { useDataStore } from '@/stores'
import { useAudioManager } from '@/service/audio-player/AudioManager'

const dataStore = useDataStore()
const { replacePlaylist } = useAudioManager()

const playAll = () => {
  const list = dataStore.dailySongsData.list
  if (list.length > 0) {
    replacePlaylist(list, 0)
  }
}

onActivated(() => {
  dataStore.loadDailySongsData()
})

onMounted(() => {
  dataStore.loadDailySongsData()
})
</script>

<style lang="scss" scoped>
.daily-songs {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;

  .title {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    height: 260px;
    margin-bottom: 20px;

    .name {
      font-size: 48px;
      font-weight: bold;
      animation: fade-spacing 1s cubic-bezier(0.4, 0, 0.2, 1) forwards;
    }

    .tip {
      font-size: 15px;
      margin-top: 8px;
      opacity: 0;
      animation: fade-down 0.5s cubic-bezier(0.4, 0, 0.2, 1) forwards;
      animation-delay: 0.5s;
    }

    .menu {
      margin-top: 28px;
    }
  }
}
</style>
