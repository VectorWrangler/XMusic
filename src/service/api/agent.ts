import request from '@/utils/request'

export interface AgentChatRequest {
  message: string
  userId?: number
}

export interface AgentChatResponse {
  reply: string
}

/**
 * 与 XMusic AI 音乐助手对话
 * @param message 用户消息
 * @param userId 当前用户ID（可选）
 */
export function fetchAgentChat(message: string, userId?: number) {
  return request<AgentChatResponse>({
    url: '/agent/chat',
    method: 'POST',
    data: { message, userId } as AgentChatRequest,
  })
}
