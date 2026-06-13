import { request } from '@/service/request';

/** 获取艺人列表（分页） */
export function fetchGetArtistList(params?: Api.ArtistManage.ArtistSearchParams) {
  return request<Api.ArtistManage.ArtistList>({
    url: '/artists',
    method: 'GET',
    params
  });
}

/** 创建艺人 */
export function fetchCreateArtist(data: Api.ArtistManage.ArtistCreateRequest) {
  return request<Api.ArtistManage.Artist>({
    url: '/artists',
    method: 'POST',
    data
  });
}

/** 更新艺人 */
export function fetchUpdateArtist(id: number, data: Api.ArtistManage.ArtistUpdateRequest) {
  return request<Api.ArtistManage.Artist>({
    url: `/artists/${id}`,
    method: 'PUT',
    data
  });
}

/** 删除艺人 */
export function fetchDeleteArtist(id: number) {
  return request<void>({
    url: `/artists/${id}`,
    method: 'DELETE'
  });
}

/** 批量删除艺人 */
export function fetchBatchDeleteArtists(ids: number[]) {
  return request<void>({
    url: '/artists/batch',
    method: 'DELETE',
    data: ids
  });
}
