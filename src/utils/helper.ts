import SvgIcon from '@/components/global/SvgIcon.vue'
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
 * 判断当前是否在 Tauri 环境中
 * @returns boolean
 */
export const isTauriEnv = (): boolean => {
  // 方法1：检查 window 对象上是否有 __TAURI__ 或 __TAURI_INTERNALS__
  if (typeof window !== 'undefined') {
    return 'isTauri' in window || '__TAURI__' in window || '__TAURI_INTERNALS__' in window
  }
  return false
}