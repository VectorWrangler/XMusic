// utils/appEvents.ts
type EventType = 'show-message' | 'show-notification' | 'show-dialog' | 'show-loading-bar'

interface MessageEvent {
  type: 'success' | 'error' | 'warning' | 'info'
  content: string
  duration?: number
}

interface NotificationEvent {
  type: 'success' | 'error' | 'warning' | 'info'
  title: string
  content: string
  duration?: number
}

interface LoadingBarEvent {
  type: 'start' | 'finish' | 'error'
}

type EventMap = {
  'show-message': MessageEvent
  'show-notification': NotificationEvent
  'show-dialog': {
    title: string
    content: string
    onConfirm?: () => void
    onCancel?: () => void
  }
  'show-loading-bar': LoadingBarEvent
}

class AppEvents {
  private listeners: Map<string, Set<Function>> = new Map()

  on<K extends keyof EventMap>(event: K, callback: (data: EventMap[K]) => void) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, new Set())
    }
    this.listeners.get(event)!.add(callback)
  }

  off<K extends keyof EventMap>(event: K, callback: (data: EventMap[K]) => void) {
    this.listeners.get(event)?.delete(callback)
  }

  emit<K extends keyof EventMap>(event: K, data: EventMap[K]) {
    this.listeners.get(event)?.forEach((callback) => callback(data))
  }
}

export const appEvents = new AppEvents()

// 便捷方法
export const showMessage = (
  type: MessageEvent['type'],
  content: string,
  duration?: number,
) => {
  appEvents.emit('show-message', { type, content, duration })
}

export const showNotification = (
  type: NotificationEvent['type'],
  title: string,
  content: string,
) => {
  appEvents.emit('show-notification', { type, title, content })
}

export const showLoadingBar = (type: LoadingBarEvent['type']) => {
  appEvents.emit('show-loading-bar', { type })
}
