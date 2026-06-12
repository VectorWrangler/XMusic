import { fetchAgentChat } from '@/service/api/agent'
import { fetchSongById } from '@/service/api/song'
import { useAuthStore } from '@/stores/auth'
import { audioManager } from '@/service/audio-player/AudioManager'

export interface ChatMessage {
  role: 'user' | 'assistant'
  content: string
  timestamp: number
}

/** 从回复文本中解析播放动作，返回 { cleanText, songId } */
export function parsePlayAction(text: string): { cleanText: string; songId: number | null } {
  const match = text.match(/⟦PLAY:(\d+)⟧/)
  if (match) {
    return { cleanText: text.replace(match[0], '').trimEnd(), songId: Number(match[1]) }
  }
  return { cleanText: text, songId: null }
}

const WELCOME_TEXT = `👋 你好！我是 XMusic 音乐助手「小乐」。

我可以帮你：
• 🔍 搜索歌曲、歌手、专辑
• 🎵 查看每日推荐
• 🏠 浏览首页推荐
• 📋 查看你的歌单
• 📝 查看歌词

试试跟我说「推荐一些好听的歌」吧！`

/** 聊天核心逻辑：发送消息、解析动作、控制播放，ChatPanel 和 ChatView 共用 */
export function useChat() {
  const authStore = useAuthStore()

  const messages = ref<ChatMessage[]>([])
  const inputMessage = ref('')
  const isLoading = ref(false)

  function initWelcome() {
    if (messages.value.length === 0) {
      messages.value.push({
        role: 'assistant',
        content: WELCOME_TEXT,
        timestamp: Date.now(),
      })
    }
  }

  /** 构建最近 N 条历史消息（跳过头一条欢迎消息） */
  function buildHistory(): { role: string; content: string }[] {
    return messages.value
      .slice(1)        // 跳过欢迎消息
      .slice(-20)      // 最近 20 条
      .map(m => ({ role: m.role, content: m.content }))
  }

  /** 执行播放动作（获取歌曲详情并调起播放器） */
  async function executePlay(songId: number) {
    try {
      const { data: song, error } = await fetchSongById(songId)
      if (!error && song) {
        audioManager.play(song)
      }
    } catch (e) {
      console.error('播放失败:', e)
    }
  }

  async function sendMessage(): Promise<void> {
    const text = inputMessage.value.trim()
    if (!text || isLoading.value) return

    messages.value.push({ role: 'user', content: text, timestamp: Date.now() })
    inputMessage.value = ''

    isLoading.value = true
    const userIdStr = authStore.userInfo?.userId
    const userId = userIdStr ? Number(userIdStr) : undefined
    const history = buildHistory()
    const { data, error } = await fetchAgentChat(text, history, userId)

    if (error || !data?.reply) {
      messages.value.push({
        role: 'assistant',
        content: '抱歉，我现在无法回答，请稍后再试。😥',
        timestamp: Date.now(),
      })
    } else {
      const { cleanText, songId } = parsePlayAction(data.reply)
      messages.value.push({
        role: 'assistant',
        content: cleanText,
        timestamp: Date.now(),
      })
      if (songId) await executePlay(songId)
    }

    isLoading.value = false
  }

  function handleKeydown(e: KeyboardEvent) {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      sendMessage()
    }
  }

  function clearMessages() {
    messages.value = []
    initWelcome()
  }

  initWelcome()

  return { messages, inputMessage, isLoading, sendMessage, handleKeydown, clearMessages }
}
