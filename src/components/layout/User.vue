<script setup lang="ts">
import { ref } from 'vue'
import SvgIcon from '@/components/global/SvgIcon.vue'
import { useAuthStore } from '@/stores'
import { openLogin } from '@/utils/modal'

const authStore = useAuthStore()

const userMenuShow = ref(false)

const openMenu = () => {
  openLogin(false)
}

const handleLogout = async () => {
  await authStore.resetStore()
  window.location.replace('/')
}
</script>

<template>
  <div class="user-auth-container">
    <div v-if="authStore.isLogin">
      <n-popover
        :show="userMenuShow"
        style="padding: 12px; max-width: 240px"
        trigger="manual"
        @clickoutside="userMenuShow = false"
      >
        <template #trigger>
          <div
            class="user"
            :style="{ pointerEvents: userMenuShow ? 'none' : 'auto' }"
            @click="userMenuShow = !userMenuShow"
          >
            <div class="avatar">
              <n-avatar
                v-if="authStore.isLogin"
                :src="authStore.userInfo.avatarUrl"
                fallback-src="/img/avatar.jpg?asset"
                round
              />
              <n-avatar v-else round>
                <SvgIcon name="Person" size="26" />
              </n-avatar>
            </div>
            <n-flex :wrap="false" class="user-data" size="small">
              <n-text class="name text-hidden">
                {{
                  authStore.isLogin ? authStore.userInfo.nickname || '未知用户' : '未登录'
                }}
              </n-text>
              <SvgIcon :class="['down', { open: userMenuShow }]" name="DropDown" />
            </n-flex>
          </div>
        </template>
        <div class="user-menu" @click="userMenuShow = false">
          <n-button
            :focusable="false"
            class="logout"
            strong
            secondary
            round
            @click="handleLogout"
          >
            <template #icon>
              <SvgIcon name="Power" />
            </template>
            退出登录
          </n-button>
        </div>
      </n-popover>
    </div>
    <n-button v-else @click="openMenu" :focusable="false" strong secondary round block>
      登录或注册
    </n-button>
  </div>
</template>

<style lang="scss" scoped>
.user-auth-container {
  height: 40px; /* 匹配按钮/用户信息区域的高度 */
  display: flex;
  align-items: center;
  width: 100%; /* 保证按钮占满宽度 */
  .user {
    display: flex;
    align-items: center;
    height: 34px;
    border-radius: 25px;
    background-color: rgba(var(--primary), 0.08);
    transition: background-color 0.3s;
    cursor: pointer;

    .avatar {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 38px;
      height: 38px;
      min-width: 38px;
      border-radius: 50%;
      border: 2px solid rgba(var(--primary), 0.28);

      .n-avatar {
        width: 100%;
        height: 100%;
      }
    }

    .user-data {
      display: flex;
      align-items: center;
      padding-left: 8px;
      max-width: 200px;

      .down {
        font-size: 26px;
        margin-right: 4px;
        transition: transform 0.3s;

        &.open {
          transform: rotate(180deg);
        }
      }
    }

    &:hover {
      background-color: rgba(var(--primary), 0.28);
    }

    &:active {
      background-color: rgba(var(--primary), 0.12);
    }
  }
}
</style>
