// request.ts
import type { AxiosError, AxiosInstance, AxiosRequestConfig } from 'axios'
import axios from 'axios'
import localforage from 'localforage'
import { inTauri } from '@/utils/env'
import { LocalforageKeys } from '@/enum'
import { showMessage } from '@/utils/appEvents'
import { openLogin } from '@/utils/modal'
import { fetchRefreshToken } from '@/service/api/auth'
import { clearAuthStorage } from '@/stores/auth/shared'

export interface RequestResult<T = any> {
  error: Error | null
  data: T | null
}

// 存储刷新 Token 的 Promise，防止并发刷新
let refreshPromise: Promise<string | null> | null = null

const getBaseURL = () => {
  let url = ''
  console.log('BASE_URL', import.meta.env.VITE_TAURI_API_BASE)
  if (inTauri) {
    url = import.meta.env.VITE_TAURI_API_BASE || 'http://localhost:8080'
    console.log('🔧 [Tauri环境] API地址:', url)
  } else {
    url = import.meta.env.VITE_API_BASE_URL || '/api'
    console.log('🌐 [Web环境] API地址:', url)
  }
  return url
}

const baseConfig = {
  baseURL: getBaseURL(),
  timeout: 10000,
  withCredentials: true,
}

let requestInstance: AxiosInstance

if (inTauri) {
  // 动态导入 Tauri fetch
  const tauriModule = await import('@tauri-apps/plugin-http')
  const tauriFetch = tauriModule.fetch

  // 定义适配器
  const tauriAdapter = async (config: AxiosRequestConfig): Promise<any> => {
    const baseURL = config.baseURL || ''
    const urlPath = config.url || ''

    // 构建完整 URL
    let fullUrl = baseURL + urlPath

    // 处理 query 参数
    if (config.params && Object.keys(config.params).length > 0) {
      const separator = fullUrl.includes('?') ? '&' : '?'
      const queryString = Object.entries(config.params)
        .filter(([_, value]) => value !== undefined && value !== null)
        .map(
          ([key, value]) =>
            `${encodeURIComponent(key)}=${encodeURIComponent(String(value))}`,
        )
        .join('&')

      if (queryString) {
        fullUrl = `${fullUrl}${separator}${queryString}`
      }
    }

    const method = config.method?.toUpperCase() || 'GET'
    const headers: Record<string, string> = {
      'Content-Type': 'application/json',
    }

    // 合并自定义 headers
    if (config.headers) {
      Object.entries(config.headers).forEach(([key, value]) => {
        if (typeof value === 'string') {
          headers[key] = value
        }
      })
    }

    // 添加 token
    const token = await localforage.getItem<string>(LocalforageKeys.AccessToken)
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }

    console.debug('=== Tauri Fetch ===')
    console.debug('URL:', fullUrl)
    console.debug('Method:', method)
    console.debug('Params:', config.params)

    const response = await tauriFetch(fullUrl, {
      method,
      headers,
      body: config.data,
    })

    // 获取原始响应文本
    const responseText = await response.text()
    console.debug('=== Response Debug ===')
    console.debug('Response status:', response.status)
    console.debug('Response text length:', responseText.length)

    let data
    try {
      data = JSON.parse(responseText)
      console.log('JSON parsed successfully')
    } catch (e) {
      console.error('JSON parse failed, full response:', responseText)
      throw new Error(`Invalid JSON response: ${(e as Error).message}`)
    }

    const responseHeaders: Record<string, string> = {}
    response.headers.forEach((value: string, key: string) => {
      responseHeaders[key] = value
    })

    return {
      data,
      status: response.status,
      statusText: response.statusText,
      headers: responseHeaders,
      config,
      request: {},
    }
  }

  requestInstance = axios.create({
    ...baseConfig,
    adapter: tauriAdapter,
  })
} else {
  // Web 环境
  requestInstance = axios.create(baseConfig)

  requestInstance.interceptors.request.use(
    async (config) => {
      const token = await localforage.getItem<string>(LocalforageKeys.AccessToken)
      if (token) {
        config.headers.Authorization = `Bearer ${token}`
      }
      return config
    },
    (error) => Promise.reject(error),
  )
}

