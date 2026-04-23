<script setup lang="ts">
import {
  createDiscreteApi,
  darkTheme,
  dateZhCN,
  GlobalThemeOverrides,
  useOsTheme,
  zhCN,
} from 'naive-ui'
import { useThemeStore } from '@/stores'
import { setColorSchemes } from '@/utils/color'
import themeColor from '@/assets/themeColor.json'
import { appEvents } from '@/utils/appEvents'

const themeStore = useThemeStore()

const osTheme = useOsTheme()

// 全局主题
const themeOverrides = shallowRef<GlobalThemeOverrides>({})

// 轻量的 rgba 构造器
const toRGBA = (rgb: string, alpha: number) => `rgba(${rgb}, ${alpha})`
// 主题缓存键
let lastThemeCacheKey: string | null = null

// 主题明暗判断
const theme = computed(() => {
  // 图片模式强制深色
  if (themeStore.isCustomBackground) return darkTheme
  return themeStore.themeMode === 'auto'
    ? osTheme.value === 'dark'
      ? darkTheme
      : null
    : themeStore.themeMode === 'dark'
      ? darkTheme
      : null
})

// 创建响应式配置
const configProviderProps = computed(() => ({
  theme: theme.value,
  themeOverrides: themeOverrides.value,
}))

// 创建 discrete API
const { loadingBar, message, dialog, notification, modal } = createDiscreteApi(
  ['loadingBar', 'message', 'dialog', 'notification', 'modal'],
  {
    configProviderProps,
    messageProviderProps: {
      placement: 'bottom',
      max: 3,
    },
  },
)

const handleShowMessage = (data: {
  type: 'success' | 'error' | 'warning' | 'info'
  content: string | Error | unknown
  duration?: number
}) => {
  let contentStr = ''
  if (typeof data.content === 'string') {
    contentStr = data.content
  } else if (data.content instanceof Error) {
    contentStr = data.content.message
  } else if (
    data.content &&
    typeof data.content === 'object' &&
    'message' in data.content
  ) {
    contentStr = String(data.content.message)
  } else {
    contentStr = String(data.content)
  }

  message[data.type](contentStr, { duration: data.duration || 3000 })
}

const handleShowNotification = (data: {
  type: 'success' | 'error' | 'warning' | 'info'
  title: string
  content: string
  duration?: number
}) => {
  notification[data.type]({
    title: data.title,
    content: data.content,
    duration: data.duration || 3000,
  })
}

const handleLoadingBar = (data: { type: 'start' | 'finish' | 'error' }) => {
  if (data.type === 'start') {
    loadingBar.start()
  } else if (data.type === 'finish') {
    loadingBar.finish()
  } else if (data.type === 'error') {
    loadingBar.error()
  }
}

// 类型安全的全局挂载
window.$loadingBar = loadingBar
window.$message = message
window.$dialog = dialog
window.$notification = notification
window.$modal = modal

/** 获取当前主题色数据 */
const getThemeMainColor = () => {
  const themeType = theme.value ? 'dark' : 'light'
  // 背景图模式
  if (themeStore.isCustomBackground) {
    const { themeColor, useCustomColor, customColor } = themeStore.backgroundConfig
    const color = useCustomColor ? customColor : themeColor
    // 强制使用dark模式生成
    if (!!color) return setColorSchemes(color, 'dark')
  }
  // 封面模式
  if (themeStore.themeFollowCover && themeStore.songCoverTheme) {
    const coverColor = themeStore.songCoverTheme
    if (!coverColor) return {}
    return setColorSchemes(coverColor, themeType)
  } else if (themeStore.themeColorType !== 'custom') {
    // 预设模式
    return setColorSchemes(themeColor[themeStore.themeColorType].color, themeType)
  } else {
    // 自定义模式
    return setColorSchemes(themeStore.themeCustomColor, themeType)
  }
}

