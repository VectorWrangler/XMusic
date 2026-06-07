import request from '@/utils/request'
import type { ArtistType } from '@/typings/main'

/**
 * 获取热门艺人列表（按关联歌曲数降序）
 * @param limit 返回数量，默认 10
 */
export function fetchTopArtists(limit?: number) {
  return request<ArtistType[]>({
    url: '/artists/top',
    method: 'GET',
    params: { limit: limit ?? 10 },
  })
}
