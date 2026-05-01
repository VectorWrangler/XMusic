/**
 * 所有后端 API响应 类型定义
 */
/** 分页通用参数 */
export interface PaginatingCommonParams {
  /** 当前页码 */
  current: number
  /** 每页条数 */
  size: number
  /** 总条数 */
  total?: number
}

/** 分页响应类型 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

/** 表格通用搜索参数 */
export type CommonSearchParams = Pick<PaginatingCommonParams, 'current' | 'size'>
