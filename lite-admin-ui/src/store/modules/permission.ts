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
          redirect: (route.children && route.children.length > 0)
            ? route.path + '/' + (route.children[0] as RouteRecordRaw).path
            : undefined,
          name: route.name,
          meta: route.meta,
          children: route.children && route.children.length > 0 ? (route.children as RouteRecordRaw[]) : [],
        } as unknown as RouteRecordRaw)
      }
    }

    dynamicRoutes.forEach((r) => router.addRoute(r))
    addRoutes.value = dynamicRoutes
    routes.value = constantRoutes.concat(dynamicRoutes)
  }

  function resetRoutes() {
    addRoutes.value = []
    routes.value = []
  }

  return { routes, addRoutes, generateRoutes, resetRoutes }
})
