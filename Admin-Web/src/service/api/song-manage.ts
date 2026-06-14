import { request } from '@/service/request';

/** 获取歌曲列表（分页） */
export function fetchGetSongList(params?: Api.SongManage.SongSearchParams) {
  return request<Api.SongManage.SongList>({
    url: '/songs',
    method: 'GET',
    params
  });
}

/** 创建歌曲 */
export function fetchCreateSong(data: Api.SongManage.SongCreateRequest) {
  return request<Api.SongManage.Song>({
    url: '/songs',
    method: 'POST',
    data
  });
}

/** 更新歌曲 */
export function fetchUpdateSong(id: number, data: Api.SongManage.SongUpdateRequest) {
  return request<Api.SongManage.Song>({
    url: `/songs/${id}`,
    method: 'PUT',
    data
  });
}

/** 删除歌曲 */
export function fetchDeleteSong(id: number) {
  return request<void>({
    url: `/songs/${id}`,
    method: 'DELETE'
  });
}

/** 批量删除歌曲 */
export function fetchBatchDeleteSongs(ids: number[]) {
  return request<void>({
    url: '/songs/batch',
    method: 'DELETE',
    data: ids
  });
}

/** 搜索艺人（用于下拉选择） */
export function fetchSearchArtists(name: string, size = 20) {
  return request<Api.SongManage.ArtistList>({
    url: '/artists',
    method: 'GET',
    params: { name, current: 1, size }
  });
}

/** 搜索专辑（用于下拉选择） */
export function fetchSearchAlbums(name: string, size = 20) {
  return request<Api.SongManage.AlbumList>({
    url: '/albums',
    method: 'GET',
    params: { name, current: 1, size }
  });
}

/** 搜索歌曲（用于下拉选择） */
export function fetchSearchSongs(keyword: string, size = 20) {
  return request<Api.SongManage.SongList>({
    url: '/songs',
    method: 'GET',
    params: { keyword, current: 1, size }
  });
}
