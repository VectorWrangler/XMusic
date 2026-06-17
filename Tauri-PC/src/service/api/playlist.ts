import request from '@/utils/request'
import { CoverType, SongType } from '@/typings/main'
import { PageResult, PaginatingCommonParams } from '@/typings/api/common'

export function fetchCreatePlaylist(params: Api.Playlist.CreatePlaylistParams) {
  return request({
    url: '/playlist/add',
    method: 'POST',
    data: params,
  })
}

export function fetchPlaylistDetail(id: number) {
  return request<CoverType>({
    url: '/playlist/detail',
    method: 'GET',
    params: { id },
  })
}

export function fetchPlaylistSongs(
  id: number,
  params: PaginatingCommonParams,
) {
  return request<PageResult<SongType>>({
    url: `/playlist/${id}/songs`,
    method: 'GET',
    params,
  })
}

/** 获取当前用户创建的歌单列表 */
export function fetchUserPlaylists() {
  return request<CoverType[]>({
    url: '/user/playlist',
    method: 'GET',
  })
}
