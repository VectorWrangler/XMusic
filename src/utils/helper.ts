import SvgIcon from '@/components/global/SvgIcon.vue'
import { SongType } from '@/typings/main'
import Fuse from 'fuse.js'
type AnyObject = { [key: string]: any }
interface IconOption {
  size?: number
  style?: AnyObject
}
/**
 * 渲染图标
 * @param iconName 图标名称
 * @param option 图标选项（大小和样式）
 * @returns 图标组件
 */
export const renderIcon = (iconName: string, option: IconOption = {}) => {
  const { size, style } = option
  return () => {
    return h(SvgIcon, { name: iconName, size, style })
  }
}

/**
 * 将 32 位 ARGB 颜色值转换为 24 位 RGB 颜色值
 *
 * @param {number} x - 32位ARGB颜色值
 * @returns {number[]} - 包含红色、绿色和蓝色分量的24位RGB颜色值数组（0-255）
 */
export const argbToRgb = (x: number): number[] => {
  // 提取红色、绿色和蓝色分量
  const r = (x >> 16) & 0xff
  const g = (x >> 8) & 0xff
  const b = x & 0xff
  // 返回24位RGB颜色值数组
  return [r, g, b]
}

/**
 * 将rgb转换到十六进制颜色
 * @param r
 * @param g
 * @param b
 */
export const rgbToHex = (r: number, g: number, b: number) => {
  // 边界处理：限制在 0-255 范围
  const clamp = (n: number) => Math.min(255, Math.max(0, Math.round(n)))

  const toHex = (n: number) => clamp(n).toString(16).padStart(2, '0')

  return `#${toHex(r)}${toHex(g)}${toHex(b)}`.toUpperCase()
}

/**
 * 格式化文件大小
 * @param bytes 文件大小（字节）
 * @returns 格式化后的文件大小字符串
 */
export const formatFileSize = (bytes: number): string => {
  if (bytes < 1024) {
    return `${bytes} B`
  } else if (bytes < 1024 * 1024) {
    return `${(bytes / 1024).toFixed(1)} KB`
  } else if (bytes < 1024 * 1024 * 1024) {
    return `${(bytes / 1024 / 1024).toFixed(1)} MB`
  } else {
    return `${(bytes / 1024 / 1024 / 1024).toFixed(1)} GB`
  }
}

export const fuzzySearchSongs = (keyword: string, data: SongType[]): SongType[] => {
  try {
    if (!keyword || !data || !Array.isArray(data)) return []

    const fuse = new Fuse(data, {
      keys: [
        { name: 'name', weight: 0.5 },
        { name: 'artists', weight: 0.15 },
        { name: 'artists.name', weight: 0.15 },
        { name: 'album', weight: 0.1 },
        { name: 'album.name', weight: 0.1 },
      ],
      // 0 精确匹配 ~ 1 完全模糊
      threshold: 0.35,
      // 不要求关键词位置接近
      ignoreLocation: true,
    })

    return fuse.search(keyword).map((result) => result.item)
  } catch (err) {
    console.error('模糊搜索错误：', err)
    return []
  }
}

/**
 * 封面加载完成时，设置透明度为 1
 * @param e 事件对象
 */
export const coverLoaded = (e: Event) => {
  const target = e.target as HTMLElement | null
  if (target && target.nodeType === Node.ELEMENT_NODE) {
    target.style.opacity = '1'
  }
}

/**
 * 格式化数字
 * @param num 要格式化的数字
 * @returns 格式化后的数字字符串
 */
export const formatNumber = (num: number): string => {
  if (num < 10000) {
    return num.toString()
  } else if (num < 100000000) {
    return `${(num / 10000).toFixed(1)}万`
  } else {
    return `${(num / 100000000).toFixed(1)}亿`
  }
}

/**
 * 复制数据到剪贴板（原生实现）
 * @param text 要复制的数据
 * @param message 复制成功提示消息（可选）
 */
export const copyData = async (text: any, message?: string) => {
  if (!text) return
  const content =
    typeof text === 'string'
      ? text.trim()
      : Array.isArray(text)
        ? text.join('\n')
        : JSON.stringify(text, null, 2)
  if (navigator.clipboard && window.isSecureContext) {
    try {
      await navigator.clipboard.writeText(content)
      window.$message.success(message ?? '已复制到剪贴板')
      return
    } catch (err) {
      console.error('clipboard.writeText 失败，尝试降级方案', err)
    }
  }
  // 降级方案
  try {
    const textarea = document.createElement('textarea')
    textarea.value = content
    // 避免页面滚动
    textarea.style.position = 'fixed'
    textarea.style.top = '-9999px'
    textarea.style.left = '-9999px'
    // 添加到页面
    document.body.appendChild(textarea)
    textarea.focus()
    textarea.select()
    // 执行复制
    const success = document.execCommand('copy')
    document.body.removeChild(textarea)
    if (success) {
      window.$message.success(message ?? '已复制到剪贴板')
    } else {
      throw new Error('execCommand 返回 false')
    }
  } catch (error) {
    window.$message.error('复制出错，请重试')
    console.error('复制出错：', error)
  }
}

/**
 * 洗牌数组（Fisher-Yates）
 */
export const shuffleArray = <T>(arr: T[]): T[] => {
  const copy = arr.slice()
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    ;[copy[i], copy[j]] = [copy[j], copy[i]]
  }
  return copy
}
