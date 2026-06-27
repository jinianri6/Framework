// ============================================================
// 用户管理 — 类型定义
// ============================================================

export interface UserInfo {
  userId: number
  deptId: number | null
  userName: string
  nickName: string
  email: string
  phonenumber: string
  sex: string
  avatar: string
  status: string
  delFlag: string
  createBy: string
  createTime: string
  updateBy: string
  updateTime: string
  remark: string
  // 非数据库字段
  deptName?: string
  roles?: SysRole[]
  roleIds?: number[]
}

export interface UserQuery {
  pageNum: number
  pageSize: number
  userName?: string
  phonenumber?: string
  status?: string
  deptId?: number
}

export interface SysRole {
  roleId: number
  roleName: string
  roleKey: string
  roleSort: number
  dataScope: string
  status: string
  delFlag: string
  menuIds?: number[]
}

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
  children?: SysDept[]
}

export interface ChangeStatusParams {
  userId: number
  status: string
}

export interface ResetPwdParams {
  userId: number
  password: string
}
