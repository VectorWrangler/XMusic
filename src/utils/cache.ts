type StorageType = 'localStorage' | 'sessionStorage'

interface CacheOptions {
  key: string
  /** 缓存时长，单位位分钟 */
  time: number
  /** 默认为 sessionStorage */
  storage?: StorageType
  /** 是否使用缓存，默认为 true */
  useCache?: boolean
}

export const getCacheData = async <T>(
  promiseFunc: (...args: any[]) => Promise<T>,
  options: CacheOptions,
  ...args: any[]
): Promise<T> => {
  const { key, time, storage = 'sessionStorage', useCache = true } = options
  // 储存方式
  const storageObj = window[storage]
  try {
    // 获取缓存数据
    const cachedData = storageObj.getItem(key)
    if (cachedData && useCache) {
      // 判断缓存是否过期
      const { value, expiry } = JSON.parse(cachedData)
      if (expiry === 0 || new Date().getTime() < expiry) {
        console.log(`✅ Cached data found for key: ${key}`, value)
        return value
      }
    }
    // 请求数据
    const result = await promiseFunc(...args)
    const expiry = time === -1 ? -1 : new Date().getTime() + time * 60 * 1000
    // 存储数据
    storageObj.setItem(key, JSON.stringify({ value: result, expiry }))
    return result
  } catch (error) {
    console.error(`❌ Error in getCacheData: ${error}`)
    throw error
  }
}
