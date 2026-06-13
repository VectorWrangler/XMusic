declare namespace Api {
  namespace SystemManage {
    /** 用户状态 */
    type UserStatus = 'normal' | 'disabled' | 'banned' | 'cancelled';

    /** 用户实体 */
    interface User {
      /** 用户ID */
      id: number;
      /** 用户名 */
      username: string;
      /** 昵称 */
      nickname: string | null;
      /** 头像URL */
      avatarUrl: string;
      /** 用户状态 */
      status: UserStatus;
      /** 邮箱 */
      email: string;
      /** 用户角色代码集合 */
      roleCodes: string[];
      /** 注册时间 */
      registerTime: string;
      /** 最后登录时间 */
      lastLoginTime: string | null;
    }

    /** 角色实体 */
    interface Role {
      id: number;
      name: string;
      code: string;
      createBy: string;
      createTime: string;
      updateBy: string;
      updateTime: string;
      status: string | null;
    }

    type AllRole = Pick<Role, 'id' | 'name' | 'code'>;

    /** 用户查询参数 */
    type UserSearchParams = CommonType.RecordNullable<
      Pick<User, 'username' | 'nickname' | 'email' | 'status'> & Common.CommonSearchParams
    >;

    /** 用户列表响应 */
    type UserList = Common.PaginatingQueryRecord<User>;

    /** 用户更新请求 */
    interface UserPatchRequest {
      username?: string | null;
      nickname?: string | null;
      email?: string | null;
      status?: UserStatus | null;
      roleCodes?: string[] | null;
    }

    /** 创建角色请求 */
    interface RoleCreateRequest {
      name: string;
      code: string;
    }

    /** 更新角色请求 */
    interface RoleUpdateRequest {
      name: string;
    }
  }
}
