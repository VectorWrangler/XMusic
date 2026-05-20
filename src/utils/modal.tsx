import { NScrollbar } from 'naive-ui'
import { showMessage } from '@/utils/appEvents'
import { SongType } from '@/typings/main'

const openedModals = new Set<string>()

/**
 * 检查弹窗是否已打开，若已打开则显示提示
 * @param modalKey 弹窗唯一标识
 * @param warningMessage 已打开时的提示信息
 * @returns 是否已打开
 */
const isModalOpen = (modalKey: string, warningMessage?: string): boolean => {
  if (openedModals.has(modalKey)) {
    if (warningMessage) window.$message.warning(warningMessage)
    return true
  }
  return false
}

/**
 * 标记弹窗为打开状态
 */
const setModalOpen = (modalKey: string): void => {
  openedModals.add(modalKey)
}

/**
 * 标记弹窗为关闭状态
 */
const setModalClosed = (modalKey: string): void => {
  openedModals.delete(modalKey)
}

// 登录成功后重载应用
const reloadApp = () => {
  window.location.reload()
}

/** 打开用户登录模态框 */
export const openLogin = async (showTip: boolean) => {
  if (showTip) showMessage('warning', '请先登录您的账号')
  const Login = (await import('../components/modal/Login.vue')).default
  let modalInstance = window.$modal.create({
    preset: 'card',
    transformOrigin: 'mouse',
    autoFocus: false,
    maskClosable: false,
    closable: true,
    style: { width: '500px' },
    content: () => (
      <Login
        onLogin-success={() => {
          modalInstance?.destroy()
          reloadApp()
        }}
      />
    ),
  })
}

export const openLocalMusicDirectoryModal = async () => {
  const LocalMusicDirectory = (await import('@/components/modal/LocalMusicDirectory.vue'))
    .default
  window.$modal.create({
    preset: 'card',
    transformOrigin: 'center',
    autoFocus: false,
    maskClosable: false,
    closable: false,
    style: { width: '600px' },
    title: '目录管理',
    content: () => <LocalMusicDirectory />,
  })
}

/** 打开播放速度弹窗 */
export const openChangeRate = async () => {
  const { default: ChangeRate } = await import('@/components/modal/ChangeRate.vue')
  window.$modal.create({
    preset: 'card',
    transformOrigin: 'mouse',
    autoFocus: false,
    style: { width: '600px' },
    title: '播放速度',
    content: () => <ChangeRate />,
  })
}

/**
 * 打开简介弹窗
 * @param content 简介内容
 * @param title 简介标题
 */
export const openDescModal = (content: string, title: string = '歌单简介') => {
  window.$modal.create({
    preset: 'card',
    transformOrigin: 'center',
    autoFocus: false,
    style: { width: '600px' },
    title,
    content: () => (
      <NScrollbar style={{ maxHeight: '400px' }}>
        <div style={{ whiteSpace: 'pre-wrap' }}>{content}</div>
      </NScrollbar>
    ),
  })
}

/**
 * 跳转到歌手
 * @param data 歌手信息
 * @param id 歌手 id
 * @returns
 */
export const openJumpArtist = async (data: SongType['artists'], id?: number) => {
  showMessage('warning', '开发中')
}
