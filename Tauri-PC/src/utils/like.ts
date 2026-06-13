/**
 * 处理用户收藏相关
 */
import { debounce, DebouncedFunc } from 'lodash-es'
import type { SongType } from '@/typings/main'
import { useDataStore, useAuthStore } from '@/stores'
import { showMessage } from '@/utils/appEvents'
import { likeSong, unlikeSong, fetchUserLikeDetail } from '@/service/api/like'

export const toLikeSong: DebouncedFunc<(song: SongType) => Promise<void>> = debounce(
  async (song: SongType): Promise<void> => {
    const authStore = useAuthStore()
    const dataStore = useDataStore()

    if (!authStore.isLogin) {
      showMessage('warning', '请先登录')
      return
    }

    const songId = song.id
    const liked = dataStore.isLikeSong(songId)

    // 乐观更新：先改本地状态，再请求后端
    if (liked) {
      dataStore.userLikeData.songs = dataStore.userLikeData.songs.filter((id) => id !== songId)
    } else {
      dataStore.userLikeData.songs = [...dataStore.userLikeData.songs, songId]
    }

    try {
      if (liked) {
        await unlikeSong(songId)
        showMessage('success', '已取消收藏')
      } else {
        await likeSong(songId)
        showMessage('success', '已添加收藏')
      }
      // 重新拉取 detail（失败不影响主流程，仅静默忽略）
      try {
        const { data: detail } = await fetchUserLikeDetail()
        if (detail) {
          dataStore.bumpCoverVersion()
          dataStore.likeSongsList.detail = {
            ...detail,
            cover: dataStore.getCoverUrl(detail.cover) || '',
            coverSize: detail.coverSize
              ? {
                  ...detail.coverSize,
                  s: dataStore.getCoverUrl(detail.coverSize.s) || '',
                  m: dataStore.getCoverUrl(detail.coverSize.m) || '',
                  l: dataStore.getCoverUrl(detail.coverSize.l) || '',
                  xl: dataStore.getCoverUrl(detail.coverSize.xl) || '',
                }
              : detail.coverSize,
          }
        }
      } catch {
        // detail 更新失败不影响收藏结果
      }
    } catch {
      // 回滚
      if (liked) {
        dataStore.userLikeData.songs = [...dataStore.userLikeData.songs, songId]
      } else {
        dataStore.userLikeData.songs = dataStore.userLikeData.songs.filter((id) => id !== songId)
      }
      showMessage('error', '收藏失败，请重试')
    }
  },
  300,
  { leading: true, trailing: false },
)
