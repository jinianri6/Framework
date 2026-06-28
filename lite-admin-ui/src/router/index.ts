import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

import Layout from '@/layout/index.vue'

/** 无需登录即可访问的路由 */
export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true },
  },
  {
    path: '/404',
    name: '404',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404', hidden: true },
  },
]

/** 静态路由（Layout 容器 + Dashboard） */
const staticRoutes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Layout',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'dashboard' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404',
  },
  {
    path: '/profile',
    name: 'Profile',
    component: Layout,
    meta: { title: '个人中心', hidden: true },
    redirect: '/profile/index',
    children: [
      {
        path: 'index',
        name: 'ProfileIndex',
        component: () => import('@/views/system/user/profile/index.vue'),
        meta: { title: '个人中心', icon: 'user' },
      },
    ],
  },
  // 字典数据页面：不在侧边栏显示，从字典类型页跳转进入
  {
    path: '/system/dict/data',
    name: 'DictData',
    component: Layout,
    meta: { title: '字典数据', hidden: true },
    children: [
      {
        path: '',
        name: 'DictDataIndex',
        component: () => import('@/views/system/dict/data/index.vue'),
        meta: { title: '字典数据', icon: 'dict' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes: [...constantRoutes, ...staticRoutes],
  scrollBehavior: () => ({ top: 0 }),
})

/** 重置路由（退出登录时用） */
export function resetRouter() {
  const allRoutes = router.getRoutes()
  allRoutes.forEach((route) => {
    if (route.name) {
      router.hasRoute(route.name) && router.removeRoute(route.name)
    }
  })
  // 重新添加静态路由
  constantRoutes.forEach((r) => router.addRoute(r))
  staticRoutes.forEach((r) => router.addRoute(r))
}

export { router }
export default router
