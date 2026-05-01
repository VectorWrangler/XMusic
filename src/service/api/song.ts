import request from '@/utils/request'
import { SongLyricVO } from '@/typings/api/song'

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
