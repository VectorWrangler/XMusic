import request from '@/utils/request'
import type { ArtistType, CoverType } from '@/typings/main'

/** 首页推荐歌单分组 */
export interface HomePlaylistSection {
  name?: string
  list?: CoverType[]
}

/** 首页推荐艺人分组 */
export interface HomeArtistSection {
  name?: string
  list?: ArtistType[]
}

/** 首页推荐专辑分组 */
export interface HomeAlbumSection {
  name?: string
  list?: CoverType[]
}

/** 首页统一推荐响应 */
export interface HomeRecommendData {
  playlist?: HomePlaylistSection
  artist?: HomeArtistSection
  album?: HomeAlbumSection
  systemPlaylist?: HomePlaylistSection
}

/**
 * 获取首页聚合推荐（歌单 + 歌手 + 新碟）
 * 登录后返回个性化歌单推荐
 */
export function fetchHomeRecommend() {
  return request<HomeRecommendData>({
    url: '/home/recommend',
    method: 'GET',
  })
}

/**
 * 获取每日歌曲推荐（30 首，Redis 缓存 24h）
 */
export function fetchDailySongs() {
  return request<import('@/typings/main').SongType[]>({
    url: '/songs/daily',
    method: 'GET',
  })
}
