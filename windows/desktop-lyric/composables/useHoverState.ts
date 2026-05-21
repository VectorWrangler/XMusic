import { getCurrentWindow } from '@tauri-apps/api/window'

export const useHoverState = (): { isHovered: Ref<boolean> } => {
  const isHovered = ref(false)
  let unlistenEnter: (() => void) | null = null
  let unlistenLeave: (() => void) | null = null

  onMounted(async () => {
    const currentWindow = getCurrentWindow()

    // 监听鼠标进入窗口事件
    currentWindow
      .listen('tauri://cursor-entered', () => {
        isHovered.value = true
      })
      .then((unlisten) => {
        unlistenEnter = unlisten
      })

    // 监听鼠标离开窗口事件
    currentWindow
      .listen('tauri://cursor-left', () => {
        isHovered.value = false
      })
      .then((unlisten) => {
        unlistenLeave = unlisten
      })
  })

  onBeforeUnmount(() => {
    unlistenEnter?.()
    unlistenLeave?.()
  })

  return { isHovered }
}
