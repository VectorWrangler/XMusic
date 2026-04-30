import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '@/components/global/AppLayout.vue'
import Home from '@/views/home.vue'
import { showLoadingBar } from '@/utils/appEvents'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: AppLayout,
      children: [
        {
          path: '/',
          name: 'home',
          component: Home,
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
          path: 'test',
          name: 'test',
          component: () => import('@/views/test.vue'),
        },
        {
          path: 'theme',
          name: 'theme',
          component: () => import('@/views/theme.vue'),
        },
      ],
    },
  ],
})

router.beforeEach(() => {
  showLoadingBar('start')
})

router.afterEach((to) => {
  showLoadingBar('finish')
})

export default router
