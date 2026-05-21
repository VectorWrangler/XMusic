import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '@/components/global/AppLayout.vue'
import { showLoadingBar, showMessage } from '@/utils/appEvents'
import { appRoutes } from '@/router/appRoutes'
import { inTauri } from '@/utils/env'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: AppLayout,
      children: [...appRoutes],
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
