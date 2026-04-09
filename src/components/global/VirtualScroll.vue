<script setup lang="ts">
import type { NScrollbar } from 'naive-ui'
// VueUse工具：替代原生RAF、原生滚动监听、防抖、元素尺寸监听
import { useScroll, useRafFn, useDebounceFn, useElementSize } from '@vueuse/core'

/**
 * 虚拟滚动组件入参
 * @param items 列表原始数据源
 * @param itemHeight 默认每项预估高度（动态模式初始占位）
 * @param itemFixed 是否固定高度（开启后不测量DOM，性能极致）
 * @param height 容器可视高度（支持数字/字符串）
 * @param paddingBottom 列表底部额外留白高度
 * @param bufferSize 上下缓冲区：额外渲染几条防止快速滚动留白
 * @param defaultScrollIndex 初始化默认滚动到指定索引
 * @param getItemKey 自定义每项唯一key生成规则
 */
interface Props {
  /** 列表项数据 */
  items: any[]
  /** 默认每项高度（用于估算） */
  itemHeight: number
  /** 是否开启定高模式（开启后不进行 DOM 测量，性能更佳） */
  itemFixed?: boolean
  /** 容器高度 */
  height: number | string
  /** 底部内边距 */
  paddingBottom?: number
  /** 缓冲区大小（上下额外渲染的项数） */
  bufferSize?: number
  /** 默认滚动索引 */
  defaultScrollIndex?: number
  /** 获取唯一键的函数 */
  getItemKey?: (item: any, index: number) => string | number
}

// 属性默认值回填
const props = withDefaults(defineProps<Props>(), {
  itemFixed: false,
  bufferSize: 5,
  paddingBottom: 0,
  getItemKey: (item: any, index: number) => {
    return item?.key ?? item?.id ?? index
  },
})

/**
 * 组件抛出事件
 * @scroll 原生滚动事件透传
 * @reachBottom 触底加载触发事件
 */
const emit = defineEmits<{
  (e: 'scroll', event: Event): void
  (e: 'reachBottom'): void
}>()

// DOM引用
const wrapperRef = ref<HTMLElement | null>(null) // 外层容器
const scrollbarRef = ref<InstanceType<typeof NScrollbar> | null>(null) // Naive滚动条实例
const contentRef = ref<HTMLElement | null>(null) // 可见项容器
const itemRefs = ref<HTMLElement[]>([]) // 单条DOM集合

// 监听外层容器可视尺寸
const { height: containerHeight } = useElementSize(wrapperRef)

// ========== 核心数据：动态高度缓存 ==========
/** 存储每一项真实DOM测量后的高度 */
const itemHeights = shallowRef<number[]>([])
/** 存储每一项顶部累积偏移量（用于快速定位） */
const itemTops = shallowRef<number[]>([])

// ========== 渲染区间控制 ==========
/** 当前渲染起始真实索引 */
const actualStartIndex = ref(0)
/** 当前渲染结束真实索引 */
const actualEndIndex = ref(0)

// 容器最终行内样式（适配数字/字符串高度）
const containerHeightStyle = computed(() => {
  return typeof props.height === 'number' ? `${props.height}px` : props.height
})

// 纯数值可视区高度（参与计算）
const viewportHeight = computed(() => {
  if (typeof props.height === 'number') return props.height
  return containerHeight.value || 0
})

/**
 * 初始化高度数组
 * 数据变更时重置预估高度，保留旧测量值减少抖动
 * 定高模式直接跳过
 */
const initializeHeights = () => {
  if (props.itemFixed) return

  const length = props.items.length
  // 如果之前已经有数据，尽量复用，否则重置
  if (itemHeights.value.length !== length) {
    const oldHeights = itemHeights.value
    itemHeights.value = Array.from(
      { length },
      (_, i) => oldHeights[i] || props.itemHeight,
    )
  }
  updateTops()
}

/**
 * 更新累积顶部偏移量
 * @param fromIndex 从指定索引开始重新计算（优化性能，不全局重算）
 */
const updateTops = (fromIndex = 0) => {
  if (props.itemFixed) return

  const heights = itemHeights.value
  const tops =
    itemTops.value.length === heights.length ? itemTops.value : new Array(heights.length)

  // 从变更位置开始计算
  let top = fromIndex > 0 ? tops[fromIndex - 1] + heights[fromIndex - 1] : 0
  for (let i = fromIndex; i < heights.length; i++) {
    tops[i] = top
    top += heights[i]
  }

  itemTops.value = tops
}

/**
 * 列表整体撑开高度
 * 用于滚动条范围适配 + 占位div高度
 */
const totalHeight = computed(() => {
  if (props.itemFixed) {
    return props.items.length * props.itemHeight + props.paddingBottom
  }
  if (itemTops.value.length === 0) return props.paddingBottom
  const lastIndex = itemTops.value.length - 1
  return itemTops.value[lastIndex] + itemHeights.value[lastIndex] + props.paddingBottom
})

