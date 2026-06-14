import { request } from '@/service/request';

/** 获取所有标签 */
export function fetchGetAllTags() {
  return request<Api.SongTag.Tag[]>({ url: '/tags', method: 'GET' });
}

/** 创建标签 */
export function fetchCreateTag(data: Api.SongTag.CreateRequest) {
  return request<Api.SongTag.Tag>({ url: '/tags', method: 'POST', data });
}

/** 更新标签 */
export function fetchUpdateTag(id: number, data: Api.SongTag.UpdateRequest) {
  return request<Api.SongTag.Tag>({ url: `/tags/${id}`, method: 'PUT', data });
}

/** 删除标签 */
export function fetchDeleteTag(id: number) {
  return request<void>({ url: `/tags/${id}`, method: 'DELETE' });
}

/** 批量删除标签 */
export function fetchBatchDeleteTags(ids: number[]) {
  return request<void>({ url: '/tags/batch', method: 'DELETE', data: ids });
}
