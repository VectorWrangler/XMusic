// stores/auth/index.ts
import { defineStore } from 'pinia'
import { LocalforageKeys, SetupStoreId } from '@/enum'
import { fetchGetUserInfo, fetchLogin } from '@/service/api/auth'
import { clearAuthStorage } from '@/stores/auth/shared'
import localforage from 'localforage'

export const useAuthStore = defineStore(
  SetupStoreId.Auth,
  () => {
    const accessToken = ref('')

    const userInfo: Api.Auth.UserInfo = reactive({
      userId: '',
      userName: '',
      nickname: '',
      roles: [],
    })

    const isLogin = computed(() => Boolean(accessToken.value))

    async function resetStore() {
      await clearAuthStorage()
      // 清除数据 store 中的用户数据
      const { useDataStore } = await import('@/stores/data')
      await useDataStore().clearUserData()
      // 手动重置状态
      accessToken.value = ''
      Object.assign(userInfo, {
        userId: '',
        userName: '',
        nickname: '',
        roles: [],
      })
    }

    async function login(identifier: string, password: string, code: string) {
      window.$loadingBar?.start()

      try {
        const { data: loginToken, error } = await fetchLogin(identifier, password, code)
        console.log('Login response:', loginToken)

        if (!error && loginToken) {
          const pass = await loginByToken(loginToken)
          if (pass) {
            window.$loadingBar?.finish()
            return true
          }
        }

        window.$loadingBar?.error()
        return false
      } catch (error) {
        console.error('Login error:', error)
        window.$loadingBar?.error()
        return false
      }
    }

    async function loginByToken(loginToken: Api.Auth.LoginToken) {
      try {
        // 存储 token - 使用 localforage
        await localforage.setItem(LocalforageKeys.AccessToken, loginToken.accessToken)
        await localforage.setItem(LocalforageKeys.RefreshToken, loginToken.refreshToken)

        // 验证存储是否成功
        const stored = await localforage.getItem(LocalforageKeys.AccessToken)
        console.log('Token stored successfully:', !!stored)

        // 获取用户信息
        const pass = await getUserInfo()

        if (pass) {
          accessToken.value = loginToken.accessToken

          // 登录成功后加载用户数据到 dataStore
          const { useDataStore } = await import('@/stores/data')
          const dataStore = useDataStore()
          dataStore.loadLikeSongsData().catch((err) => {
            console.error('加载用户喜欢数据失败:', err)
          })

          return true
        }
        return false
      } catch (error) {
        console.error('loginByToken error:', error)
        return false
      }
    }

    async function getUserInfo() {
      try {
        const { data: info, error } = await fetchGetUserInfo()

        if (!error && info) {
          Object.assign(userInfo, info)
          console.log('User info loaded:', userInfo)
          return true
        }

        console.error('Get user info failed:', error)
        return false
      } catch (error) {
        console.error('getUserInfo error:', error)
        return false
      }
    }

    async function initUserInfo() {
      try {
        const maybeToken = await localforage.getItem<string>(LocalforageKeys.AccessToken)
        console.log('Init user info, token exists:', !!maybeToken)

        if (maybeToken) {
          accessToken.value = maybeToken
          const pass = await getUserInfo()

          if (pass) {
            // 恢复登录后加载用户喜欢数据
            const { useDataStore } = await import('@/stores/data')
            const dataStore = useDataStore()
            dataStore.loadLikeSongsData().catch((err) => {
              console.error('加载用户喜欢数据失败:', err)
            })
          } else {
            await resetStore()
          }
        }
      } catch (error) {
        console.error('initUserInfo error:', error)
      }
    }

    return {
      accessToken: accessToken,
      userInfo: userInfo,
      isLogin,
      resetStore,
      login,
      getUserInfo,
      initUserInfo,
    }
  },
  {
    persist: {
      storage: localStorage,
      pick: ['accessToken', 'userInfo'],
    },
  },
)
