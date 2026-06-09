import { fetchAgentChat } from '@/service/api/agent'
import { useAuthStore } from '@/stores/auth'

export interface ChatMessage {
  role: 'user' | 'assistant'
  content: string
  timestamp: number
}

const WELCOME_TEXT = `👋 你好！我是 XMusic 音乐助手「小乐」。

我可以帮你：
• 🔍 搜索歌曲、歌手、专辑
• 🎵 查看每日推荐
• 🏠 浏览首页推荐
• 📋 查看你的歌单
• 📝 查看歌词

试试跟我说「推荐一些好听的歌」吧！`

/**
 * 聊天核心逻辑（状态 + 发送消息）。
 * ChatPanel 和 ChatView 共用。
 */
export function useChat() {
  const authStore = useAuthStore()

  const messages = ref<ChatMessage[]>([])
  const inputMessage = ref('')
  const isLoading = ref(false)

  // 初始化欢迎消息
  function initWelcome() {
    if (messages.value.length === 0) {
      messages.value.push({
        role: 'assistant',
        content: WELCOME_TEXT,
        timestamp: Date.now(),
      })
    }
  }

  // 发送消息
  async function sendMessage(): Promise<void> {
    const text = inputMessage.value.trim()
    if (!text || isLoading.value) return

    messages.value.push({
      role: 'user',
      content: text,
      timestamp: Date.now(),
    })
    inputMessage.value = ''

    isLoading.value = true
    const userIdStr = authStore.userInfo?.userId
    const userId = userIdStr ? Number(userIdStr) : undefined
    const { data, error } = await fetchAgentChat(text, userId)

    if (error || !data?.reply) {
      messages.value.push({
        role: 'assistant',
        content: '抱歉，我现在无法回答，请稍后再试。😥',
        timestamp: Date.now(),
      })
    } else {
      messages.value.push({
        role: 'assistant',
        content: data.reply,
        timestamp: Date.now(),
      })
    }

    isLoading.value = false
  }

  // 回车发送（shift+enter 换行）
  function handleKeydown(e: KeyboardEvent) {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      sendMessage()
    }
  }

  // 清空对话
  function clearMessages() {
    messages.value = []
    initWelcome()
  }

  initWelcome()

  return {
    messages,
    inputMessage,
    isLoading,
    sendMessage,
    handleKeydown,
    clearMessages,
  }
}
