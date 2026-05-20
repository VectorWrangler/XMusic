import localforage from 'localforage'
import { LocalforageKeys } from '@/enum'

/** Clear auth storage */
export function clearAuthStorage() {
  localforage.removeItem(LocalforageKeys.AccessToken)
  localforage.removeItem(LocalforageKeys.RefreshToken)
}
