declare namespace Api {
  /**
   * namespace Auth
   *
   * backend api module: "auth"
   */
  namespace Auth {
    interface LoginToken {
      accessToken: string;
      refreshToken: string;
      expiresIn: number;
    }

    interface UserInfo {
      userId: number;
      userName: string;
      nickname: string;
      roles: string[];
      avatarUrl: string;
      lastLoginTime: string;
    }
  }
}
