import request from '@/utils/request'
import type { SongType } from '@/typings/main'
import type { PageResult, PaginatingCommonParams } from '@/typings/api/common'

/** 上报播放记录 */
export function recordPlay(songId: number, playDuration?: number, source?: string) {
  return request<void>({
    url: '/recent-play/record',
    method: 'POST',
    data: { songId, playDuration: playDuration ?? 0, source },
  })
}

/** 获取最近播放列表（分页） */
export function fetchRecentList(params: PaginatingCommonParams) {
  return request<PageResult<SongType>>({
    url: '/recent-play/list',
    method: 'GET',
    params,
  })
}

/** 清空最近播放 */
export function clearRecentHistory() {
  return request<void>({
    url: '/recent-play/clear',
    method: 'DELETE',
  })
}

/** 删除单首播放记录 */
export function removeRecentSong(songId: number) {
  return request<void>({
    url: `/recent-play/song/${songId}`,
    method: 'DELETE',
  })
}
