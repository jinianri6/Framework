import request from '@/utils/request'
import type { R } from '@/api/types'
import type { UserInfo, UserQuery, SysDept, SysRole } from './user'

// 分页响应是扁平结构 {code, msg, total, rows}，不包在 data 里
interface PageResult<T> { code: number; msg: string; total: number; rows: T[] }

/** 分页查询用户列表 */
export function listUser(query: UserQuery) {
  return request<PageResult<UserInfo>>({
    url: '/system/user/list', method: 'get', params: query,
  })
}

/** 查询用户详情 */
export function getUser(userId: number) {
  return request<R<UserInfo>>({ url: `/system/user/${userId}`, method: 'get' })
}

/** 新增用户 */
export function addUser(data: Partial<UserInfo>) {
  return request<R<null>>({ url: '/system/user', method: 'post', data })
}

/** 修改用户 */
export function updateUser(data: Partial<UserInfo>) {
  return request<R<null>>({ url: '/system/user', method: 'put', data })
}

/** 删除用户 */
export function deleteUser(userIds: string) {
  return request<R<null>>({ url: `/system/user/${userIds}`, method: 'delete' })
}

/** 重置密码 */
export function resetUserPwd(data: { userId: number; password: string }) {
  return request<R<null>>({ url: '/system/user/resetPwd', method: 'put', data })
}

/** 修改用户状态 */
export function changeUserStatus(data: { userId: number; status: string }) {
  return request<R<null>>({ url: '/system/user/changeStatus', method: 'put', data })
}

/** 获取部门树 */
export function getDeptTree() {
  return request<R<SysDept[]>>({ url: '/system/dept/tree', method: 'get' })
}

/** 获取角色列表 */
export function listRole() {
  return request<R<SysRole[]>>({ url: '/system/role/list', method: 'get', params: { pageNum: 1, pageSize: 999 } })
}

/** 获取角色选项列表 */
export function getRoleOptions() {
  return request<R<SysRole[]>>({ url: '/system/role/optionselect', method: 'get' })
}
