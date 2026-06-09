<script setup lang="ts">
import { NScrollbar, NInput, NButton, NSpin } from 'naive-ui'
import { useChat } from '@/composables/useChat'
import { stripMarkdown } from '@/utils/markdown'
import { usePlayStore, useUIStore } from '@/stores'

const { messages, inputMessage, isLoading, sendMessage, handleKeydown } = useChat()
const playStore = usePlayStore()
const uiStore = useUIStore()

const isOpen = ref(false)
const messageListRef = ref<InstanceType<typeof NScrollbar> | null>(null)

// 播放栏显示时上移，避免被遮挡
const playerOffset = computed(() =>
  (uiStore.showPlayBar && playStore.isHasPlayer) ? 80 : 0
)

// 滚动到底部
async function scrollToBottom() {
  await nextTick()
  messageListRef.value?.scrollTo({ top: 99999, behavior: 'smooth' })
}

// 发送后滚动
const originalSend = sendMessage
const sendAndScroll = async () => {
  await originalSend()
  await scrollToBottom()
}

// 打开面板时滚动到底部
watch(isOpen, async (val) => {
  if (val) await scrollToBottom()
})

// 监听新消息滚动
watch(() => messages.value.length, async () => {
  await scrollToBottom()
})
</script>

<template>
  <!-- 入口按钮 -->
  <Transition name="chat-fade">
    <button
      v-if="!isOpen"
      class="chat-trigger-btn"
      :style="{ bottom: `${100 + playerOffset}px` }"
      @click="isOpen = true"
      title="XMusic 音乐助手"
    >
      <SvgIcon name="Message" :size="24" />
      <span class="chat-trigger-label">AI</span>
    </button>
  </Transition>

  <!-- 聊天面板 -->
  <Transition name="chat-slide">
    <div
      v-if="isOpen"
      class="chat-panel"
      :style="{ bottom: `${90 + playerOffset}px`, maxHeight: `calc(100vh - ${120 + playerOffset}px)` }"
    >
      <!-- 头部 -->
      <div class="chat-header">
        <div class="chat-header-left">
          <SvgIcon name="Message" :size="18" />
          <span class="chat-title">XMusic 音乐助手</span>
          <span class="chat-subtitle">小乐</span>
        </div>
        <div class="chat-header-right">
          <NButton
            text
            size="small"
            title="打开独立窗口"
            @click="$router.push({ name: 'chat' })"
          >
            <template #icon>
              <SvgIcon name="Expand" :size="16" />
            </template>
          </NButton>
          <NButton
            text
            size="small"
            @click="isOpen = false"
          >
            <template #icon>
              <SvgIcon name="Close" :size="16" />
            </template>
          </NButton>
        </div>
      </div>

      <!-- 消息列表 -->
      <NScrollbar ref="messageListRef" class="chat-messages">
        <div class="chat-messages-inner">
          <TransitionGroup name="msg-fade">
            <div
              v-for="msg in messages"
              :key="msg.timestamp"
              :class="['chat-msg', msg.role]"
            >
              <div class="chat-msg-avatar">
                <span v-if="msg.role === 'user'">我</span>
                <span v-else>🎵</span>
              </div>
              <div class="chat-msg-bubble">
                {{ msg.role === 'assistant' ? stripMarkdown(msg.content) : msg.content }}
              </div>
            </div>
          </TransitionGroup>

          <!-- 加载指示器 -->
          <div v-if="isLoading" class="chat-msg assistant">
            <div class="chat-msg-avatar">
              <span>🎵</span>
            </div>
            <div class="chat-msg-bubble loading-bubble">
              <NSpin :size="16" />
              <span class="loading-text">小乐正在思考...</span>
            </div>
          </div>
        </div>
      </NScrollbar>

      <!-- 输入区 -->
      <div class="chat-input-area">
        <NInput
          v-model:value="inputMessage"
          type="textarea"
          placeholder="输入你想听的歌或想问的问题..."
          :autosize="{ minRows: 1, maxRows: 3 }"
          :disabled="isLoading"
          @keydown="handleKeydown"
        />
        <NButton
          type="primary"
          :disabled="!inputMessage.trim() || isLoading"
          @click="sendAndScroll"
          class="send-btn"
        >
          发送
        </NButton>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
/* 入口按钮 */
.chat-trigger-btn {
  position: fixed;
  bottom: 100px;
  right: 24px;
  z-index: 100;
  width: 52px;
  height: 52px;
  border-radius: 50%;
  border: none;
  background: var(--primary-hex, #6c5ce7);
  color: white;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  transition: transform 0.2s, box-shadow 0.2s;
  user-select: none;
}

.chat-trigger-btn:hover {
  transform: scale(1.08);
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.4);
}

.chat-trigger-btn:active {
  transform: scale(0.96);
}

.chat-trigger-label {
  font-size: 10px;
  font-weight: 700;
  line-height: 1;
  margin-top: -2px;
}

/* 聊天面板 */
.chat-panel {
  position: fixed;
  bottom: 90px;
  right: 24px;
  z-index: 99;
  width: 380px;
  height: 520px;
  max-height: calc(100vh - 120px);
  border-radius: 16px;
  background: var(--surface-container-hex, #1e1e2e);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  backdrop-filter: blur(20px);
}

/* 头部 */
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
}

.chat-header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.chat-header-right {
  display: flex;
  align-items: center;
  gap: 4px;
}

.chat-title {
  font-size: 15px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.9);
}

.chat-subtitle {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
  background: rgba(255, 255, 255, 0.06);
  padding: 1px 8px;
  border-radius: 10px;
}

/* 消息列表 */
.chat-messages {
  flex: 1;
  min-height: 0;
}

.chat-messages-inner {
  padding: 12px 12px 8px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 消息项 */
.chat-msg {
  display: flex;
  gap: 8px;
  align-items: flex-start;
}

.chat-msg.user {
  flex-direction: row-reverse;
}

.chat-msg-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  flex-shrink: 0;
  font-weight: 600;
}

.chat-msg.user .chat-msg-avatar {
  background: var(--primary-hex, #6c5ce7);
  color: white;
}

.chat-msg.assistant .chat-msg-avatar {
  background: rgba(255, 255, 255, 0.08);
  color: white;
}

.chat-msg-bubble {
  max-width: 75%;
  padding: 10px 14px;
  border-radius: 14px;
  font-size: 13px;
  line-height: 1.55;
  white-space: pre-wrap;
  word-break: break-word;
}

.chat-msg.user .chat-msg-bubble {
  background: var(--primary-hex, #6c5ce7);
  color: white;
  border-bottom-right-radius: 4px;
}

.chat-msg.assistant .chat-msg-bubble {
  background: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.85);
  border-bottom-left-radius: 4px;
}

/* 加载气泡 */
.loading-bubble {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.45) !important;
}

.loading-text {
  font-size: 12px;
}

/* 输入区 */
.chat-input-area {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  padding: 10px 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
}

.chat-input-area :deep(.n-input) {
  flex: 1;
}

.send-btn {
  flex-shrink: 0;
  height: 34px;
}

/* 过渡动画 */
.chat-fade-enter-active,
.chat-fade-leave-active {
  transition: opacity 0.2s, transform 0.2s;
}

.chat-fade-enter-from,
.chat-fade-leave-to {
  opacity: 0;
  transform: scale(0.85);
}

.chat-slide-enter-active,
.chat-slide-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.chat-slide-enter-from,
.chat-slide-leave-to {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

.msg-fade-enter-active {
  transition: all 0.25s ease-out;
}

.msg-fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
</style>
