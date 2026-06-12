// request.ts
import type { AxiosError, AxiosInstance, AxiosRequestConfig } from 'axios'
import axios from 'axios'
import localforage from 'localforage'
import { inTauri } from '@/utils/env'
import { LocalforageKeys } from '@/enum'
import { showMessage } from '@/utils/appEvents'
import {
  safeRefreshAccessToken,
  handleUnauthorized,
  getRefreshPromise,
  setRefreshPromise,
  resetRefreshPromise,
} from './auth'

export interface RequestResult<T = any> {
  error: Error | null
  data: T | null
}

const getBaseURL = () => {
  let url: string
  if (inTauri) {
    url = import.meta.env.VITE_TAURI_API_BASE || 'http://localhost:8080'
  } else {
    url = import.meta.env.VITE_API_BASE_URL || '/api'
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
  // Tauri 环境适配器（保持原有实现）
  const tauriModule = await import('@tauri-apps/plugin-http')
  const tauriFetch = tauriModule.fetch

  const tauriAdapter = async (config: AxiosRequestConfig): Promise<any> => {
    const baseURL = config.baseURL || ''
    const urlPath = config.url || ''
    let fullUrl = baseURL + urlPath

    if (config.params && Object.keys(config.params).length > 0) {
      const separator = fullUrl.includes('?') ? '&' : '?'
      const queryString = Object.entries(config.params)
        .filter(([_, value]) => value !== undefined && value !== null)
        .map(
          ([key, value]) =>
            `${encodeURIComponent(key)}=${encodeURIComponent(String(value))}`,
        )
        .join('&')
      if (queryString) fullUrl = `${fullUrl}${separator}${queryString}`
    }

    const method = config.method?.toUpperCase() || 'GET'
    const headers: Record<string, string> = { 'Content-Type': 'application/json' }
    if (config.headers) {
      Object.entries(config.headers).forEach(([key, value]) => {
        if (typeof value === 'string') headers[key] = value
      })
    }

    const token = await localforage.getItem<string>(LocalforageKeys.AccessToken)
    if (token) headers['Authorization'] = `Bearer ${token}`

    const response = await tauriFetch(fullUrl, {
      method,
      headers,
      body: config.data,
    })

    const responseText = await response.text()
    let data
    try {
      data = JSON.parse(responseText)
    } catch (e) {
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
 * 带重试的请求（核心）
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

    // Access Token 过期（需刷新）
    if (res?.code === 2006) {
      console.warn('Token 过期，尝试刷新...')
      let refreshPromise = getRefreshPromise()
      if (!refreshPromise) {
        refreshPromise = safeRefreshAccessToken()
        setRefreshPromise(refreshPromise)
      }
      const newToken = await refreshPromise
      resetRefreshPromise()

      if (newToken) {
        if (!config.headers) config.headers = {}
        config.headers.Authorization = `Bearer ${newToken}`
        if (retryCount < 2) {
          console.log(`重试请求 (${retryCount + 1}/2):`, config.url)
          return requestWithRetry(config, retryCount + 1)
        } else {
          console.error('重试次数已达上限')
          showMessage('error', '请求失败，请重试')
          return { error: new Error('重试次数已达上限'), data: null }
        }
      } else {
        // 刷新失败（auth 模块已自动处理登录引导）
        return { error: new Error('Token 刷新失败，请重新登录'), data: null }
      }
    }

    // Refresh Token 无效或过期（业务码 2011）
    if (res?.code === 2011) {
      console.log('需要登录：Refresh Token 已失效')
      await handleUnauthorized()
      return { error: new Error(res?.msg || '请重新登录'), data: null }
    }

    // 其他业务错误
    const errorMsg = res?.msg || '请求失败'
    showMessage('error', errorMsg)
    return { error: new Error(errorMsg), data: null }
  } catch (error) {
    const err = error as AxiosError
    let errorMsg = '网络错误'
    if (err.message) errorMsg = err.message
    console.error('Request error:', errorMsg, error)

    // HTTP 401 处理
    if (err.response?.status === 401 && retryCount < 2) {
      // 如果是刷新接口自身返回 401，直接要求登录
      if (config.url?.includes('/auth/refresh')) {
        console.log('需要登录：刷新接口返回 401')
        await handleUnauthorized()
        return { error: new Error('请重新登录'), data: null }
      }

      // 其他请求 401，尝试刷新 Token
      console.warn('收到 401，尝试刷新 Token...')
      let refreshPromise = getRefreshPromise()
      if (!refreshPromise) {
        refreshPromise = safeRefreshAccessToken()
        setRefreshPromise(refreshPromise)
      }
      const newToken = await refreshPromise
      setRefreshPromise(null)

      if (newToken) {
        if (!config.headers) config.headers = {}
        config.headers.Authorization = `Bearer ${newToken}`
        return requestWithRetry(config, retryCount + 1)
      } else {
        // 刷新失败，auth 模块已处理登录引导
        return { error: new Error('Token 刷新失败，请重新登录'), data: null }
      }
    }

    showMessage('error', errorMsg)
    return { error: err, data: null }
  }
}

/**
 * 对外请求函数
 */
async function request<T = any>(config: AxiosRequestConfig): Promise<RequestResult<T>> {
  return requestWithRetry<T>(config)
}

export default request
