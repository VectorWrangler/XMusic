// auth.ts
import localforage from 'localforage'
import { LocalforageKeys } from '@/enum'
import { fetchRefreshToken } from '@/service/api/auth'
import { clearAuthStorage } from '@/stores/auth/shared'
import { openLogin } from '@/utils/modal'

// 防止并发刷新
let refreshPromise: Promise<string | null> | null = null

/**
 * 内部刷新函数，失败时抛出 NEED_LOGIN 错误
 */
async function refreshAccessToken(): Promise<string | null> {
  const refreshToken = await localforage.getItem<string>(LocalforageKeys.RefreshToken)
  if (!refreshToken) {
    console.log('需要登录：Refresh Token 不存在')
    throw new Error('NEED_LOGIN')
  }

  const res = await fetchRefreshToken(refreshToken)

  if (res.error) {
    console.error('刷新 Token 请求失败:', res.error)
    console.log('需要登录：Refresh Token 无效或已过期')
    throw new Error('NEED_LOGIN')
  }

  if (!res.data) {
    console.error('刷新 Token 响应数据为空')
    console.log('需要登录：刷新接口返回异常')
    throw new Error('NEED_LOGIN')
  }

  const { accessToken, refreshToken: newRefreshToken } = res.data
  if (!accessToken) {
    console.error('刷新响应缺少 accessToken')
    console.log('需要登录：刷新接口数据不完整')
    throw new Error('NEED_LOGIN')
  }

  await localforage.setItem(LocalforageKeys.AccessToken, accessToken)
  if (newRefreshToken) {
    await localforage.setItem(LocalforageKeys.RefreshToken, newRefreshToken)
  }
  console.log('Token 刷新成功')
  return accessToken
}

/**
 * 安全刷新 Token，捕获 NEED_LOGIN 错误并自动触发登录
 */
export async function safeRefreshAccessToken(): Promise<string | null> {
  try {
    return await refreshAccessToken()
  } catch (err) {
    if (err instanceof Error && err.message === 'NEED_LOGIN') {
      console.log('需要登录：刷新 Token 失败，引导用户重新登录')
      clearAuthStorage()
      await openLogin(true)
    }
    return null
  }
}

/**
 * 统一的未授权处理：清除存储并打开登录窗口
 */
export async function handleUnauthorized(): Promise<void> {
  console.log('需要登录：认证失效，请重新登录')
  clearAuthStorage()
  await openLogin(true)
}

/**
 * 重置刷新 Promise（主要用于测试或需要强制重新刷新的场景）
 */
export function resetRefreshPromise(): void {
  refreshPromise = null
}

/**
 * 获取当前的刷新 Promise（供 request 使用，以支持并发等待）
 */
export function getRefreshPromise(): Promise<string | null> | null {
  return refreshPromise
}

/**
 * 设置刷新 Promise（供 request 使用，防止并发）
 */
export function setRefreshPromise(promise: Promise<string | null> | null): void {
  refreshPromise = promise
}
