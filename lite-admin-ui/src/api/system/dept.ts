// ============================================================
// 部门管理 — 类型定义与 API
// ============================================================

import request from '@/utils/request'
import type { R } from '@/api/types'

/** 部门信息 */
export interface SysDept {
  deptId: number
  parentId: number
  ancestors: string
  deptName: string
  orderNum: number
  leader: string
  phone: string
  email: string
  status: string
  delFlag: string
  createBy: string
  createTime: string
  updateBy: string
  updateTime: string
  remark: string
  // 非数据库字段
  children?: SysDept[] | null
}

/** 部门下拉树节点（用于上级部门选择器） */
export interface DeptTreeSelect {
  id: number
  label: string
  children?: DeptTreeSelect[]
}

/** 部门列表查询参数 */
export interface DeptQuery {
  deptName?: string
  status?: string
}

/** 查询部门列表（扁平结构，前端构建树） */
export function listDept(query?: DeptQuery) {
  return request<R<SysDept[]>>({ url: '/system/dept/list', method: 'get', params: query })
}

/** 查询部门树（后端构建） */
export function treeDept() {
  return request<R<SysDept[]>>({ url: '/system/dept/tree', method: 'get' })
}

/** 查询部门详情 */
export function getDept(deptId: number) {
  return request<R<SysDept>>({ url: `/system/dept/${deptId}`, method: 'get' })
}

/** 新增部门 */
export function addDept(data: Partial<SysDept>) {
  return request<R<null>>({ url: '/system/dept', method: 'post', data })
}

/** 修改部门 */
export function updateDept(data: Partial<SysDept>) {
  return request<R<null>>({ url: '/system/dept', method: 'put', data })
}

/** 删除部门 */
export function deleteDept(deptId: number) {
  return request<R<null>>({ url: `/system/dept/${deptId}`, method: 'delete' })
}

/**
 * 将扁平部门列表构建为树形结构。
 * 根节点 parentId = 0；空 children 返回 null（避免 el-table 渲染假箭头）。
 */
export function buildDeptTree(list: SysDept[]): SysDept[] {
  const map = new Map<number, SysDept>()
  const roots: SysDept[] = []
  // 先建索引
  list.forEach(item => {
    map.set(item.deptId, { ...item, children: null as SysDept[] | null })
  })
  // 再挂载子节点
  list.forEach(item => {
    const node = map.get(item.deptId)!
    if (!item.parentId || item.parentId === 0) {
      roots.push(node)
    } else {
      const parent = map.get(item.parentId)
      if (parent) {
        if (!parent.children) parent.children = []
        parent.children.push(node)
      } else {
        // 父节点不在列表中，作为根节点处理
        roots.push(node)
      }
    }
  })
  // 排序
  const sortTree = (nodes: SysDept[]) => {
    nodes.sort((a, b) => (a.orderNum ?? 0) - (b.orderNum ?? 0))
    nodes.forEach(n => { if (n.children && n.children.length) sortTree(n.children) })
  }
  sortTree(roots)
  return roots
}

/**
 * 将部门树转换为下拉树节点结构（用于 el-tree-select）。
 * 含「主类目」根节点（id=0）。
 */
export function deptTreeToSelect(tree: SysDept[]): DeptTreeSelect[] {
  const convert = (nodes: SysDept[]): DeptTreeSelect[] => {
    return nodes.map(n => ({
      id: n.deptId,
      label: n.deptName,
      children: n.children && n.children.length ? convert(n.children) : undefined,
    }))
  }
  return [{ id: 0, label: '主类目', children: convert(tree) }]
}
