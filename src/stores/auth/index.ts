import { defineStore } from 'pinia'
import { LocalforageKeys, SetupStoreId } from '@/enum'
import { fetchGetUserInfo, fetchLogin } from '@/api/auth'
import { clearAuthStorage } from '@/stores/auth/shared'
import localforage from 'localforage'

export const useAuthStore = defineStore(SetupStoreId.Auth, () => {
  const authStore = useAuthStore()

  const accessToken = ref('')

  const userInfo: Api.Auth.UserInfo = reactive({
    userId: '',
    userName: '',
    nickname: '',
    roles: [],
  })

  const isLogin = computed(() => Boolean(accessToken.value))

  async function resetStore() {
    clearAuthStorage()
    authStore.$reset()
  }

  async function login(identifier: string, password: string, code: string) {
    window.$loadingBar.start()

    const { data: loginToken, error } = await fetchLogin(identifier, password, code)

    if (!error && loginToken) {
      const pass = await loginByToken(loginToken)
      if (pass) {
        // 登录成功逻辑
        window.$loadingBar.finish()
      }
    } else {
      window.$loadingBar.error()
    }
  }

  async function loginByToken(loginToken: Api.Auth.LoginToken) {
    // 存储 token
    await localforage.setItem(LocalforageKeys.AccessToken, loginToken.accessToken)
    await localforage.setItem(LocalforageKeys.RefreshToken, loginToken.refreshToken)

    // 获取用户信息
    const pass = await getUserInfo()

    if (pass) {
      accessToken.value = loginToken.accessToken
      return true
    }
    return false
  }

  async function getUserInfo() {
    const { data: info, error } = await fetchGetUserInfo()

    if (!error) {
      Object.assign(userInfo, info)
      return true
    }

    return false
  }

  async function initUserInfo() {
    const maybeToken = await localforage.getItem<string>(LocalforageKeys.AccessToken)

    if (maybeToken) {
      accessToken.value = maybeToken
      const pass = await getUserInfo()

      if (!pass) {
        await resetStore()
      }
    }
  }

  return {
    accessToken,
    userInfo,
    isLogin,
    resetStore,
    login,
    initUserInfo,
  }
})
