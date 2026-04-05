<script setup lang="ts">
const props = defineProps<{
  text?: string
  speed?: number
  delay?: number
  gap?: number
}>()

const gap = props.gap ?? 50

const textRef = ref<HTMLElement | null>(null)
const textContainerRef = ref<HTMLElement | null>(null)
const scrollWrapperRef = ref<HTMLElement | null>(null)

const isTextOverflowing = ref(false)
const { width: textContainerWidth } = useElementSize(textContainerRef)
const { width: textWidth } = useElementSize(textRef)

// 滚动位置
const currentPos = ref(0)

const { pause, resume } = useRafFn(() => {
  if (!isTextOverflowing.value || !textRef.value) return

  const speed = props.speed ?? 0.5
  const fullWidth = textRef.value.scrollWidth + gap

  // 滚动逻辑
  currentPos.value -= speed
  if (currentPos.value <= -fullWidth) {
    currentPos.value = 0
  }

  // 应用位移
  if (scrollWrapperRef.value) {
    scrollWrapperRef.value.style.transform = `translateX(${currentPos.value}px)`
  }
})

// 一开始暂停
pause()

// 检查是否溢出
const checkTextWidth = () => {
  if (textWidth.value && textContainerWidth.value) {
    isTextOverflowing.value = textWidth.value > textContainerWidth.value
  }
  updateScrollState()
}
function updateScrollState() {
  if (isTextOverflowing.value) {
    startScrollWithDelay()
  } else {
    stopScroll()
  }
}

let scrollTimeoutId: ReturnType<typeof setTimeout> | null = null

// 延迟启动
function startScrollWithDelay() {
  stopScroll()
  scrollTimeoutId = setTimeout(() => {
    currentPos.value = 0
    resume()
  }, props.delay || 3000)
}

// 停止
function stopScroll() {
  pause()
  currentPos.value = 0
  if (scrollTimeoutId) clearTimeout(scrollTimeoutId)
  if (scrollWrapperRef.value) {
    scrollWrapperRef.value.style.transform = 'translateX(0)'
  }
}

// 监听变化
watch(
  () => [props.text, textContainerWidth.value, textWidth.value],
  () => nextTick(checkTextWidth),
)

onMounted(() => nextTick(checkTextWidth))
onUnmounted(stopScroll)
</script>

<template>
  <div ref="textContainerRef" class="text-container overflow-hidden w-full">
    <div ref="scrollWrapperRef" class="scroll-wrapper flex whitespace-nowrap">
      <div ref="textRef" class="text inline-flex items-center whitespace-nowrap">
        <slot>{{ text }}</slot>
      </div>
      <div
        v-if="isTextOverflowing"
        class="text clone inline-flex"
        :style="{ paddingLeft: gap + 'px' }"
      >
        <slot>{{ text }}</slot>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.text-container {
  position: relative;
}
.scroll-wrapper {
  will-change: transform;
  min-width: 100%;
}
</style>
