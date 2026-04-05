import request from '@/utils/request'

/**
 * Login
 *
 * @param identifier 用户凭证，用户名或邮箱
 * @param password 密码（与验证码二选一）
 * @param code 验证码
 */
export function fetchLogin(identifier: string, password?: string, code?: string) {
  return request<Api.Auth.LoginToken>({
    url: '/auth/login',
    method: 'POST',
    data: { identifier, password, code },
  })
}

/** 获取用户信息 */
export function fetchGetUserInfo() {
  return request<Api.Auth.UserInfo>({
    url: '/auth/getUserInfo',
    method: 'GET',
  })
}

export function fetchSendCode(email: string, type: string) {
  return request({
    url: '/auth/code',
    method: 'post',
    data: { email, type },
  })
}

// 注册
export function fetchRegister(email: string, code: string, password: string) {
  return request({
    url: '/auth/register',
    method: 'post',
    data: { email, code, password },
  })
}

/**
 * Refresh token
 *
 * @param refreshToken Refresh token
 */
export function fetchRefreshToken(refreshToken: string) {
  return request<Api.Auth.LoginToken>({
    url: '/auth/refresh',
    method: 'post',
    data: { refreshToken },
  })
}
