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

/**
 * 批量获取歌曲详情
 * 后端暂无批量查询接口，此处返回与前端约定兼容的结构
 * @param ids 歌曲 ID 数组
 * @returns 包含 songs 数组的对象
 */
/** 根据 ID 获取单个歌曲详情 */
export function fetchSongById(songId: number) {
  return request<SongType>({
    url: `/songs/${songId}`,
    method: 'GET',
  })
}

export async function fetchSongDetail(
  ids: number[],
): Promise<{ songs: SongType[] }> {
  // 后端暂时没有批量歌曲详情接口
  // 实际使用场景中，歌曲数据已通过歌单/专辑详情接口返回
  // 此处返回空数组作为降级，调用方应优先使用歌单详情中的 tracks
  console.warn('fetchSongDetail: 后端暂无批量歌曲详情接口，请使用歌单/专辑详情接口获取歌曲')
  return { songs: [] }
}
