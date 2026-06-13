import { request } from '@/service/request';

/** 获取用户列表 */
export function fetchGetUserList(params?: Api.SystemManage.UserSearchParams) {
  return request<Api.SystemManage.UserList>({
    url: '/users',
    method: 'GET',
    params
  });
}

/** 更新用户 */
export function fetchUpdateUser(id: number, data: Api.SystemManage.UserPatchRequest) {
  return request<void>({
    url: `/users/${id}`,
    method: 'PATCH',
    data
  });
}

/** 删除用户 */
export function fetchDeleteUser(id: number) {
  return request<void>({
    url: `/users/${id}`,
    method: 'DELETE'
  });
}

/** 批量删除用户 */
export function fetchBatchDeleteUsers(ids: number[]) {
  return request<void>({
    url: '/users/batch',
    method: 'DELETE',
    data: ids
  });
}

/** 获取所有角色 */
export function fetchGetAllRoles() {
  return request<Api.SystemManage.AllRole[]>({
    url: '/roles',
    method: 'GET'
  });
}

/** 创建角色 */
export function fetchCreateRole(data: Api.SystemManage.RoleCreateRequest) {
  return request<Api.SystemManage.AllRole>({
    url: '/roles',
    method: 'POST',
    data
  });
}

/** 更新角色 */
export function fetchUpdateRole(id: number, data: Api.SystemManage.RoleUpdateRequest) {
  return request<void>({
    url: `/roles/${id}`,
    method: 'PUT',
    data
  });
}

/** 删除角色 */
export function fetchDeleteRole(id: number) {
  return request<void>({
    url: `/roles/${id}`,
    method: 'DELETE'
  });
}
