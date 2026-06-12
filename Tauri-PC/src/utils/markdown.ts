import MarkdownIt from 'markdown-it'

const md = new MarkdownIt({
  breaks: true,       // 将 \n 转换为 <br>
  linkify: true,      // 自动识别链接
})

/**
 * 将 markdown 文本渲染为 HTML 字符串。
 * 用于独立聊天页面中的富文本展示。
 */
export function renderMarkdown(text: string): string {
  if (!text) return ''
  return md.render(text)
}

/**
 * 剥离 markdown 格式符号，返回纯文本。
 * 用于小窗口聊天面板中的简洁展示。
 */
export function stripMarkdown(text: string): string {
  if (!text) return ''
  return text
    // 标题
    .replace(/^#{1,6}\s+/gm, '')
    // 粗体/斜体
    .replace(/\*{1,3}([^*]+)\*{1,3}/g, '$1')
    // 行内代码
    .replace(/`([^`]+)`/g, '$1')
    // 链接 [text](url)
    .replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')
    // 图片 ![alt](url)
    .replace(/!\[([^\]]*)\]\([^)]+\)/g, '$1')
    // 列表标记
    .replace(/^[\s]*[-*+]\s+/gm, '• ')
    .replace(/^\d+\.\s+/gm, '')
    // 水平线
    .replace(/^[-*_]{3,}\s*$/gm, '')
    // 引用
    .replace(/^>\s+/gm, '')
    // 多余空行（保留单个空行）
    .replace(/\n{3,}/g, '\n\n')
    .trim()
}
