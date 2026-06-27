import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { RouteLocationNormalized } from 'vue-router'

export interface TagView {
  path: string
  name?: string | symbol | null
  title: string
  meta?: Record<string, unknown>
}

export const useTagsViewStore = defineStore('tagsView', () => {
  const visitedViews = ref<TagView[]>([])

  function addView(view: RouteLocationNormalized) {
    // 不加入标签页的路由
    if (view.meta?.hidden || view.meta?.tagsView === false) return
    if (visitedViews.value.some((v) => v.path === view.path)) return
    visitedViews.value.push({
      path: view.path,
      name: view.name,
      title: (view.meta?.title as string) || view.name?.toString() || '',
      meta: { ...view.meta },
    })
  }

  function delView(view: TagView) {
    const idx = visitedViews.value.findIndex((v) => v.path === view.path)
    if (idx > -1) visitedViews.value.splice(idx, 1)
  }

  function delOthersViews(view: TagView) {
    visitedViews.value = visitedViews.value.filter(
      (v) => v.path === view.path || (v.meta?.affix as boolean)
    )
  }

  function delAllViews() {
    visitedViews.value = visitedViews.value.filter((v) => (v.meta?.affix as boolean))
  }

  return { visitedViews, addView, delView, delOthersViews, delAllViews }
})
