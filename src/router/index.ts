import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '@/components/global/AppLayout.vue'
import Home from '@/views/home.vue'
import { showLoadingBar } from '@/utils/appEvents'
import { appRoutes } from '@/router/appRoutes'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: AppLayout,
      children: [...appRoutes],
    },
    {
      path: '/desktop-lyric',
      name: 'desktop-lyric',
      meta: { needApp: true },
      component: () => import('@/views/desktop-lyric.vue'),
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/404',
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
