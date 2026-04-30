<script setup lang="ts">
import { getGreeting } from '@/utils/time'
import { useAuthStore } from '@/stores'
import { inTauri } from '@/utils/env'

const authStore = useAuthStore()

const greetings = computed(() => {
  const greeting = getGreeting()
  const name = authStore.isLogin ? authStore.userInfo.nickname : ''
  return name ? `${greeting}，${name}` : greeting
})
</script>

<template>
  <div class="home">
    <div class="welcome">
      <n-h1>{{ greetings }}</n-h1>
      <n-text depth="3">由此开启好心情 ~</n-text>
      <n-text depth="3">{{inTauri}}</n-text>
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
}
</style>
