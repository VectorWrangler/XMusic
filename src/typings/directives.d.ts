// src/types/directives.d.ts
import type { Directive } from 'vue'

// 定义 DevOnly 指令的值类型
export type DevOnlyDirectiveValue =
  | ((el: HTMLElement, isDev: boolean) => void)
  | undefined

// 定义 DevOnly 修饰符类型
export interface DevOnlyModifiers {
  remove?: boolean
  hide?: boolean
  disable?: boolean
}

// 定义 Debounce 指令的值类型（必须是函数）
export type DebounceDirectiveValue = (...args: any[]) => any

// 定义 Debounce 配置选项（扩展用）
export interface DebounceOptions {
  delay?: number
  leading?: boolean
  trailing?: boolean
}

declare module 'vue' {
  export interface GlobalDirectives {
    /**
     * 开发环境专用指令
     * 只在开发环境显示，生产环境自动移除/隐藏/禁用
     *
     * @example
     * 默认：生产环境移除
     * <div v-dev-only>调试面板</div>
     *
     * @example
     * 生产环境隐藏
     * <div v-dev-only.hide>调试面板</div>
     *
     * @example
     * 生产环境禁用
     * <button v-dev-only.disable>测试按钮</button>
     *
     * @example
     * 带回调函数
     * <div v-dev-only="(el, isDev) => console.log(isDev)">调试面板</div>
     */
    vDevOnly: Directive<HTMLElement, DevOnlyDirectiveValue>

    /**
     * 防抖指令
     * 点击元素时防抖执行绑定的函数
     *
     * @param handler 要执行的函数
     * @param arg 延迟时间（毫秒），默认 300ms
     *
     * @example
     * 基础用法：300ms 防抖
     * <button v-debounce="handleClick">点击</button>
     *
     * @example
     * 自定义延迟时间：500ms
     * <button v-debounce:500="handleClick">点击</button>
     */
    vDebounce: Directive<HTMLElement, DebounceDirectiveValue>
  }
}

declare module '@vue/runtime-dom' {
  export interface HTMLAttributes {
    'v-dev-only'?: DevOnlyDirectiveValue
    'v-debounce'?: DebounceDirectiveValue
  }
}
