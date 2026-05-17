<script setup lang="tsx">
import { getGreeting } from '@/utils/time'
import { useAuthStore, useDataStore } from '@/stores'
import { inTauri } from '@/utils/env'
import PlaylistCard from '@/components/card/PlaylistCard.vue'
import SvgIcon from '@/components/global/SvgIcon.vue'
import router from '@/router'
import { appEvents, showMessage } from '@/utils/appEvents'

const authStore = useAuthStore()
const dataStore = useDataStore()

const greetings = computed(() => {
  const greeting = getGreeting()
  const name = authStore.isLogin ? authStore.userInfo.nickname : ''
  return name ? `${greeting}，${name}` : greeting
})

const dailySongsTitle = computed(() => {
  return (
    <div class="date">
      <div class="date-icon">
        <SvgIcon name="Calendar-Empty" size={30} depth={2} />
        <NText>{new Date().getDate()}</NText>
      </div>
      <NText class="name text-hidden">每日推荐</NText>
    </div>
  )
})
</script>

<template>
  <div class="home">
    <div class="welcome">
      <n-h1>{{ greetings }}</n-h1>
      <n-text depth="3">由此开启好心情 ~</n-text>
      <n-text depth="3">{{ inTauri }}</n-text>
    </div>
    <div v-if="authStore.isLogin" class="main-rec">
      <div class="main-rec-grid">
        <n-flex :size="20" class="rec-list" justify="space-between" vertical>
          <!--每日推荐-->
          <PlaylistCard
            :data="dataStore.dailySongsData.list"
            :title="dailySongsTitle"
            :height="90"
            description="根据你的音乐口味 · 每日更新"
            size="small"
            @click="showMessage('info', '开发中')"
          />
          <!--我喜欢的音乐-->
          <PlaylistCard
            :data="dataStore.likeSongsList.data"
            :height="90"
            title="我喜欢的音乐"
            description="发现你独特的音乐品味"
            size="small"
            @click="showMessage('info', '开发中')"
          />
        </n-flex>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.home {
  width: 100%;
  max-width: 1500px;
  margin: 0 auto;
  .welcome {
    margin-top: 8px;
    margin-bottom: 20px;
    .n-h1 {
      margin: 0;
      font-weight: bold;
    }
  }
  .main-rec {
    .main-rec-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 20px;
    }
    .date {
      display: flex;
      align-items: center;
      margin-bottom: 4px;
      .date-icon {
        position: relative;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 4px;
        .n-text {
          position: absolute;
          font-size: 12px;
          color: var(--primary-hex);
          line-height: normal;
          margin-top: 4px;
          transform: scale(0.8);
        }
      }
      .name {
        font-size: 18px;
        font-weight: bold;
      }
    }
  }
}
</style>
