import { useIntersectionObserver } from '@vueuse/core'
import { debounce, throttle } from 'lodash-es'
import { DirectiveBinding } from 'vue'
interface HTMLElementWithDebounce extends HTMLElement {
  _debouncedFn?: EventListener
}

// 防抖指令
export const debounceDirective = {
  mounted(el: HTMLElementWithDebounce, binding: DirectiveBinding) {
    if (typeof binding.value !== 'function') {
      console.warn('v-debounce directive expects a function as the value')
      return
    }

    const delay = binding.arg ? parseInt(binding.arg) : 300
    const debouncedFn = debounce(binding.value, delay, {
      leading: true,
      trailing: false,
    })

    el.addEventListener('click', debouncedFn)
    el._debouncedFn = debouncedFn
  },
  beforeUnmount(el: HTMLElementWithDebounce) {
    if (el._debouncedFn) {
      el.removeEventListener('click', el._debouncedFn)
      delete el._debouncedFn
    }
  },
}