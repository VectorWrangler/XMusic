import { ColorScheme, CoverColors } from '@/typings/theme'
import { useSettingStore, useThemeStore } from '@/stores'
import {
  argbFromHex,
  Hct,
  QuantizerCelebi,
  Score,
  Theme,
  themeFromSourceColor,
} from '@material/material-color-utilities'
import { argbToRgb, rgbToHex } from '@/utils/helper'
import { inTauri } from '@/utils/env'
import { chunk } from 'lodash-es'

/**
 * 主色以 RGB 格式返回
 * @param {number} argb - 表示颜色的 ARGB 格式整数
 */
const getAccentColor = (argb: number) => {
  // 将 ARGB 转换为 RGB
  const [r, g, b] = [...argbToRgb(argb)]
  // 返回 rgb
  return { r, g, b }
}

/**
 * 生成主题配色方案
 * @param theme Material Theme 对象
 * @param variant 变体名称，默认为 'secondary'
 */
const getThemeSchema = (theme: Theme, variant: keyof Theme['palettes'] = 'secondary') => {
  const { hue, chroma } = theme.palettes[variant]
  const getColor = (tone: number) => getAccentColor(Hct.from(hue, chroma, tone).toInt())

  return {
    main: getColor(90),
    light: {
      primary: getColor(10),
      background: getColor(94),
      'surface-container': getColor(90),
    },
    dark: {
      primary: getColor(90),
      background: getColor(20),
      'surface-container': getColor(16),
    },
  }
}

/**
 * 根据颜色生成主题
 * @param color 颜色 Hex
 * @param variant 变体名称
 */
export const getThemeFromColor = (
  color: string,
  variant: keyof Theme['palettes'] = 'secondary',
) => {
  const argb = argbFromHex(color)
  const theme = themeFromSourceColor(argb)
  return getThemeSchema(theme, variant)
}

/**
 * 修改全局颜色
 * @param name
 * @param colorValue
 */
export const setGlobalColor = (name: string, colorValue: string): void => {
  if (!name.startsWith('--')) {
    throw new Error('Variable name must start with "--"')
  }
  const root = document.body
  root.style.setProperty(name, colorValue)
}

/**
 * 设置动态配色
 * @param color
 * @param mode
 */
export const setColorSchemes = (
  color: string | CoverColors,
  mode: 'dark' | 'light',
): { [key: string]: string } => {
  const themeStore = useThemeStore()
  const colorData =
    typeof color === 'string' ? getThemeFromColor(color, themeStore.themeVariant) : color
  if (!colorData) throw new Error('Color data not found!')
  // 指定模式颜色数据
  const colorModeData = colorData[mode as keyof CoverColors] as ColorScheme
  const modifiedColorModeData: { [key: string]: string } = {}
  // 是否全局应用
  if (!themeStore.themeGlobalColor && colorModeData) {
    // 修改关键颜色
    colorModeData.background =
      mode === 'dark' ? { r: 16, g: 16, b: 20 } : { r: 246, g: 246, b: 246 }
    colorModeData['surface-container'] =
      mode === 'dark' ? { r: 24, g: 24, b: 28 } : { r: 255, g: 255, b: 255 }
  }
  // 遍历颜色并修改
  for (const key in colorModeData) {
    const color = colorModeData[key]
    if (typeof color === 'object' && 'r' in color && 'g' in color && 'b' in color) {
      const hexValue = rgbToHex(color.r, color.g, color.b)
      // 修改后的颜色值存储在新的对象中
      modifiedColorModeData[`${key}-hex`] = hexValue
      modifiedColorModeData[key] = `${color.r}, ${color.g}, ${color.b}`
      // 设置样式
      setGlobalColor(`--${key}`, `${color.r}, ${color.g}, ${color.b}`)
      setGlobalColor(`--${key}-hex`, hexValue)
    } else {
      console.error(`Invalid color data for key: ${key}`)
    }
  }
  return modifiedColorModeData
}

export const getCoverColorData = (dom: HTMLImageElement) => {
  if (!dom) return null

  const canvas = document.createElement('canvas')
  canvas.width = 50
  canvas.height = 50
  // 获取 50x50 大小的图像颜色数据
  const ctx = canvas.getContext('2d')
  if (!ctx) return null
  ctx.drawImage(dom, 0, 0, dom.naturalWidth, dom.naturalHeight, 0, 0, 50, 50)
  const pixels = chunk(ctx.getImageData(0, 0, 50, 50).data, 4).map((pixel) => {
    // 将颜色数据转换为整数表示
    return (
      (((pixel[3] << 24) >>> 0) |
        ((pixel[0] << 16) >>> 0) |
        ((pixel[1] << 8) >>> 0) |
        pixel[2]) >>>
      0
    )
  })
  // 使用 QuantizerCelebi 进行颜色量化
  const quantizedColors = QuantizerCelebi.quantize(pixels, 128)
  const sortedQuantizedColors = Array.from(quantizedColors).sort((a, b) => b[1] - a[1])

  // 使用 Score 库对颜色进行评分
  const ranked = Score.score(new Map(sortedQuantizedColors.slice(0, 50)))
  const topColor = ranked[0]
  const theme = themeFromSourceColor(topColor)
  // 移除Canvas
  canvas.remove()
  const themeStore = useThemeStore()
  return getThemeSchema(theme, themeStore.themeVariant)
}

/**
 * 获取歌曲封面颜色数据
 * @param coverUrl 歌曲封面地址
 */
export const getCoverColor = async (coverUrl: string) => {
  if (!coverUrl) return
  const themeStore = useThemeStore()
  const settingStore = useSettingStore()

  let imageSrc: string

  if (inTauri) {
    // Tauri 环境：通过 Rust HTTP 插件下载图片，创建 blob URL，绕过 webview CORS
    try {
      const { fetch } = await import('@tauri-apps/plugin-http')
      const response = await fetch(coverUrl, {
        method: 'GET',
        headers: { 'Accept': 'image/*' },
      })
      const blob = await response.blob()
      imageSrc = URL.createObjectURL(blob)
    } catch (err) {
      console.error('[getCoverColor] Tauri fetch 失败:', err)
      return
    }
  } else {
    // 浏览器开发环境：通过 Vite proxy 同源加载
    imageSrc = coverUrl.replace('http://localhost:9001', '')
  }

  // 创建图像元素
  const image = new Image()
  // Tauri 环境使用 blob URL 已是同源，无需 crossOrigin
  if (!inTauri) image.crossOrigin = 'Anonymous'
  image.src = imageSrc
  // 图像加载完成
  image.onload = () => {
    // 获取图片数据
    const coverColorData = getCoverColorData(image)
    if (coverColorData) themeStore.songCoverTheme = coverColorData
    if (!settingStore.playerFollowCoverColor) {
      themeStore.songCoverTheme.main = { r: 239, g: 239, b: 239 }
    }
    // 获取任务栏封面颜色
    sendTaskbarCoverColor()
    // 释放 blob URL（Tauri 环境）
    if (inTauri) URL.revokeObjectURL(imageSrc)
    image.remove()
  }
  image.onerror = () => {
    console.error('[getCoverColor] 封面图片加载失败:', coverUrl)
    if (inTauri) URL.revokeObjectURL(imageSrc)
    image.remove()
  }
}

/**
 * 发送任务栏封面颜色
 * 从 statusStore.songCoverTheme 读取封面主色
 */
export const sendTaskbarCoverColor = () => {}
