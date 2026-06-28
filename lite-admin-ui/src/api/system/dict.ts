// ============================================================
// 字典管理 — 类型定义与 API（字典类型 + 字典数据）
// ============================================================

import request from '@/utils/request'
import type { R } from '@/api/types'

// ----------------------------
// 字典类型 SysDictType
// ----------------------------

/** 字典类型信息 */
export interface SysDictType {
  dictId: number
  dictName: string
  dictType: string
  status: string
  createBy: string
  createTime: string
  updateBy: string
  updateTime: string
  remark: string
}

/** 字典类型分页查询参数 */
export interface DictTypeQuery {
  pageNum: number
  pageSize: number
  dictName?: string
  dictType?: string
  status?: string
}

/** 分页响应（扁平结构 {code,msg,total,rows}） */
interface PageResult<T> { code: number; msg: string; total: number; rows: T[] }

/** 分页查询字典类型列表 */
export function listDictType(query: DictTypeQuery) {
  return request<PageResult<SysDictType>>({
    url: '/system/dict/type/list', method: 'get', params: query,
  })
}

/** 查询字典类型详情 */
export function getDictType(dictId: number) {
  return request<R<SysDictType>>({ url: `/system/dict/type/${dictId}`, method: 'get' })
}

/** 查询所有字典类型（下拉选项） */
export function optionDictType() {
  return request<R<SysDictType[]>>({ url: '/system/dict/type/optionselect', method: 'get' })
}

/** 新增字典类型 */
export function addDictType(data: Partial<SysDictType>) {
  return request<R<null>>({ url: '/system/dict/type', method: 'post', data })
}

/** 修改字典类型 */
export function updateDictType(data: Partial<SysDictType>) {
  return request<R<null>>({ url: '/system/dict/type', method: 'put', data })
}

/** 删除字典类型 */
export function deleteDictType(dictIds: string) {
  return request<R<null>>({ url: `/system/dict/type/${dictIds}`, method: 'delete' })
}

// ----------------------------
// 字典数据 SysDictData
// ----------------------------

/** 字典数据信息 */
export interface SysDictData {
  dictCode: number
  dictSort: number
  dictLabel: string
  dictValue: string
  dictType: string
  cssClass: string
  listClass: string
  isDefault: string
  status: string
  createBy: string
  createTime: string
  updateBy: string
  updateTime: string
  remark: string
}

/** 字典数据分页查询参数 */
export interface DictDataQuery {
  pageNum: number
  pageSize: number
  dictType?: string
  dictLabel?: string
  status?: string
}

/** 分页查询字典数据列表 */
export function listDictData(query: DictDataQuery) {
  return request<PageResult<SysDictData>>({
    url: '/system/dict/data/list', method: 'get', params: query,
  })
}

/** 查询字典数据详情 */
export function getDictData(dictCode: number) {
  return request<R<SysDictData>>({ url: `/system/dict/data/${dictCode}`, method: 'get' })
}

/** 根据字典类型查询字典数据（用于下拉回显） */
export function getDictDataByType(dictType: string) {
  return request<R<SysDictData[]>>({ url: `/system/dict/data/type/${dictType}`, method: 'get' })
}

/** 新增字典数据 */
export function addDictData(data: Partial<SysDictData>) {
  return request<R<null>>({ url: '/system/dict/data', method: 'post', data })
}

/** 修改字典数据 */
export function updateDictData(data: Partial<SysDictData>) {
  return request<R<null>>({ url: '/system/dict/data', method: 'put', data })
}

/** 删除字典数据 */
export function deleteDictData(dictCodes: string) {
  return request<R<null>>({ url: `/system/dict/data/${dictCodes}`, method: 'delete' })
}
