import request from '@/utils/request'
import { CoverType, SongType } from '@/typings/main'
import { PaginatingCommonParams } from '@/typings/api/common'

export function fetchCreatePlaylist(params: Api.Playlist.CreatePlaylistParams) {
  return request({
    url: '/playlist/add',
    method: 'POST',
    data: params,
  })
}

export function fetchPlaylistDetail(id: number) {
  return request<CoverType>({
    url: '/playlist',
    method: 'GET',
    params: { id },
  })
}

export function fetchPlaylistSongs(params: PaginatingCommonParams) {
  return request<{ records: SongType[]; total: number; current: number; pages: number }>({
    url: '/playlist/songs',
    method: 'GET',
    params,
  })
}

/**
 * 获取歌单全部歌曲（限制数量）
 * 通过歌单详情接口获取 tracks，再按 limit 截取
 */
export async function fetchPlaylistAllSongs(
  id: number,
  limit?: number,
): Promise<{ songs: SongType[] }> {
  const { data, error } = await fetchPlaylistDetail(id)
  if (error || !data) throw error ?? new Error('获取歌单歌曲失败')
  const tracks = (data as any).tracks ?? []
  return { songs: limit ? tracks.slice(0, limit) : tracks }
}

/** 获取当前用户创建的歌单列表 */
export function fetchUserPlaylists() {
  return request<CoverType[]>({
    url: '/user/playlist',
    method: 'GET',
  })
}
