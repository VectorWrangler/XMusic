import { Directive, DirectiveBinding } from 'vue'

interface HTMLElementWithDevOnly extends HTMLElement {
  _devOnlyOriginalDisplay?: string
}

// 判断是否为开发环境
const isDev = process.env.NODE_ENV === 'development'

export const devOnlyDirective: Directive = {
  // Vue 3 钩子：元素挂载时
  mounted(el: HTMLElementWithDevOnly, binding: DirectiveBinding) {
    const value = binding.value
    const modifiers = binding.modifiers

    // 如果不是开发环境
    if (!isDev) {
      // 根据修饰符处理
      if (modifiers.remove) {
        // 完全移除元素
        el.remove()
        return
      } else if (modifiers.hide) {
        // 隐藏元素
        el.style.display = 'none'
        return
      } else if (modifiers.disable) {
        // 禁用元素
        el.setAttribute('disabled', 'true')
        el.style.opacity = '0.5'
        el.style.pointerEvents = 'none'
        return
      } else {
        // 默认行为：移除元素
        el.remove()
        return
      }
    }

    // 开发环境下的处理
    // 保存原始样式
    el._devOnlyOriginalDisplay = el.style.display

    // 执行回调函数（如果有）
    if (typeof value === 'function') {
      value(el, true) // 传入 true 表示是开发环境
    }
  },

  // Vue 3 钩子：更新时
  updated(el: HTMLElementWithDevOnly, binding: DirectiveBinding) {
    if (!isDev && (binding.modifiers.hide || binding.modifiers.disable)) {
      if (binding.modifiers.hide) {
        el.style.display = 'none'
      }
      if (binding.modifiers.disable) {
        el.setAttribute('disabled', 'true')
      }
    }
  },

  // Vue 3 钩子：卸载时清理
  beforeUnmount(el: HTMLElementWithDevOnly) {
    if (el._devOnlyOriginalDisplay) {
      el.style.display = el._devOnlyOriginalDisplay
    }
  },
}
