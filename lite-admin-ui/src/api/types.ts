// 后端统一响应格式
export interface R<T> {
  code: number
  msg: string
  data: T
}

// 分页响应
export interface TableDataInfo<T> {
  code: number
  msg: string
  total: number
  rows: T[]
}

// 分页查询参数
export interface PageQuery {
  pageNum: number
  pageSize: number
}
