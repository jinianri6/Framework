// ============================================================
// 角色管理 — 类型定义与 API
// ============================================================

import request from '@/utils/request'
import type { R } from '@/api/types'

/** 角色信息 */
export interface SysRole {
  roleId: number
  roleName: string
  roleKey: string
  roleSort: number
  dataScope: string
  status: string
  delFlag: string
  createBy: string
  createTime: string
  updateBy: string
  updateTime: string
  remark: string
  // 非数据库字段
  menuIds?: number[]
}

/** 角色分页查询参数 */
export interface RoleQuery {
  pageNum: number
  pageSize: number
  roleName?: string
  roleKey?: string
  status?: string
}

/** 分页响应（扁平结构 {code,msg,total,rows}） */
interface PageResult<T> { code: number; msg: string; total: number; rows: T[] }

/** 分页查询角色列表 */
export function listRole(query: RoleQuery) {
  return request<PageResult<SysRole>>({
    url: '/system/role/list', method: 'get', params: query,
  })
}

/** 查询角色详情 */
export function getRole(roleId: number) {
  return request<R<SysRole>>({ url: `/system/role/${roleId}`, method: 'get' })
}

/** 新增角色 */
export function addRole(data: Partial<SysRole>) {
  return request<R<null>>({ url: '/system/role', method: 'post', data })
}

/** 修改角色 */
export function updateRole(data: Partial<SysRole>) {
  return request<R<null>>({ url: '/system/role', method: 'put', data })
}

/** 删除角色 */
export function deleteRole(roleIds: string) {
  return request<R<null>>({ url: `/system/role/${roleIds}`, method: 'delete' })
}

/** 修改角色状态 */
export function changeRoleStatus(data: { roleId: number; status: string }) {
  return request<R<null>>({ url: '/system/role/changeStatus', method: 'put', data })
}

/** 查询角色已分配的菜单 ID 列表（回显用） */
export function getRoleMenuIds(roleId: number) {
  return request<R<number[]>>({ url: `/system/role/authMenu/${roleId}`, method: 'get' })
}

/** 分配角色菜单权限 */
export function assignRoleMenu(data: { roleId: number; menuIds: number[] }) {
  return request<R<null>>({ url: '/system/role/authMenu', method: 'put', data })
}
