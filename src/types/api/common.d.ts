export interface ApiResponse<T = any> {
  /** 状态码，200 表示成功 */
  code: number
  /** 提示信息 */
  msg: string
  /** 业务数据 */
  data: T
  /** 时间戳（可选） */
  timestamp?: string
}

// 分页响应
export interface PageResponse<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}
