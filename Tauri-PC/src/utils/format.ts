import { SongType, MetaData, CoverSize } from '@/typings/main'
import { useDataStore, usePlayStore, useStatusStore } from '@/stores'
import {isArray} from "lodash-es";

/**
 * 格式化歌曲列表（后端 SongVO → 前端 SongType）
 * @param list 后端返回的歌曲数组
 * @returns 格式化后的 SongType 数组
 */
export const formatSongsList = (list: any[]): SongType[] => {
  if (!list || !Array.isArray(list)) return []
  return list.map((item: any) => ({
    id: item.id,
    name: item.name || '未知歌曲',
    artists: item.artists?.map((a: any) => ({ id: a.id, name: a.name })) ?? [],
    album: item.album ? { id: item.album.id, name: item.album.name } : { id: 0, name: '未知专辑' },
    cover: item.cover || '',
    coverSize: item.coverSize,
    duration: item.duration ?? 0,
    originCoverType: item.originCoverType,
    free: item.free ?? 0,
    mv: item.mv ?? null,
    isCloud: item.isCloud,
    size: item.size,
    trackNumber: item.trackNumber,
    createTime: item.createTime,
    updateTime: item.updateTime,
    playCount: item.playCount,
  }))
}

/**
 * 格式化评论数量
 * @param count 评论数量
 * @returns 格式化后的评论数量
 */
export const formatCommentCount = (count: number): string | number => {
  if (count >= 10000) {
    const val = Math.floor(count / 1000) / 10
    return `${val % 1 === 0 ? val.toFixed(0) : val}W+`
  }
  if (count >= 1000) {
    const val = Math.floor(count / 100) / 10
    return `${val % 1 === 0 ? val.toFixed(0) : val}K+`
  }
  return count
}

/**
 * 获取当前播放歌曲
 * @returns 当前播放歌曲
 */
export const getPlaySongData = (): SongType | null => {
  const dataStore = useDataStore()
  const playStore = usePlayStore()
  const statusStore = useStatusStore()
  // 若为私人FM
  if (statusStore.isPersonalFmMode) {
    return dataStore.personalFMSong
  }
  // 播放列表
  const playlist = playStore.playList
  if (!playlist.length) return null
  return playlist[playStore.playIndex]
}

/**
 * 获取播放信息对象
 * @param song 歌曲
 * @param sep 分隔符
 * @returns 播放信息对象
 */
export const getPlayerInfoObj = (
  song?: SongType,
  sep: string = '/',
): { name: string; artist: string; album: string } | null => {
  const playStore = usePlayStore()
  const playSongData = song || getPlaySongData() || playStore.playSong

  if (!playSongData) return null

  // 标题
  const name = `${playSongData.name || '未知歌曲'}`

  // 歌手
  const artist = Array.isArray(playSongData.artists)
    ? playSongData.artists.map((artists: { name: string }) => artists.name).join(sep)
    : String(playSongData?.artists || '未知歌手')

  // 专辑
  const album =
    typeof playSongData.album === 'object'
      ? playSongData.album.name
      : String(playSongData.album || '未知专辑')

  return { name, artist, album }
}


