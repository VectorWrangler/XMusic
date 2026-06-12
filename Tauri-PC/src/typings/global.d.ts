import type {
  LoadingBarApi,
  NotificationApi,
  MessageApi,
  DialogApi,
  ModalApi,
} from 'naive-ui'

declare global {
  interface Window {
    $loadingBar: LoadingBarApi
    $notification: NotificationApi
    $message: MessageApi
    $dialog: DialogApi
    $modal: ModalApi
  }
}

declare module 'vue' {
  export interface CSSProperties {
    '-webkit-app-region'?: 'drag' | 'no-drag'
  }
}

export {}
