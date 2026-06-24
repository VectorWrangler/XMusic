<script setup lang="ts">
import {ref, nextTick, watch} from 'vue'
import {NScrollbar, NInput, NButton, NSpin, NPopconfirm} from 'naive-ui'
import {useChat} from '@/composables/useChat'
import {renderMarkdown} from '@/utils/markdown'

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
  messageListRef.value?.scrollTo({top: 99999, behavior: 'smooth'})
}

const sendAndScroll = async () => {
  await sendMessage()
  await scrollToBottom()
}

watch(() => messages.value.length, async () => {
  await scrollToBottom()
})

// 流式输出实时滚动
watch(() => messages.value[messages.value.length - 1]?.content, async () => {
  await scrollToBottom()
})
</script>

<template>
  <div class="chat-view">
    <!-- 顶部栏 -->
    <div class="chat-topbar">
      <div class="chat-topbar-left">
        <SvgIcon name="Message" :size="22"/>
        <span class="chat-topbar-title">XMusic AI 音乐助手</span>
        <span class="chat-topbar-subtitle">小乐</span>
      </div>
      <div class="chat-topbar-right">
        <NPopconfirm @positive-click="clearMessages">
          <template #trigger>
            <NButton text size="small">
              <template #icon>
                <SvgIcon name="DeleteSweep" :size="18"/>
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
            </template>

            <!-- AI 消息 markdown渲染 -->
            <template v-else>
              <div
                  class="chat-msg-bubble ai-bubble markdown-body"
                  v-html="renderMarkdown(msg.content)"
              />
            </template>
          </div>

          <!-- 加载指示器 -->
          <div v-if="isLoading" class="chat-msg assistant">
            <div class="chat-msg-bubble ai-bubble loading-bubble">
              <NSpin :size="16"/>
              <span>小乐正在思考...</span>
            </div>
          </div>
        </div>
      </NScrollbar>
    </div>

    <!-- 底部输入区 -->
    <div class="chat-footer">
      <!-- 移除round 用样式强制圆角 -->
      <n-input
          v-model:value="inputMessage"
          type="textarea"
          :input-props="{ autocomplete: 'off' }"
          placeholder="输入你想听的歌或想问的问题... (Enter 发送，Shift+Enter 换行)"
          :autosize="{ minRows: 1, maxRows: 4 }"
          class="chat-input"
          clearable
          round
          :disabled="isLoading"
          @keydown.enter="handleKeydown"
      />
      <n-button
          type="primary"
          :disabled="!inputMessage.trim() || isLoading"
          @click="sendAndScroll"
          size="large"
          round
          class="send-btn"
      >
        <template #icon>
          <SvgIcon name="Right" :size="18"/>
        </template>
      </n-button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.chat-view {
  display: flex;
  flex-direction: column;
  height: 100%;
  max-width: 75%;
  margin: 0 auto;
  padding: 0 16px;
  position: relative;
  overflow: hidden;
}

// 顶部栏
.chat-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;

  &-left {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  &-title {
    font-size: 18px;
    font-weight: 700;
    color: rgba(255, 255, 255, 0.9);
  }

  &-subtitle {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.35);
    background: rgba(255, 255, 255, 0.06);
    padding: 2px 10px;
    border-radius: 10px;
  }
}

// 消息区域
.chat-body {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.chat-messages {
  height: 100%;

  &-inner {
    padding: 20px 0 100px;
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
}

// 消息项
.chat-msg {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  max-width: 100%;

  &.user {
    flex-direction: row-reverse;
  }
}

// 基础统一气泡
.chat-msg-bubble {
  padding: 14px 18px;
  border-radius: 24px;
  font-size: 14px;
  line-height: 1.7;
  word-break: break-word;
  box-sizing: border-box;
}

// 用户气泡
.user-bubble {
  background: rgba(114, 46, 209, 0.85);
  color: #ffffff;
  border-top-right-radius: 8px;
  max-width: 70%;
  white-space: pre-wrap;
  transition: background 0.2s;

  &:hover {
    background: rgba(114, 46, 209, 0.95);
  }
}

// AI 暗色气泡
.ai-bubble {
  background: rgba(23, 23, 26, 0.65);
  color: rgba(229, 230, 235, 0.9);
  border-top-left-radius: 8px;
  max-width: 85%;
  border: 1px solid rgba(47, 48, 51, 0.5);

  &.markdown-body {
    font-size: 14px;
    line-height: 1.75;

    :deep() {
      h1, h2, h3 {
        margin: 8px 0 4px;
        color: rgba(255, 255, 255, 0.95);
      }

      h1 {
        font-size: 1.3em;
      }

      h2 {
        font-size: 1.15em;
      }

      h3 {
        font-size: 1.05em;
      }

      p {
        margin: 4px 0;
      }

      ul, ol {
        padding-left: 20px;
        margin: 4px 0;
      }

      li {
        margin: 2px 0;
      }

      code {
        background: rgba(255, 255, 255, 0.1);
        padding: 2px 6px;
        border-radius: 4px;
        font-size: 0.9em;
      }

      pre {
        background: rgba(0, 0, 0, 0.3);
        padding: 12px 16px;
        border-radius: 8px;
        overflow-x: auto;
        margin: 8px 0;

        code {
          background: none;
          padding: 0;
        }
      }

      strong {
        color: rgba(255, 255, 255, 0.95);
      }

      blockquote {
        border-left: 3px solid rgba(255, 255, 255, 0.2);
        padding-left: 12px;
        margin: 8px 0;
        color: rgba(255, 255, 255, 0.6);
      }

      a {
        color: var(--primary-hex, #6c5ce7);
      }

      hr {
        border: none;
        border-top: 1px solid rgba(255, 255, 255, 0.1);
        margin: 12px 0;
      }

      table {
        border-collapse: collapse;
        margin: 8px 0;
        font-size: 0.9em;
      }

      th, td {
        border: 1px solid rgba(255, 255, 255, 0.15);
        padding: 6px 10px;
        text-align: left;
      }

      th {
        background: rgba(255, 255, 255, 0.06);
      }
    }
  }
}

// 加载气泡
.loading-bubble {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(229, 230, 235, 0.9);
}

// 底部输入悬浮栏
.chat-footer {
  position: absolute;
  display: flex;
  align-items: flex-end;
  gap: 10px;
  bottom: 0;
  left: 16px;
  right: 16px;
  padding: 12px 0 16px;
  z-index: 10;
}

.chat-input {
  flex: 1;
  border-radius: 50px;
  overflow: hidden;

  :deep(.n-input__textarea) {
        border-radius: 50px;
  }
  :deep(.n-input__textarea-el) {
    padding: 6px 6px;
  }
  :deep(.n-input__placeholder) {
    padding: 6px 6px;
  }
}

.send-btn {
  flex-shrink: 0;
}
</style>