import { defineStore } from 'pinia'
import type { ColorScheme, RGB } from '@/typings/theme.ts'
import { ThemeColorType } from '@/typings/color'
import { SetupStoreId } from '@/enum'

export const useThemeStore = defineStore(
  SetupStoreId.Theme,
  () => {
    // state
    /** 明暗模式 */
    const themeMode = ref<'light' | 'dark' | 'auto'>('auto')
    /** 主题类别 */
    const themeColorType = ref<ThemeColorType>('default')
    /** 主题背景模式 */
    const themeBackgroundMode = ref<'color' | 'image' | 'video'>('color')
    /** 主题自定义颜色 */
    const themeCustomColor = ref<string>('#63e2b7')
    /** 全局着色 */
    const themeGlobalColor = ref<boolean>(false)
    /** 主题变体 */
    const themeVariant = ref<
      'primary' | 'secondary' | 'tertiary' | 'neutral' | 'neutralVariant' | 'error'
    >('secondary')
    /** 主题跟随封面 */
    const themeFollowCover = ref<boolean>(false)

    /** 背景图 URL (Blob URL) */
    const backgroundImgUrl = ref<string | null>(null)
    /** 封面主题 */
    const songCoverTheme = ref<{
      /** 封面主题颜色 */
      main?: RGB
      /** 封面主题颜色（亮色） */
      light?: ColorScheme
      /** 封面主题颜色（暗色） */
      dark?: ColorScheme
    }>({})
    /** 纯净歌词模式 */
    const pureLyricMode = ref<boolean>(false)
    /** 背景配置 */
    const backgroundConfig = ref({
      scale: 1,
      maskOpacity: 30,
      blur: 0,
      themeColor: null as string | null,
      useCustomColor: false,
      customColor: '#63e2b7',
    })

    // getters
    const mainColor = computed(() => {
      const main = songCoverTheme.value?.main
      if (!main) return '239, 239, 239'
      return `${main.r}, ${main.g}, ${main.b}`
    })

    const isCustomBackground = computed(() => {
      return themeBackgroundMode.value !== 'color'
    })

    return {
      // state
      themeMode,
      themeColorType,
      themeBackgroundMode,
      themeCustomColor,
      themeGlobalColor,
      themeVariant,
      themeFollowCover,
      backgroundImgUrl,
      songCoverTheme,
      pureLyricMode,
      backgroundConfig,
      // getters
      mainColor,
      isCustomBackground,
    }
  },
  {
    persist: {
      storage: localStorage,
      pick: [
        'themeMode',
        'themeColorType',
        'themeBackgroundMode',
        'themeCustomColor',
        'themeGlobalColor',
        'themeVariant',
        'themeFollowCover',
        'backgroundImgUrl',
        'songCoverTheme',
        'pureLyricMode',
        'backgroundConfig',
      ],
    },
  },
)
