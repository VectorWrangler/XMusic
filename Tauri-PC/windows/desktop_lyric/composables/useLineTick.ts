/**
 * 桌面歌词行渲染调度器
 *
 * 问题：每个 LyricLine 组件在 onMounted 时各自启动一个 RAF 循环（N 行 = N 个 RAF），
 * 每帧都独立读取 getNowPlayingCurrentMs() 并更新 DOM，产生大量重复计算和 GC 压力。
 *
 * 方案：App.vue 调用 useLineTickProvider 提供一个集中的单 RAF 循环。
 * 各 LyricLine 通过 useLineTick(onTick) 注册回调，由父组件统一调度，
 * N 个 RAF → 1 个 RAF。
 */
import { onMounted, onBeforeUnmount, provide, inject, type InjectionKey } from 'vue'
import { getNowPlayingCurrentMs } from '@windows/shared/useNowPlayingSync'

type TickFn = (currentMs: number) => void

interface LineTickContext {
  register: (fn: TickFn) => void
  unregister: (fn: TickFn) => void
}

const TICK_KEY: InjectionKey<LineTickContext> = Symbol('line-tick')

/**
 * 在桌面歌词根组件（App.vue）中调用一次，启动单 RAF 循环。
 * 通过 provide 向子组件注入 register / unregister。
 */
export function useLineTickProvider(): void {
  const registry = new Set<TickFn>()
  let rafId = 0

  const register = (fn: TickFn): void => {
    registry.add(fn)
  }
  const unregister = (fn: TickFn): void => {
    registry.delete(fn)
  }

  const tick = (): void => {
    const ms = getNowPlayingCurrentMs()
    for (const fn of registry) fn(ms)
    rafId = requestAnimationFrame(tick)
  }

  onMounted(() => {
    rafId = requestAnimationFrame(tick)
  })
  onBeforeUnmount(() => {
    cancelAnimationFrame(rafId)
    registry.clear()
  })

  provide(TICK_KEY, { register, unregister })
}

/**
 * 在 LyricLine 组件中调用，注册 per-frame 更新回调。
 * 若父组件未提供 LineTickContext，自动降级为自身 RAF（独立使用场景）。
 */
export function useLineTick(onTick: TickFn): void {
  const ctx = inject(TICK_KEY, null)

  // 有 provider → 注册到集中 RAF
  if (ctx) {
    onMounted(() => ctx.register(onTick))
    onBeforeUnmount(() => ctx.unregister(onTick))
    return
  }

  // 降级：自身维护 RAF（无 provider 的独立使用场景）
  let rafId = 0
  const tick = (): void => {
    onTick(getNowPlayingCurrentMs())
    rafId = requestAnimationFrame(tick)
  }
  onMounted(() => {
    rafId = requestAnimationFrame(tick)
  })
  onBeforeUnmount(() => {
    cancelAnimationFrame(rafId)
  })
}
