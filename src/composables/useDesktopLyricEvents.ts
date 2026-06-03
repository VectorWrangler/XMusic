import { listen } from '@tauri-apps/api/event'
import { inTauri } from '@/utils/env'
import { useStatusStore } from '@/stores/status'
import { getCurrentWebviewWindow } from '@tauri-apps/api/webviewWindow'
import {useAudioManager} from "@/service/audio-player/AudioManager";
import router from "@/router";

export function useDesktopLyricEvents() {
  const statusStore = useStatusStore()
  const {prev,next,togglePlay} = useAudioManager()

  /** 聚焦主窗口 */
  async function focusMainWindow() {
    const currentWindow = getCurrentWebviewWindow()
    await currentWindow.unminimize()
    await currentWindow.show()
    await currentWindow.setFocus()
  }

  /** 初始化桌面歌词事件监听 */
  async function initDesktopLyricEvents() {
    if (!inTauri) return

    try {
      // 监听聚焦主窗口事件
      await listen('desktop-lyric:focus-main', () => {
        focusMainWindow()
      })

      // 监听上一曲事件
      await listen('player:prev', () => {
        prev()
      })

      // 监听下一曲事件
      await listen('player:next', () => {
        next()
      })

      // 监听播放/暂停事件
      await listen('player:toggle', () => {
        togglePlay()
      })

      // 监听打开设置窗口事件
      await listen('window:open-settings', () => {
        router.push('setting')
      })

      // 监听关闭桌面歌词窗口事件
      await listen('window:close_desktop_lyric', () => {
        statusStore.showDesktopLyricWindow = false
      })

      console.log('桌面歌词事件监听已初始化')
    } catch (e) {
      console.error('初始化桌面歌词事件监听失败', e)
    }
  }

  return {
    initDesktopLyricEvents,
  }
}