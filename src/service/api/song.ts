import request from '@/utils/request'
import { SongLyricVO } from '@/typings/api/song'
import { PageResult } from '@/typings/api/common'
import { SongType } from '@/typings/main'

export function fetchSongUrl(songId: number) {
  return request<string>({
    url: `/songs/${songId}/url`,
    method: 'GET',
  })
}

export function fetchLyric(songId: number) {
  return request<SongLyricVO>({
    url: `/songs/${songId}/lyric`,
    method: 'GET',
  })
}

export interface SearchSongsParams {
  keyword: string
  current: number
  size: number
}

export function fetchSearchSongs(params: SearchSongsParams) {
  return request<PageResult<SongType>>({
    url: '/search/songs',
    method: 'GET',
    params,
  })
}
