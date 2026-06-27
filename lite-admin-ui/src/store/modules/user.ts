import { defineStore } from 'pinia'
import { ref } from 'vue'
import { loginApi, logoutApi, getInfoApi } from '@/api/login'
import { setToken, removeToken, getToken } from '@/utils/auth'
import type { UserInfo } from '@/api/login'
import { resetRouter } from '@/router'
import { usePermissionStore } from './permission'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(getToken() || '')
  const name = ref('')
  const avatar = ref('')
  const roles = ref<string[]>([])
  const permissions = ref<string[]>([])
  const userInfo = ref<UserInfo | null>(null)

  /** 登录 */
  async function login(username: string, password: string) {
    const res = await loginApi({ username, password })
    setToken(res.data.token)
    token.value = res.data.token
  }

  /** 获取用户信息 */
  async function getInfo() {
    const res = await getInfoApi()
    const { user, roles: r, permissions: p } = res.data
    userInfo.value = user
    name.value = user.nickName || user.userName
    avatar.value = user.avatar || ''
    roles.value = r
    permissions.value = p
  }

  /** 退出登录 */
  async function logout() {
    try { await logoutApi() } catch { /* ignore */ }
    removeToken()
    token.value = ''
    name.value = ''
    avatar.value = ''
    roles.value = []
    permissions.value = []
    userInfo.value = null
    usePermissionStore().resetRoutes()
    resetRouter()
  }

  return { token, name, avatar, roles, permissions, userInfo, login, getInfo, logout }
})
