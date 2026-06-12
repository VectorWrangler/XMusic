import request from '@/utils/request'
import { CoverType } from '@/typings/main'

/**
 * 获取专辑详情（含歌曲列表）
 */
export function fetchAlbumDetail(id: number) {
  return request<CoverType>({
    url: `/albums/${id}`,
    method: 'GET',
  })
}

/**
 * 获取新碟上架列表（按创建时间倒序）
 * @param limit 返回数量，默认 10
 */
export function fetchNewAlbums(limit?: number) {
  return request<CoverType[]>({
    url: '/albums/new',
    method: 'GET',
    params: { limit: limit ?? 10 },
  })
}
