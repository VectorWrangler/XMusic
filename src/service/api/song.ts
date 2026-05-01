import request from '@/utils/request'

export function fetchSongUrl(songId: number) {
  return request<string>({
    url: `/songs/${songId}/url`,
    method: 'GET',
  })
}
