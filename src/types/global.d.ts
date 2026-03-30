import type {
  LoadingBarInst,
  MessageApi,
  DialogApi,
  NotificationApi,
  ModalApi,
} from 'naive-ui'

declare global {
  interface Window {
    $loadingBar: LoadingBarInst
    $message: MessageApi
    $dialog: DialogApi
    $notification: NotificationApi
    $modal: ModalApi
  }
}

export {}