/** 更改全局主题 */
const changeGlobalTheme = () => {
  applyThemeBackgroundMode()
  try {
    // 获取配色方案
    const colorSchemes = getThemeMainColor()
    if (!colorSchemes || Object.keys(colorSchemes).length === 0) {
      themeOverrides.value = {}
      return
    }
    // 构造主题缓存Key
    const themeModeLabel = theme.value ? 'dark' : 'light'
    const themeCacheKey = `${themeModeLabel}|${themeStore.themeGlobalColor ? 1 : 0}|${colorSchemes.primary}|${colorSchemes.background}|${colorSchemes['surface-container']}`
    if (lastThemeCacheKey === themeCacheKey) return
    lastThemeCacheKey = themeCacheKey

    // 关键颜色
    const primaryRGB = colorSchemes.primary as string
    const surfaceContainerRGB = colorSchemes['surface-container'] as string

    // 预计算颜色值
    const colors = {
      primary: `rgb(${primaryRGB})`,
      primary78: toRGBA(primaryRGB, 0.78),
      primary58: toRGBA(primaryRGB, 0.58),
      primary52: toRGBA(primaryRGB, 0.52),
      primary20: toRGBA(primaryRGB, 0.2),
      primary12: toRGBA(primaryRGB, 0.12),
      primary09: toRGBA(primaryRGB, 0.09),
      primary08: toRGBA(primaryRGB, 0.08),
      surface: `rgb(${surfaceContainerRGB})`,
    }

    // 通用样式基座
    const commonBase = {
      primaryColor: colors.primary,
      primaryColorHover: colors.primary78,
      primaryColorPressed: toRGBA(primaryRGB, 0.26),
      primaryColorSuppl: colors.primary12,
    } as GlobalThemeOverrides['common']

    /**
     * 获取组件样式
     * @param isGlobal 是否全局着色
     */
    const getComponentStyles = (isGlobal: boolean) => ({
      Slider: {
        handleColor: colors.primary,
        fillColor: colors.primary,
        fillColorHover: colors.primary,
        railColor: colors.primary20,
        railColorHover: toRGBA(primaryRGB, 0.3),
        indicatorColor: colors.surface,
        indicatorTextColor: colors.primary,
      },
      Icon: {
        color: colors.primary,
      },
      Tooltip: {
        color: colors.surface,
        textColor: colors.primary,
      },
      Tabs: {
        colorSegment: colors.surface,
        tabColorSegment: colors.primary12,
      },
      ...(isGlobal
        ? {
            Card: { borderColor: colors.primary09 },
            Button: {
              textColorHover: colors.primary78,
              textColorFocus: colors.primary58,
              colorPrimary: toRGBA(primaryRGB, 0.9),
              colorHoverPrimary: colors.primary,
              colorPressedPrimary: toRGBA(primaryRGB, 0.8),
              colorFocusPrimary: colors.primary,
            },
            Switch: { railColorActive: toRGBA(primaryRGB, 0.8) },
            Input: {
              color: toRGBA(primaryRGB, 0.1),
              colorFocus: colors.surface,
              placeholderColor: colors.primary58,
              border: `1px solid ${toRGBA(primaryRGB, 0.1)}`,
              clearColor: toRGBA(primaryRGB, 0.38),
              clearColorHover: toRGBA(primaryRGB, 0.48),
              clearColorPressed: toRGBA(primaryRGB, 0.3),
            },
            Empty: { textColor: toRGBA(primaryRGB, 0.38) },
            Divider: { color: colors.primary09 },
            Dropdown: { dividerColor: colors.primary09 },
            Layout: { siderBorderColor: colors.primary09 },
            Tabs: {
              colorSegment: colors.primary08,
              tabColorSegment: colors.primary12,
            },
            Drawer: {
              headerBorderBottom: `1px solid ${colors.primary09}`,
              footerBorderTop: `1px solid ${colors.primary09}`,
            },
            Menu: { dividerColor: colors.primary09 },
            Progress: { railColor: toRGBA(primaryRGB, 0.16) },
            Popover: {
              color: colors.surface,
            },
          }
        : {}),
    })

    // 获取组件样式
    const specificStyles = getComponentStyles(themeStore.themeGlobalColor)

    if (themeStore.themeGlobalColor) {
      themeOverrides.value = {
        common: {
          ...commonBase,
          textColorBase: primaryRGB,
          textColor1: colors.primary,
          textColor2: toRGBA(primaryRGB, 0.82),
          textColor3: colors.primary52,
          bodyColor: `rgb(${colorSchemes.background})`,
          cardColor: colors.surface,
          tagColor: colors.surface,
          modalColor: colors.surface,
          popoverColor: colors.surface,
          buttonColor2: colors.primary08,
          buttonColor2Hover: colors.primary12,
          buttonColor2Pressed: colors.primary08,
          iconColor: colors.primary,
          iconColorHover: toRGBA(primaryRGB, 0.475),
          closeIconColor: colors.primary58,
          hoverColor: colors.primary09,
          borderColor: colors.primary09,
          textColorDisabled: toRGBA(primaryRGB, 0.3),
          placeholderColorDisabled: toRGBA(primaryRGB, 0.3),
          iconColorDisabled: toRGBA(primaryRGB, 0.3),
        },
        ...specificStyles,
      }
    } else {
      themeOverrides.value = {
        common: commonBase,
        ...specificStyles,
      }
    }
  } catch (error) {
    themeOverrides.value = {}
    console.error('切换主题色出现错误：', error)
    window.$message.error('切换主题色出现错误，已使用默认配置')
  }
}

/** 应用背景模式类名 */
const applyThemeBackgroundMode = () => {
  if (themeStore.isCustomBackground) {
    document.documentElement.classList.add('image')
  } else {
    document.documentElement.classList.remove('image')
  }
}

// 监听主题更改
watch(
  () => [
    themeStore.themeColorType,
    themeStore.themeFollowCover,
    themeStore.themeGlobalColor,
    themeStore.songCoverTheme?.main,
    themeStore.themeBackgroundMode,
    themeStore.backgroundConfig.themeColor,
    themeStore.backgroundConfig.useCustomColor,
    themeStore.backgroundConfig.customColor,
    theme.value,
  ],
  () => changeGlobalTheme(),
)

// 自定义颜色更改
watchDebounced(
  () => themeStore.themeCustomColor,
  () => {
    changeGlobalTheme()
  },
  { debounce: 500, maxWait: 1000 },
)

onMounted(() => {
  changeGlobalTheme()
  appEvents.on('show-message', handleShowMessage)
  appEvents.on('show-notification', handleShowNotification)
  appEvents.on('show-loading-bar', handleLoadingBar)
})

onUnmounted(() => {
  appEvents.off('show-message', handleShowMessage)
  appEvents.off('show-notification', handleShowNotification)
  appEvents.off('show-loading-bar', handleLoadingBar)
})
</script>

<template>
  <n-config-provider
    :locale="zhCN"
    :date-locale="dateZhCN"
    :theme-overrides="themeOverrides"
    :theme="theme"
    abstract
    inline-theme-disabled
    preflight-style-disabled
  >
    <n-global-style />
    <n-loading-bar-provider>
      <n-notification-provider>
        <n-message-provider>
          <n-modal-provider>
            <n-dialog-provider>
              <slot />
            </n-dialog-provider>
          </n-modal-provider>
        </n-message-provider>
      </n-notification-provider>
    </n-loading-bar-provider>
  </n-config-provider>
</template>
