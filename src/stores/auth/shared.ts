import localforage from 'localforage'
import { LocalforageKeys } from '@/enum'

/** Get token */
export function getToken() {
  return localforage.getItem(LocalforageKeys.AccessToken) || ''
}

/** Clear auth storage */
export function clearAuthStorage() {
  localforage.removeItem(LocalforageKeys.AccessToken)
  localforage.removeItem(LocalforageKeys.RefreshToken)
}
