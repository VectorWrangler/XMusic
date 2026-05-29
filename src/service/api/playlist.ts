import request from '@/utils/request'

export function fetchCreatePlaylist(params: Api.Playlist.CreatePlaylistParams) {
  return request({
    url: '/playlist/add',
    method: 'POST',
    data: params
  })
}