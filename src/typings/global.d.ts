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

export {}
