import request from '@/utils/request'
import { CoverType } from '@/typings/main'

/**
 * 获取专辑/歌单详情（含歌曲列表）
 * 后端歌单/专辑统一使用 PlaylistDetailVO，包含 tracks 字段
 */
export function fetchAlbumDetail(id: number) {
  return request<CoverType>({
    url: '/playlist',
    method: 'GET',
    params: { id },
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
