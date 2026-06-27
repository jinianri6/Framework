import request from '@/utils/request'
import type { R } from './types'

// ---------- 登录相关类型 ----------

export interface LoginParams {
  username: string
  password: string
}

export interface TokenVO {
  token: string
}

export interface UserInfo {
  userId: number
  userName: string
  nickName: string
  avatar: string
  deptId: number
}

export interface LoginUserInfoVO {
  user: UserInfo
  roles: string[]
  permissions: string[]
}

// ---------- 路由相关类型 ----------

export interface RouterMetaVO {
  title: string
  icon: string
  noCache: boolean
  link?: string
}

export interface RouterVO {
  name: string
  path: string
  hidden: boolean
  redirect?: string
  component: string
  children?: RouterVO[]
  meta: RouterMetaVO
}

// ---------- API ----------

/** 登录 */
export function loginApi(data: LoginParams) {
  return request<R<TokenVO>>({ url: '/login', method: 'post', data })
}

/** 退出登录 */
export function logoutApi() {
  return request<R<null>>({ url: '/logout', method: 'post' })
}

/** 获取当前用户信息 */
export function getInfoApi() {
  return request<R<LoginUserInfoVO>>({ url: '/getInfo', method: 'get' })
}

/** 获取用户路由菜单 */
export function getRoutersApi() {
  return request<R<RouterVO[]>>({ url: '/getRouters', method: 'get' })
}