/**
 * 核心：计算当前可视区间
 * 根据滚动位置+容器高度，算出需要渲染的起始/结束索引
 * 定高：直接整除计算；动态高：二分查找精准定位
 * @param currentScrollTop 当前滚动距离顶部像素
 */
const calculateVisibleRange = (currentScrollTop: number) => {
  if (props.items.length === 0) {
    actualStartIndex.value = 0
    actualEndIndex.value = -1
    return
  }

  const vHeight = viewportHeight.value
  if (!vHeight) return // 容器高度未就绪

  let startIndex = 0
  let endIndex: number

  if (props.itemFixed) {
    // 定高模式：简单数学计算
    startIndex = Math.floor(currentScrollTop / props.itemHeight)
    const visibleCount = Math.ceil(vHeight / props.itemHeight)
    endIndex = startIndex + visibleCount
  } else {
    // 动态高度模式 - 使用二分查找优化定位速度
    const tops = itemTops.value
    const heights = itemHeights.value
    const len = tops.length

    // 二分查找起始索引
    let lo = 0
    let hi = len - 1
    while (lo <= hi) {
      const mid = (lo + hi) >>> 1
      const bottom = tops[mid] + heights[mid]
      if (bottom > currentScrollTop) {
        startIndex = mid
        hi = mid - 1
      } else {
        lo = mid + 1
      }
    }

    // 二分查找结束索引
    const viewportBottom = currentScrollTop + vHeight
    lo = startIndex
    hi = len - 1
    endIndex = startIndex
    while (lo <= hi) {
      const mid = (lo + hi) >>> 1
      if (tops[mid] <= viewportBottom) {
        endIndex = mid
        lo = mid + 1
      } else {
        hi = mid - 1
      }
    }
  }

  // 叠加缓冲区：上下多渲染几条，快速滚动无留白
  const newStart = Math.max(0, startIndex - props.bufferSize)
  const newEnd = Math.min(props.items.length - 1, endIndex + props.bufferSize)

  if (newStart !== actualStartIndex.value || newEnd !== actualEndIndex.value) {
    actualStartIndex.value = newStart
    actualEndIndex.value = newEnd
  }
}

/**
 * 拖拽场景专用：根据Y轴偏移，命中对应条目+判断在上半区/下半区
 * @param offsetY 相对于列表顶部的像素偏移
 * @returns index:命中索引；position:top/底部插入
 */
const getDropInfoByOffset = (offsetY: number) => {
  const len = props.items.length
  if (len === 0) return { index: 0, position: 'top' }

  if (props.itemFixed) {
    const index = Math.floor(offsetY / props.itemHeight)
    const remainder = offsetY % props.itemHeight
    const position = remainder < props.itemHeight / 2 ? 'top' : 'bottom'
    return { index: Math.max(0, Math.min(index, len - 1)), position }
  }

  const tops = itemTops.value
  const heights = itemHeights.value

  if (offsetY <= 0) return { index: 0, position: 'top' }
  if (offsetY >= tops[len - 1] + heights[len - 1])
    return { index: len - 1, position: 'bottom' }

  let low = 0
  let high = len - 1
  while (low <= high) {
    const mid = (low + high) >>> 1
    const top = tops[mid]
    const bottom = top + heights[mid]

    if (offsetY >= top && offsetY < bottom) {
      const position = offsetY - top < heights[mid] / 2 ? 'top' : 'bottom'
      return { index: mid, position }
    } else if (offsetY < top) {
      high = mid - 1
    } else {
      low = mid + 1
    }
  }
  return { index: len - 1, position: 'bottom' }
}

/**
 * 裁剪原始数据：只返回当前需要渲染的条目
 */
const visibleItems = computed(() => {
  if (actualStartIndex.value > actualEndIndex.value) return []
  return props.items.slice(actualStartIndex.value, actualEndIndex.value + 1)
})

/**
 * 测量真实DOM高度
 * 动态高模式下，渲染后获取实际像素，更新缓存+重新计算累积偏移
 * 容错1px误差，避免频繁刷新
 */
const measureItemHeights = () => {
  if (props.itemFixed) return
  if (!itemRefs.value.length || props.items.length === 0) return

  let hasChanges = false
  itemRefs.value.forEach((el, index) => {
    if (!el) return

    const actualIndex = actualStartIndex.value + index
    if (actualIndex < 0 || actualIndex >= props.items.length) return

    try {
      const height = el.getBoundingClientRect().height

      // 允许 1px 误差，避免频繁更新
      if (height > 0 && Math.abs(height - itemHeights.value[actualIndex]) > 0.5) {
        itemHeights.value[actualIndex] = height
        hasChanges = true
      }
    } catch (error) {
      console.warn('测量项目高度时出错:', error)
    }
  })

  if (hasChanges) {
    triggerRef(itemHeights)
    updateTops()
  }
}

