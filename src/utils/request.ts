// request.ts
import type { AxiosError, AxiosInstance, AxiosRequestConfig } from 'axios'
import axios from 'axios'
import localforage from 'localforage'
import { inTauri } from '@/utils/env'
import { LocalforageKeys } from '@/enum'
import { appEvents } from '@/utils/appEvents'

export interface RequestResult<T = any> {
  error: Error | null
  data: T | null
}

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
    // 修复：确保 baseURL 和 url 有值
    const baseURL = config.baseURL || ''
    const urlPath = config.url || ''
    const fullUrl = baseURL + urlPath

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

    console.log('=== Tauri Fetch ===')
    console.log('URL:', fullUrl)
    console.log('Method:', method)

    const response = await tauriFetch(fullUrl, {
      method,
      headers,
      body: config.data,
    })

    // 获取原始响应文本
    const responseText = await response.text()
    console.log('=== Response Debug ===')
    console.log('Response status:', response.status)
    console.log('Response text length:', responseText.length)
    console.log('Response text last 100 chars:', responseText.slice(-100))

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

async function request<T = any>(config: AxiosRequestConfig): Promise<RequestResult<T>> {
  try {
    const response = await requestInstance<T>(config)
    const res = response.data as any

    if (res?.code === 200) {
      return { error: null, data: res.data }
    }

    const errorMsg = res?.msg || '请求失败'
    appEvents.emit('show-message', { type: 'error', content: errorMsg })
    return { error: new Error(errorMsg), data: null }
  } catch (error) {
    const err = error as AxiosError
    let errorMsg = '网络错误'
    if (err.message) errorMsg = err.message
    else if (typeof error === 'string') errorMsg = error
    else if (error instanceof Error) errorMsg = error.message

    console.error('Request error:', errorMsg, error)
    appEvents.emit('show-message', { type: 'error', content: errorMsg })
    return { error: err, data: null }
  }
}

export default request