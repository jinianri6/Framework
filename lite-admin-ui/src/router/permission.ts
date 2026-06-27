import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/store/modules/user'
import { usePermissionStore } from '@/store/modules/permission'
import type { Router } from 'vue-router'

NProgress.configure({ showSpinner: false })

/** 路由白名单（无需登录即可访问） */
const whiteList = ['/login', '/404']

export function setupPermissionGuard(router: Router) {
  router.beforeEach(async (to, _from, next) => {
    NProgress.start()

    const hasToken = getToken()

    if (hasToken) {
      if (to.path === '/login') {
        next({ path: '/' })
        NProgress.done()
      } else {
        const userStore = useUserStore()
        const permissionStore = usePermissionStore()

        if (userStore.userInfo) {
          // 已有用户信息 → 直接放行
          next()
          NProgress.done()
        } else {
          try {
            // 没有用户信息 → 拉取并生成动态路由
            await userStore.getInfo()
            await permissionStore.generateRoutes()
            // 动态路由已添加，重放当前导航
            next({ ...to, replace: true })
          } catch {
            // 获取信息失败（Token 过期等）→ 退回登录
            userStore.logout()
            next(`/login?redirect=${to.path}`)
          } finally {
            NProgress.done()
          }
        }
      }
    } else {
      // 无 Token
      if (whiteList.includes(to.path)) {
        next()
      } else {
        next(`/login?redirect=${to.path}`)
      }
      NProgress.done()
    }
  })
}
