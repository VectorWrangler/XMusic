import { createApp } from 'vue'
import App from './App.vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import router from '@/router'
import '@/style/main.scss'
import '@/style/animate.scss'
import { debounceDirective } from '@/directives/debounce'
import { devOnlyDirective } from '@/directives/devonly'

const app = createApp(App)
const pinia = createPinia()

pinia.use(piniaPluginPersistedstate)

app.use(pinia)
app.use(router)
app.directive('debounce', debounceDirective)
app.directive('devOnly', devOnlyDirective)

app.mount('#app')
