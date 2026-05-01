import request from '@/utils/request'
import { PageResult, PaginatingCommonParams } from '@/typings/api/common'
import { CoverType, SongType } from '@/typings/main'

export function fetchUserLikeSongs(params: PaginatingCommonParams) {
  return request<PageResult<SongType>>({
    url: '/like/songs',
    method: 'GET',
    params,
  })
}

export function fetchUserLikeDetail() {
  return request<CoverType>({
    url: '/like/detail',
    method: 'GET',
  })
}
