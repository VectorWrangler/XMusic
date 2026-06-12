<script setup lang="ts">
import { NScrollbar, NInput, NButton, NSpin, NPopconfirm } from 'naive-ui'
import { useChat } from '@/composables/useChat'
import { renderMarkdown } from '@/utils/markdown'

const {
  messages,
  inputMessage,
  isLoading,
  sendMessage,
  handleKeydown,
  clearMessages,
} = useChat()

const messageListRef = ref<InstanceType<typeof NScrollbar> | null>(null)

// 滚动到底部
async function scrollToBottom() {
  await nextTick()
  messageListRef.value?.scrollTo({ top: 99999, behavior: 'smooth' })
}

const sendAndScroll = async () => {
  await sendMessage()
  await scrollToBottom()
}

watch(() => messages.value.length, async () => {
  await scrollToBottom()
})
</script>

<template>
  <div class="chat-view">
    <!-- 顶部栏 -->
    <div class="chat-topbar">
      <div class="chat-topbar-left">
        <SvgIcon name="Message" :size="22" />
        <span class="chat-topbar-title">XMusic AI 音乐助手</span>
        <span class="chat-topbar-subtitle">小乐 · 支持 Markdown</span>
      </div>
      <div class="chat-topbar-right">
        <NPopconfirm @positive-click="clearMessages">
          <template #trigger>
            <NButton text size="small">
              <template #icon>
                <SvgIcon name="DeleteSweep" :size="18" />
              </template>
              清空对话
            </NButton>
          </template>
          确定要清空所有对话记录吗？
        </NPopconfirm>
      </div>
    </div>

    <!-- 消息区域 -->
    <div class="chat-body">
      <NScrollbar ref="messageListRef" class="chat-messages">
        <div class="chat-messages-inner">
          <div
            v-for="msg in messages"
            :key="msg.timestamp"
            :class="['chat-msg', msg.role]"
          >
            <!-- 用户消息 -->
            <template v-if="msg.role === 'user'">
              <div class="chat-msg-bubble user-bubble">
                {{ msg.content }}
              </div>
              <div class="chat-msg-avatar user-avatar">我</div>
            </template>

            <!-- AI 消息（markdown 渲染） -->
            <template v-else>
              <div class="chat-msg-avatar ai-avatar">🎵</div>
              <div
                class="chat-msg-bubble ai-bubble markdown-body"
                v-html="renderMarkdown(msg.content)"
              />
            </template>
          </div>

          <!-- 加载指示器 -->
          <div v-if="isLoading" class="chat-msg assistant">
            <div class="chat-msg-avatar ai-avatar">🎵</div>
            <div class="chat-msg-bubble ai-bubble loading-bubble">
              <NSpin :size="16" />
              <span>小乐正在思考...</span>
            </div>
          </div>
        </div>
      </NScrollbar>
    </div>

    <!-- 底部输入区 -->
    <div class="chat-footer">
      <div class="chat-input-wrapper">
        <NInput
          v-model:value="inputMessage"
          type="textarea"
          placeholder="输入你想听的歌或想问的问题... (Enter 发送，Shift+Enter 换行)"
          :autosize="{ minRows: 1, maxRows: 4 }"
          :disabled="isLoading"
          size="large"
          round
          @keydown="handleKeydown"
        />
        <NButton
          type="primary"
          :disabled="!inputMessage.trim() || isLoading"
          @click="sendAndScroll"
          size="large"
          round
          class="send-btn"
        >
          <template #icon>
            <SvgIcon name="Right" :size="18" />
          </template>
        </NButton>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chat-view {
  display: flex;
  flex-direction: column;
  height: 100%;
  max-width: 800px;
  margin: 0 auto;
  padding: 0 16px;
}

/* 顶部栏 */
.chat-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
}

.chat-topbar-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chat-topbar-title {
  font-size: 18px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.9);
}

.chat-topbar-subtitle {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
  background: rgba(255, 255, 255, 0.06);
  padding: 2px 10px;
  border-radius: 10px;
}

/* 消息区域 */
.chat-body {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.chat-messages {
  height: 100%;
}

.chat-messages-inner {
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 消息项 */
.chat-msg {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  max-width: 100%;
}

.chat-msg.user {
  flex-direction: row-reverse;
}

.chat-msg-avatar {
  width: 36px;
  height: 36px;
  min-width: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  font-weight: 600;
}

.user-avatar {
  background: var(--primary-hex, #6c5ce7);
  color: white;
}

.ai-avatar {
  background: rgba(255, 255, 255, 0.08);
}

.chat-msg-bubble {
  padding: 14px 18px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.7;
  word-break: break-word;
}

.user-bubble {
  background: var(--primary-hex, #6c5ce7);
  color: white;
  border-bottom-right-radius: 4px;
  max-width: 70%;
  white-space: pre-wrap;
}

.ai-bubble {
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.85);
  border-bottom-left-radius: 4px;
  max-width: 85%;
}

/* Markdown 内容样式 */
.ai-bubble.markdown-body {
  font-size: 14px;
  line-height: 1.75;
}

.ai-bubble.markdown-body :deep(h1),
.ai-bubble.markdown-body :deep(h2),
.ai-bubble.markdown-body :deep(h3) {
  margin: 8px 0 4px;
  color: rgba(255, 255, 255, 0.95);
}

.ai-bubble.markdown-body :deep(h1) { font-size: 1.3em; }
.ai-bubble.markdown-body :deep(h2) { font-size: 1.15em; }
.ai-bubble.markdown-body :deep(h3) { font-size: 1.05em; }

.ai-bubble.markdown-body :deep(p) {
  margin: 4px 0;
}

.ai-bubble.markdown-body :deep(ul),
.ai-bubble.markdown-body :deep(ol) {
  padding-left: 20px;
  margin: 4px 0;
}

.ai-bubble.markdown-body :deep(li) {
  margin: 2px 0;
}

.ai-bubble.markdown-body :deep(code) {
  background: rgba(255, 255, 255, 0.1);
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.9em;
}

.ai-bubble.markdown-body :deep(pre) {
  background: rgba(0, 0, 0, 0.3);
  padding: 12px 16px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 8px 0;
}

.ai-bubble.markdown-body :deep(pre code) {
  background: none;
  padding: 0;
}

.ai-bubble.markdown-body :deep(strong) {
  color: rgba(255, 255, 255, 0.95);
}

.ai-bubble.markdown-body :deep(blockquote) {
  border-left: 3px solid rgba(255, 255, 255, 0.2);
  padding-left: 12px;
  margin: 8px 0;
  color: rgba(255, 255, 255, 0.6);
}

.ai-bubble.markdown-body :deep(a) {
  color: var(--primary-hex, #6c5ce7);
}

.ai-bubble.markdown-body :deep(hr) {
  border: none;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  margin: 12px 0;
}

.ai-bubble.markdown-body :deep(table) {
  border-collapse: collapse;
  margin: 8px 0;
  font-size: 0.9em;
}

.ai-bubble.markdown-body :deep(th),
.ai-bubble.markdown-body :deep(td) {
  border: 1px solid rgba(255, 255, 255, 0.15);
  padding: 6px 10px;
  text-align: left;
}

.ai-bubble.markdown-body :deep(th) {
  background: rgba(255, 255, 255, 0.06);
}

/* 加载气泡 */
.loading-bubble {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.4);
}

/* 底部输入 */
.chat-footer {
  flex-shrink: 0;
  padding: 16px 0 20px;
}

.chat-input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 10px;
}

.chat-input-wrapper :deep(.n-input) {
  flex: 1;
}

.send-btn {
  flex-shrink: 0;
}
</style>