/**
 * 刷新 Access Token
 */
async function refreshAccessToken(): Promise<string | null> {
  try {
    const refreshToken = await localforage.getItem<string>(LocalforageKeys.RefreshToken)
    if (!refreshToken) {
      console.warn('Refresh token not found')
      return null
    }

    // 调用刷新接口
    const res = await fetchRefreshToken(refreshToken)

    if (res.error) {
      console.error('Refresh token error:', res.error.message)
      return null
    }
    // 检查响应数据是否为空
    if (!res.data) {
      console.error('Refresh token response data is empty')
      return null
    }

    const { accessToken, refreshToken: newRefreshToken } = res.data
    if (!accessToken) {
      console.error('Refresh token response missing accessToken')
      return null
    }
    // 存储新的 Access Token
    await localforage.setItem(LocalforageKeys.AccessToken, accessToken)

    // 如果有新的 Refresh Token，也存储起来（Token 轮换）
    if (newRefreshToken) {
      await localforage.setItem(LocalforageKeys.RefreshToken, newRefreshToken)
    }
    console.log('Token refreshed successfully')
    return accessToken
  } catch (err) {
    console.error('Refresh token exception:', err)
    await openLogin(true)
    return null
  }
}

/**
 * 带重试的请求
 */
async function requestWithRetry<T = any>(
  config: AxiosRequestConfig,
  retryCount: number = 0,
): Promise<RequestResult<T>> {
  try {
    const response = await requestInstance<T>(config)
    const res = response.data as any

    // 成功
    if (res?.code === 200) {
      return { error: null, data: res.data }
    }

    // Token 过期（根据你的后端返回的 code）
    // 2006 表示 Token 过期
    if (res?.code === 2006) {
      console.warn('Token 过期，尝试刷新...')

      // 防止并发刷新
      if (!refreshPromise) {
        refreshPromise = refreshAccessToken()
      }

      const newToken = await refreshPromise
      refreshPromise = null

      if (newToken) {
        // 更新请求头中的 Token
        if (!config.headers) {
          config.headers = {}
        }
        config.headers.Authorization = `Bearer ${newToken}`

        // 重试请求（最多重试 2 次）
        if (retryCount < 2) {
          console.log(`重试请求 (${retryCount + 1}/2):`, config.url)
          return requestWithRetry(config, retryCount + 1)
        } else {
          console.error('重试次数已达上限')
          showMessage('error', '请求失败，请重试')
          return { error: new Error('重试次数已达上限'), data: null }
        }
      } else {
        // 刷新失败，清除 Token
        clearAuthStorage()
        return { error: new Error('Token 刷新失败'), data: null }
      }
    }

    // 其他业务错误
    const errorMsg = res?.msg || '请求失败'
    showMessage('error', errorMsg)
    return { error: new Error(errorMsg), data: null }
  } catch (error) {
    const err = error as AxiosError
    let errorMsg = '网络错误'

    if (err.message) {
      errorMsg = err.message
    }

    console.error('Request error:', errorMsg, error)

    // 如果是 401 未授权，尝试刷新 Token
    if (err.response?.status === 401 && retryCount < 2) {
      console.warn('收到 401，尝试刷新 Token...')

      if (!refreshPromise) {
        refreshPromise = refreshAccessToken()
      }

      const newToken = await refreshPromise
      refreshPromise = null

      if (newToken) {
        if (!config.headers) {
          config.headers = {}
        }
        config.headers.Authorization = `Bearer ${newToken}`
        return requestWithRetry(config, retryCount + 1)
      } else {
        clearAuthStorage()
        return { error: new Error('Token 刷新失败'), data: null }
      }
    }

    showMessage('error', errorMsg)
    return { error: err, data: null }
  }
}

async function request<T = any>(config: AxiosRequestConfig): Promise<RequestResult<T>> {
  return requestWithRetry<T>(config)
}

export default request
