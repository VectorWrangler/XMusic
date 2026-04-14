import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '@/components/global/AppLayout.vue'
import Home from '@/views/Home.vue'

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
          component: () => import('@/views/Like.vue'),
        },
        {
          path: 'history',
          name: 'history',
          component: () => import('@/views/History.vue'),
        },
        {
          path: 'local',
          name: 'local',
          component: () => import('@/views/Local.vue'),
        },
        {
          path: 'test',
          name: 'test',
          component: ()=> import('@/views/Test.vue')
        },
        {
          path: 'theme',
          name: 'theme',
          component: () => import('@/views/Theme.vue'),
        },
      ],
    },
  ],
})

router.beforeEach(() => {
  window.$loadingBar.start()
})

router.afterEach((to) => {
  window.$loadingBar.finish()
})

export default router
