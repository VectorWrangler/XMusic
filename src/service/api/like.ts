import request from '@/utils/request'
import { LikeApi } from '@/typings/api/like'
import { PaginatingCommonParams } from '@/typings/api/common'

export function fetchUserLikeSongs(params: PaginatingCommonParams) {
  return request<LikeApi['SongList']>({
    url: '/like/songs',
    method: 'GET',
    params,
  })
}
