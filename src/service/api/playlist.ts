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
