import request from '@/utils/request'
import type { ArtistType, SongType } from '@/typings/main'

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

/** 获取艺人详情 */
export function fetchArtistDetail(id: number) {
  return request<ArtistType>({
    url: `/artists/${id}`,
    method: 'GET',
  })
}

/** 获取艺人歌曲列表 */
export function fetchArtistSongs(id: number) {
  return request<SongType[]>({
    url: `/artists/${id}/songs`,
    method: 'GET',
  })
}