// VueUse：自动监听滚动+RAF执行，替代原生scroll+手写rAF
const scrollElement = computed(() => scrollbarRef.value?.$el ?? null)
const { y: scrollTop } = useScroll(scrollElement, { throttle: 10 })

// VueUse：每一帧自动执行滚动逻辑+触底判断，自动销毁
useRafFn(
  () => {
    calculateVisibleRange(scrollTop.value)

    // 触底检测：距离底部小于50px触发
    const el = scrollbarRef.value?.$el
    if (!el) return
    if (el.scrollHeight - el.scrollTop - el.clientHeight < 50) {
      emit('reachBottom')
    }
  },
  { immediate: true },
)

/**
 * 根据索引获取条目顶部Y偏移（用于transform定位）
 */
const getItemTop = (index: number) => {
  if (props.itemFixed) {
    return index * props.itemHeight
  }
  return itemTops.value[index] || 0
}

/**
 * 防抖测量：避免滚动/数据刷新时频繁DOM重绘
 */
const debouncedMeasure = useDebounceFn(measureItemHeights, 50)

/**
 * 外部调用：滚动到指定索引
 * @param index 目标真实索引
 * @param behavior 滚动动画模式
 */
const scrollToIndex = (index: number, behavior: ScrollBehavior = 'auto') => {
  if (props.items.length === 0) return
  const targetIndex = Math.max(0, Math.min(index, props.items.length - 1))

  let top: number
  if (props.itemFixed) {
    top = targetIndex * props.itemHeight
  } else {
    if (itemTops.value.length <= targetIndex) {
      initializeHeights()
    }
    top = itemTops.value[targetIndex] || 0
  }

  scrollbarRef.value?.scrollTo({ top, behavior })
}

/**
 * 外部调用：直接滚动到指定像素位置
 */
const scrollToPosition = (top: number, behavior: ScrollBehavior = 'auto') => {
  scrollbarRef.value?.scrollTo({ top, behavior })
}

/**
 * 获取当前实时滚动距离顶部像素
 */
const getScrollTop = () => scrollTop.value

// 向外暴露核心方法，父组件可直接调用
defineExpose({
  wrapperRef,
  scrollTo: scrollToPosition,
  scrollToIndex,
  getScrollTop,
  getItemTop,
  getDropInfoByOffset,
  contentRef,
  actualStartIndex,
})

// 监听数据源整体变化：重置高度+重算区间+重新测量
watch(
  () => props.items,
  () => {
    initializeHeights()
    nextTick(debouncedMeasure)
  },
  { deep: false },
)

// 监听数据条数变化：重置高度缓存
watch(
  () => props.items.length,
  () => {
    initializeHeights()
  },
)

// 监听渲染区间变化：动态高模式自动防抖测量DOM
watch(
  () => [actualStartIndex.value, actualEndIndex.value],
  () => nextTick(debouncedMeasure),
  { flush: 'post' },
)

// 挂载初始化：回填高度+默认滚动+首次测量
onMounted(() => {
  initializeHeights()
  nextTick(() => {
    if (props.defaultScrollIndex) {
      scrollToIndex(props.defaultScrollIndex)
    }
    if (!props.itemFixed) measureItemHeights()
  })
})
</script>

<template>
  <div
    ref="wrapperRef"
    class="virtual-scroll-wrapper"
    :style="{ height: containerHeightStyle }"
  >
    <n-scrollbar ref="scrollbarRef" class="custom-virtual-list" style="height: 100%">
      <!-- 占位空间：撑起整个列表真实高度，实现滚动条正常范围 -->
      <div :style="{ height: `${totalHeight}px`, position: 'relative' }">
        <!-- 可见项目容器：绝对定位承载渲染的DOM -->
        <div
          ref="contentRef"
          :style="{
            position: 'absolute',
            top: 0,
            left: 0,
            right: 0,
          }"
        >
          <!-- 单条列表项：绝对定位+位移实现虚拟占位 -->
          <div
            v-for="(item, index) in visibleItems"
            :key="getItemKey?.(item, actualStartIndex + index)"
            ref="itemRefs"
            class="virtual-item"
            :data-index="actualStartIndex + index"
            :style="{
              position: 'absolute',
              top: 0,
              left: 0,
              right: 0,
              transform: `translateY(${getItemTop(actualStartIndex + index)}px)`,
              transition: 'transform 0.3s cubic-bezier(0.25, 0.8, 0.25, 1)',
            }"
          >
            <!-- 插槽向外暴露单条数据+真实索引 -->
            <slot :item="item" :index="actualStartIndex + index" />
          </div>
        </div>
      </div>
    </n-scrollbar>
  </div>
</template>

<style scoped>
.virtual-scroll-wrapper {
  width: 100%;
  contain: layout paint;
  overflow-anchor: none;
}
.custom-virtual-list {
  width: 100%;
}
.virtual-item {
  contain: layout paint;
}
</style>
