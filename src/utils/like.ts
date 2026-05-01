/**
 * 处理用户收藏相关
 */
import { debounce, DebouncedFunc } from 'lodash-es'
import { SongType } from '@/typings/main'
import { showMessage } from '@/utils/appEvents'

export const toLikeSong: DebouncedFunc<(song: SongType) => Promise<void>> = debounce(
  async (song: SongType): Promise<void> => {
    showMessage('warning', '开发中')
  },
)
