import {
  useLoadingBar,
  useMessage,
  useDialog,
  useNotification,
  useModal,
} from 'naive-ui'

interface NaiveInstances {
  loadingBar: ReturnType<typeof useLoadingBar>
  message: ReturnType<typeof useMessage>
  dialog: ReturnType<typeof useDialog>
  notification: ReturnType<typeof useNotification>
  modal: ReturnType<typeof useModal>
}

let instances: Partial<NaiveInstances> = {}

export function setupNaiveGlobal() {
  instances.loadingBar = useLoadingBar()
  instances.message = useMessage()
  instances.dialog = useDialog()
  instances.notification = useNotification()
  instances.modal = useModal()

  if (typeof window !== 'undefined') {
    window.$loadingBar = instances.loadingBar
    window.$message = instances.message
    window.$dialog = instances.dialog
    window.$notification = instances.notification
    window.$modal = instances.modal
  }
}

export function useNaiveGlobal() {
  return instances as NaiveInstances
}