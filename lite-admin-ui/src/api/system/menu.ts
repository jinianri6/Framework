// ============================================================
// 菜单管理 — 类型定义与 API
// ============================================================

import request from '@/utils/request'
import type { R } from '@/api/types'

/** 菜单类型：M 目录 / C 菜单 / F 按钮 */
export type MenuType = 'M' | 'C' | 'F'

/** 菜单信息 */
export interface SysMenu {
  menuId: number
  menuName: string
  parentId: number
  orderNum: number
  path: string
  component: string
  query: string
  isFrame: string
  isCache: string
  menuType: MenuType
  visible: string
  status: string
  perms: string
  icon: string
  createBy: string
  createTime: string
  updateBy: string
  updateTime: string
  remark: string
  // 非数据库字段
  children?: SysMenu[]
}

/** 菜单下拉树节点（用于树形选择器 / 角色分配权限） */
export interface MenuTreeSelect {
  id: number
  label: string
  children?: MenuTreeSelect[]
}

/** 菜单列表查询参数 */
export interface MenuQuery {
  menuName?: string
  status?: string
}

/** 查询菜单列表（扁平结构，前端构建树） */
export function listMenu(query?: MenuQuery) {
  return request<R<SysMenu[]>>({ url: '/system/menu/list', method: 'get', params: query })
}

/** 查询菜单详情 */
export function getMenu(menuId: number) {
  return request<R<SysMenu>>({ url: `/system/menu/${menuId}`, method: 'get' })
}

/** 菜单下拉树（用于上级菜单选择 / 角色分配权限树） */
export function getMenuTreeSelect() {
  return request<R<MenuTreeSelect[]>>({ url: '/system/menu/treeselect', method: 'get' })
}

/** 新增菜单 */
export function addMenu(data: Partial<SysMenu>) {
  return request<R<null>>({ url: '/system/menu', method: 'post', data })
}

/** 修改菜单 */
export function updateMenu(data: Partial<SysMenu>) {
  return request<R<null>>({ url: '/system/menu', method: 'put', data })
}

/** 删除菜单 */
export function deleteMenu(menuId: number) {
  return request<R<null>>({ url: `/system/menu/${menuId}`, method: 'delete' })
}

/**
 * 将扁平菜单列表构建为树形结构。
 * 根节点 parentId = 0；空 children 返回 null（避免 el-table 渲染假箭头）。
 */
export function buildMenuTree(list: SysMenu[]): SysMenu[] {
  const map = new Map<number, SysMenu>()
  const roots: SysMenu[] = []
  // 先建索引
  list.forEach(item => {
    map.set(item.menuId, { ...item, children: null as SysMenu[] | null })
  })
  // 再挂载子节点
  list.forEach(item => {
    const node = map.get(item.menuId)!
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
  const sortTree = (nodes: SysMenu[]) => {
    nodes.sort((a, b) => (a.orderNum ?? 0) - (b.orderNum ?? 0))
    nodes.forEach(n => { if (n.children && n.children.length) sortTree(n.children) })
  }
  sortTree(roots)
  return roots
}
