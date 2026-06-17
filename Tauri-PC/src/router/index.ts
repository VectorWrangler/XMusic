import {createRouter, createWebHistory} from 'vue-router'
import {showLoadingBar} from '@/utils/appEvents'
import {inTauri} from '@/utils/env'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/home.vue'),
    },
    {
      path: '/daily-songs',
      name: 'daily-songs',
      component: () => import('@/views/daily-songs.vue'),
    },
    {
      path: '/artist',
      name: 'artist',
      component: () => import('@/views/artist/detail.vue'),
    },
    {
      path: "/playlist",
      name: "playlist",
      beforeEnter: (to, _, next) => {
        if (!to.query.id) next({path: "/403"});
        else next();
      },
      component: () => import("@/views/list/playlist.vue"),
    },
    {
      path: '/like',
      name: 'like',
      component: () => import('@/views/liked.vue'),
    },
    {
      path: '/history',
      name: 'history',
      component: () => import('@/views/history.vue'),
    },
    {
      path: '/local',
      name: 'local',
      component: () => import('@/views/local.vue'),
    },
    {
      path: '/chat',
      name: 'chat',
      component: () => import('@/views/chat/index.vue'),
    },
    {
      path: '/theme',
      name: 'theme',
      component: () => import('@/views/theme.vue'),
    },
    {
      path: '/search',
      name: 'search',
      component: () => import('@/views/search/layout.vue'),
      beforeEnter: (to, _, next) => {
        if (!to.query.keyword) next({path: '/403'})
        else next()
      },
      redirect: '/search/songs',
      children: [
        {
          path: "songs",
          name: "search-songs",
          component: () => import("@/views/search/songs.vue"),
        }
      ]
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
    {
      path: '/:pathMatch(.*)*',
      redirect: '/404',
    },
  ],
})

router.beforeEach((to, from) => {
  if (!inTauri && to.path !== from.path) {
    showLoadingBar('start')
  }
})

router.afterEach((to) => {
  showLoadingBar('finish')
})

export default router
