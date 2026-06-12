import request from '@/utils/request'

export interface AgentChatRequest {
  message: string
  history?: { role: string; content: string }[]
  userId?: number
}

export interface AgentChatResponse {
  reply: string
}

/** 非流式对话，支持传入历史消息实现多轮对话 */
export function fetchAgentChat(
  message: string,
  history: { role: string; content: string }[],
  userId?: number,
) {
  return request<AgentChatResponse>({
    url: '/agent/chat',
    method: 'POST',
    data: { message, history, userId } as AgentChatRequest,
  })
}
