// ============================================================
// 日志管理 — 类型定义与 API（操作日志 + 登录日志）
// ============================================================

import request from '@/utils/request'
import type { R } from '@/api/types'

// ----------------------------
// 操作日志 SysOperLog
// ----------------------------

/** 操作日志信息 */
export interface SysOperLog {
  operId: number
  title: string
  businessType: number
  method: string
  requestMethod: string
  operatorType: number
  operName: string
  deptName: string
  operUrl: string
  operIp: string
  operLocation: string
  operParam: string
  jsonResult: string
  status: number
  errorMsg: string
  operTime: string
}

/** 操作日志分页查询参数 */
export interface OperLogQuery {
  pageNum: number
  pageSize: number
  title?: string
  operName?: string
  businessType?: number
  status?: number
  requestMethod?: string
  beginTime?: string
  endTime?: string
}

/** 分页响应（扁平结构 {code,msg,total,rows}） */
interface PageResult<T> { code: number; msg: string; total: number; rows: T[] }

/** 分页查询操作日志列表 */
export function listOperLog(query: OperLogQuery) {
  return request<PageResult<SysOperLog>>({
    url: '/system/operlog/list', method: 'get', params: query,
  })
}

/** 删除操作日志（支持批量，逗号分隔） */
export function deleteOperLog(operIds: string) {
  return request<R<null>>({ url: `/system/operlog/${operIds}`, method: 'delete' })
}

/** 清空操作日志 */
export function cleanOperLog() {
  return request<R<null>>({ url: '/system/operlog/clean', method: 'delete' })
}

// ----------------------------
// 登录日志 SysLogininfor
// ----------------------------

/** 登录日志信息 */
export interface SysLogininfor {
  infoId: number
  userName: string
  ipaddr: string
  loginLocation: string
  browser: string
  os: string
  status: string
  msg: string
  loginTime: string
}

/** 登录日志分页查询参数 */
export interface LogininforQuery {
  pageNum: number
  pageSize: number
  userName?: string
  ipaddr?: string
  status?: string
  beginTime?: string
  endTime?: string
}

/** 分页查询登录日志列表 */
export function listLogininfor(query: LogininforQuery) {
  return request<PageResult<SysLogininfor>>({
    url: '/system/logininfor/list', method: 'get', params: query,
  })
}

/** 删除登录日志（支持批量，逗号分隔） */
export function deleteLogininfor(infoIds: string) {
  return request<R<null>>({ url: `/system/logininfor/${infoIds}`, method: 'delete' })
}

/** 清空登录日志 */
export function cleanLogininfor() {
  return request<R<null>>({ url: '/system/logininfor/clean', method: 'delete' })
}

// ----------------------------
// 业务类型 / 状态枚举映射
// ----------------------------

/** 操作日志业务类型枚举 */
export const BUSINESS_TYPE_MAP: Record<number, string> = {
  0: '其它', 1: '新增', 2: '修改', 3: '删除', 4: '授权',
  5: '导出', 6: '导入', 7: '强退', 8: '生成代码', 9: '清空数据',
}

/** 操作日志业务类型标签颜色 */
export const BUSINESS_TYPE_TAG: Record<number, '' | 'success' | 'warning' | 'info' | 'danger' | 'primary'> = {
  0: 'info',
  1: 'success',
  2: 'warning',
  3: 'danger',
  4: 'primary',
  5: 'warning',
  6: 'warning',
  7: 'danger',
  8: 'info',
  9: 'danger',
}
