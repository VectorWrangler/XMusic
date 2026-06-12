declare namespace Api {
  namespace Auth {
    interface LoginToken {
      accessToken: string
      refreshToken: string
      expiresIn: number
    }

    interface UserInfo {
      userId: string
      userName: string
      nickname: string
      roles: string[]
      avatarUrl?: string
      lastLoginTime?: string
    }
  }
}
