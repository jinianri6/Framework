import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getRoutersApi } from '@/api/login'
import { constantRoutes, router } from '@/router'
import type { RouteRecordRaw } from 'vue-router'
import type { RouterVO } from '@/api/login'
import Layout from '@/layout/index.vue'

/** 动态加载所有 views 下的 .vue 文件 */
const modules = import.meta.glob('@/views/**/*.vue') as Record<string, () => Promise<{ default: object }>>

/**
 * 将后端路由字符串 (如 "system/user/index") 映射为 Vue 异步组件
 */
function loadView(componentPath: string | null) {
  if (!componentPath) return () => import('@/views/error/404.vue')
  for (const [key, loader] of Object.entries(modules)) {
    // key 格式: /src/views/system/user/index.vue
    if (key.includes(componentPath)) {
      return loader
    }
  }
  return () => import('@/views/error/404.vue')
}

/**
 * 将后端 RouterVO 递归转为 Vue Router RouteRecordRaw
 */
function toRouteRecord(menu: RouterVO): RouteRecordRaw {
  const route: RouteRecordRaw = {
    path: menu.path.startsWith('/') ? menu.path : '/' + menu.path,
    name: menu.name,
    component: menu.component ? loadView(menu.component) : null,
    redirect: menu.redirect,
    meta: {
      title: menu.meta?.title || '',
      icon: menu.meta?.icon || '',
      noCache: menu.meta?.noCache || false,
      link: menu.meta?.link || null,
      hidden: menu.hidden,
    },
    children: [],
  }
  if (menu.children && menu.children.length > 0) {
    (route.children as RouteRecordRaw[]) = menu.children.map(toRouteRecord)
  }
  return route
}

export const usePermissionStore = defineStore('permission', () => {
  const routes = ref<RouteRecordRaw[]>([])
  const addRoutes = ref<RouteRecordRaw[]>([])

  async function generateRoutes() {
    const res = await getRoutersApi()
    const menuList = res.data
    const dynamicRoutes: RouteRecordRaw[] = []


    for (const menu of menuList) {
      if (menu.hidden) continue
      const route = toRouteRecord(menu)
      if (route) {
        // 一级路由挂到 Layout 下
        dynamicRoutes.push({
          path: route.path,
          component: Layout,
          // 子路由 path 已是绝对路径（如 '/operlog'），直接用作 redirect 即可
          redirect: (route.children && route.children.length > 0)
            ? (route.children[0] as RouteRecordRaw).path
            : undefined,
          name: route.name,
          meta: route.meta,
          children: route.children && route.children.length > 0 ? (route.children as RouteRecordRaw[]) : [],
        } as unknown as RouteRecordRaw)
      }
    }

    dynamicRoutes.forEach((r) => router.addRoute(r))

    // Dashboard 路由已由 router/index.ts 的 staticRoutes 注册（Layout + dashboard/index.vue），
    // 这里仅构造一个用于侧边栏菜单展示的虚拟节点，不再调用 router.addRoute 注入，
    // 否则会因 name 相同覆盖 staticRoutes 中带实际页面组件的 Dashboard 路由，导致首页空白。
    const dashboardRoute = {
      path: '/dashboard',
      name: 'DashboardMenu',
      meta: { title: '首页', icon: 'Odometer' },
    } as unknown as RouteRecordRaw
    addRoutes.value = [dashboardRoute, ...dynamicRoutes]
    routes.value = constantRoutes.concat(addRoutes.value)

  }

  function resetRoutes() {
    addRoutes.value = []
    routes.value = []
  }

  return { routes, addRoutes, generateRoutes, resetRoutes }
})
