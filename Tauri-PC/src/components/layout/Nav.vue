<script setup lang="ts">
import router from '@/router'
import { NLayoutHeader, NFlex, NButton, NDivider } from 'naive-ui'
import type { Window } from '@tauri-apps/api/window'
import SvgIcon from '../global/SvgIcon.vue'
import SearchInp from '../search/SearchInp.vue'
import User from './User.vue'
import { inTauri } from '@/utils/env'
import { useSettingStore } from '@/stores'
import { openCloseAppConfirm } from '@/utils/modal'

const settingStore = useSettingStore()

let appWindow: Window | null = null

// 检查窗口是否已加载完毕
const isWindowReady = ref(false)

if (inTauri) {
  import('@tauri-apps/api/window').then(({ Window }) => {
    appWindow = Window.getCurrent()
    isWindowReady.value = true
    updateMaxState()
  })
}

// 窗口最小化
const min = async () => {
  if (!inTauri || !appWindow) return
  await appWindow.minimize()
}

// 是否已最大化
const isMax = ref(false)

// 更新最大化状态
const updateMaxState = async () => {
  if (!inTauri || !appWindow) return
  isMax.value = await appWindow.isMaximized()
}

// 切换窗口最大化/还原状态
const toggleWindowMaximize = async () => {
  if (!inTauri || !appWindow) return
  await appWindow.toggleMaximize()
  isMax.value = await appWindow.isMaximized()
}

/** 执行关闭/隐藏动作 */
const hideOrCloseAction = async (method: 'exit' | 'hide') => {
  if (!inTauri || !appWindow) return
  if (method === 'hide') {
    await appWindow.hide()
  } else {
    await appWindow.close()
  }
}

const close = () => {
  if (!inTauri || !appWindow) return
  // 如果设置了不再提示，直接按偏好执行
  if (!settingStore.showCloseAppTip) {
    hideOrCloseAction(settingStore.closeAppMethod)
    return
  }
  // 弹出确认弹窗
  openCloseAppConfirm(
    () => hideOrCloseAction('exit'),
    () => hideOrCloseAction('hide'),
  )
}

onMounted(() => {
  if (!inTauri || !appWindow) return
  // 先获取一次初始状态
  updateMaxState()
})
</script>

<template>
  <n-layout-header class="nav" data-tauri-drag-region>
    <!-- 页面导航 -->
    <n-flex class="page-control">
      <n-button
        data-tauri-no-drag-region
        :focusable="false"
        tertiary
        circle
        @click="router.go(-1)"
      >
        <template #icon>
          <SvgIcon name="NavigateBefore" :size="26" />
        </template>
      </n-button>
      <n-button
        data-tauri-no-drag-region
        :focusable="false"
        tertiary
        circle
        @click="router.go(1)"
      >
        <template #icon>
          <SvgIcon name="NavigateNext" :size="26" />
        </template>
      </n-button>
      <!-- 搜索框 -->
      <SearchInp data-tauri-no-drag-region />
    </n-flex>
    <div data-tauri-drag-region style="flex: 1; height: 100%" />
    <div class="nav-right">
      <!-- 主内容 -->
      <n-flex :wrap="false" justify="end" class="nav-main">
        <n-button
          data-tauri-no-drag-region
          :focusable="false"
          quaternary
          circle
          @click="router.push('chat')"
        >
          <template #icon>
            <SvgIcon name="AI" :size="20" />
          </template>
        </n-button>
        <n-button
          data-tauri-no-drag-region
          :focusable="false"
          quaternary
          circle
          @click="router.push('theme')"
        >
          <template #icon>
            <SvgIcon name="Theme" :size="20" />
          </template>
        </n-button>
        <n-flex data-tauri-no-drag-region style="text-align: center" vertical>
          <User />
        </n-flex>
      </n-flex>

      <!-- 客户端控制 - 右上角按钮组 -->
      <n-flex v-if="inTauri" align="center" class="window-controls">
        <n-divider class="divider" vertical />

        <!-- 最小化 -->
        <n-button
          :disabled="inTauri && !isWindowReady"
          data-tauri-no-drag-region
          :focusable="false"
          tertiary
          circle
          @click="min"
          title="最小化"
          class="window-control-btn"
        >
          <template #icon>
            <SvgIcon name="WindowMinimize" :size="18" />
          </template>
        </n-button>

        <!-- 最大化/还原 -->
        <n-button
          :disabled="inTauri && !isWindowReady"
          data-tauri-no-drag-region
          :focusable="false"
          tertiary
          circle
          @click="toggleWindowMaximize"
          :title="isMax ? '还原' : '最大化'"
          class="window-control-btn"
        >
          <template #icon>
            <SvgIcon :name="isMax ? 'WindowRestore' : 'WindowMaximize'" :size="14" />
          </template>
        </n-button>

        <!-- 关闭按钮 - 保留红色效果 -->
        <n-button
          :disabled="inTauri && !isWindowReady"
          data-tauri-no-drag-region
          :focusable="false"
          tertiary
          circle
          @click="close"
          title="关闭"
          class="window-control-btn close-btn"
        >
          <template #icon>
            <SvgIcon name="WindowClose" :size="18" />
          </template>
        </n-button>
      </n-flex>
    </div>

  </n-layout-header>
</template>

<style lang="scss" scoped>
.nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
  padding: 0 1rem;
  background-color: transparent;

  .n-button {
    width: 40px;
    height: 40px;
  }

  .nav-right {
    display: flex;
    flex-direction: row;
  }

  .nav-main {
    position: relative;
    flex: 1;
    align-items: center;
    height: 100%;
    margin-left: 12px;
  }

  // 窗口控制区域
  .window-controls {
    //gap: 4px;
    margin-left: 12px;
    height: 100%;
    transition: all 0.2s ease-in-out;

    .divider {
      margin: 0 4px 0 8px;
      height: 30px;
    }

    .window-control-btn {
      // 关闭按钮特殊效果
      &.close-btn {
        &:hover {
          background-color: #e81123;
          color: white;

          :deep(.n-icon) {
            color: white;
          }
        }

        &:active {
          background-color: #8a0a15;
        }
      }
    }
  }
}
</style>
