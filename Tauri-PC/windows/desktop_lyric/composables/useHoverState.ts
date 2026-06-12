import { ref, onMounted, onBeforeUnmount, type Ref } from 'vue'
import { listen } from '@tauri-apps/api/event'
import { getCurrentWindow } from '@tauri-apps/api/window'

interface UseHoverStateReturn {
  isHovered: Ref<boolean>
  setMouseIgnore: (ignore: boolean) => Promise<void>
  enableAutoIgnore: () => Promise<void>
  disableAutoIgnore: () => void
}

export const useHoverState = (): UseHoverStateReturn => {
  const isHovered = ref(false)
  let unlisten: (() => void) | null = null
  let autoIgnoreEnabled = true
  const window = getCurrentWindow()

  // 手动设置鼠标穿透
  const setMouseIgnore = async (ignore: boolean) => {
    try {
      await window.setIgnoreCursorEvents(ignore)
    } catch (error) {
      console.error('Failed to set mouse ignore:', error)
    }
  }

  // 启用自动控制（根据悬停状态自动切换鼠标穿透）
  const enableAutoIgnore = async () => {
    if (unlisten) return

    try {
      unlisten = await listen<boolean>('desktop_lyric_hover', async (event) => {
        const hovered = event.payload
        isHovered.value = hovered

        if (autoIgnoreEnabled) {
          // 悬停时不穿透，非悬停时穿透
          await setMouseIgnore(!hovered)
        }
      })
    } catch (error) {
      console.error('Failed to enable auto ignore:', error)
    }
  }

  // 禁用自动控制
  const disableAutoIgnore = () => {
    autoIgnoreEnabled = false
  }

  onMounted(() => {
    enableAutoIgnore()
  })

  onBeforeUnmount(() => {
    if (unlisten) {
      unlisten()
      unlisten = null
    }
  })

  return {
    isHovered,
    setMouseIgnore,
    enableAutoIgnore,
    disableAutoIgnore,
  }
}
