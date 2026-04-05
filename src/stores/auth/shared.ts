/** Get token */
export function getToken() {
  return localStorage.getItem('accessToken') || ''
}

/** Clear auth storage */
export function clearAuthStorage() {
  localStorage.remove('accessToken')
  localStorage.remove('refreshToken')
}
