// request.ts
import type { AxiosError, AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import axios from 'axios'
import localforage from "localforage";
import {LocalforageKeys} from "@/enum";

const message = window.$message

export interface RequestResult<T = any> {
  error: Error | null
  data: T | null
}

const requestInstance: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  withCredentials: true,
  validateStatus: () => true,
})

requestInstance.interceptors.request.use(
  async (config) => {
    const accessToken = await localforage.getItem<string>(LocalforageKeys.AccessToken)
    if (accessToken) {
      config.headers.Authorization = `Bearer ${accessToken}`
    }
    return config
  },
  (error: AxiosError) => Promise.reject(error),
)

// 包装函数，使用正确的类型
async function request<T = any>(config: AxiosRequestConfig): Promise<RequestResult<T>> {
  try {
    const response = await requestInstance<T>(config)
    const res = response.data as any

    if (res.code === 200) {
      return { error: null, data: res.data }
    }

    message.error(res.msg || '请求失败')
    return { error: new Error(res.msg), data: null }
  } catch (error) {
    const err = error as AxiosError
    message.error(err.message || '网络错误')
    return { error: err, data: null }
  }
}

export default request
