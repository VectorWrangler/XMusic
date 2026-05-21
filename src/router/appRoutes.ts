import { RouteRecordRaw } from 'vue-router'

export const appRoutes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/home.vue'),
  },
  {
    path: 'like',
    name: 'like',
    component: () => import('@/views/liked.vue'),
  },
  {
    path: 'history',
    name: 'history',
    component: () => import('@/views/history.vue'),
  },
  {
    path: 'local',
    name: 'local',
    component: () => import('@/views/local.vue'),
  },
  {
    path: 'theme',
    name: 'theme',
    component: () => import('@/views/theme.vue'),
  },
  {
    path: '/403',
    name: '403',
    component: () => import('@/views/status/403.vue'),
  },
  {
    path: '/404',
    name: '404',
    component: () => import('@/views/status/404.vue'),
  },
]
