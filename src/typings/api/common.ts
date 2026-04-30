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

/** 分页查询列表数据的通用参数 */
export interface PaginatingQueryRecord<T = any> extends PaginatingCommonParams {
  /** 总页数 */
  pages: number
  /** 数据列表 */
  records: T[]
}

/** 表格通用搜索参数 */
export type CommonSearchParams = Pick<PaginatingCommonParams, 'current' | 'size'>
