<script setup lang="ts">
import router from '@/router'
import { NScrollbar, NText } from 'naive-ui'
import Menu from './Menu.vue'
import { useUIStore } from '@/stores'
import Logo from '@/components/layout/Logo.vue'

const uiStore = useUIStore()
</script>
<template>
  <!-- Logo -->
  <div class="sider-all">
    <div
      :class="['logo', { collapsed: uiStore.menuCollapsed }]"
      data-tauri-drag-region
      @click="router.push('/')"
    >
      <Logo />
      <n-text>XMusic</n-text>
    </div>
    <n-scrollbar
      :style="{
        maxHeight: '100vh',
      }"
    >
      <Menu />
    </n-scrollbar>
  </div>
</template>
<style lang="scss" scoped>
.sider-all {
  display: flex;
  flex-direction: column;
  .logo {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 70px;
    padding: 0 1rem;
    transition: transform 0.3s;
    cursor: pointer;
    .n-text {
      width: 90px;
      font-size: 22px;
      font-family: 'logo', serif;
      margin-left: 8px;
      margin-top: 2px;
      line-height: 40px;
      overflow: hidden;
      transition:
        width 0.3s,
        opacity 0.3s,
        margin 0.3s;
    }
    &.collapsed {
      .n-text {
        width: 0;
        opacity: 0;
        margin-left: 0;
      }
    }
    &:hover {
      transform: scale(1.05);
    }
    &:active {
      transform: scale(1);
    }
  }
}
</style>
