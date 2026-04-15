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

/** 打开用户登录模态框 */
export const openLogin = async (showTip: boolean) => {
  if (showTip) window.$message.warning('请先登录您的账号')
  const LoginOrReg = (await import('@/components/modal/LoginOrRegister.vue')).default
  window.$modal.create({
    preset: 'card',
    transformOrigin: 'mouse',
    autoFocus: false,
    maskClosable: false,
    closable: false,
    style: { width: '500px' },
    content: () => h(LoginOrReg),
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
    content: () => h(LocalMusicDirectory),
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
    content: () => h(ChangeRate),
  })
}
