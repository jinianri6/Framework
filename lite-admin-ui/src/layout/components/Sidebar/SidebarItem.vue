<template>
  <template v-if="!item.meta?.hidden">
    <el-sub-menu v-if="hasChildren" :index="resolvePath(item.path)">
      <template #title>
        <el-icon v-if="item.meta?.icon"><component :is="item.meta.icon" /></el-icon>
        <span>{{ item.meta?.title }}</span>
      </template>
      <sidebar-item v-for="child in item.children" :key="child.path"
        :item="child" :base-path="resolvePath(item.path)" />
    </el-sub-menu>

    <el-menu-item v-else :index="resolvePath(item.path)" @click="navigate(item)">
      <el-icon v-if="item.meta?.icon"><component :is="item.meta.icon" /></el-icon>
      <template #title><span>{{ item.meta?.title }}</span></template>
    </el-menu-item>
  </template>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const props = defineProps<{ item: RouteRecordRaw; basePath: string }>()
const router = useRouter()

const hasChildren = computed(() => {
  const c = props.item.children as RouteRecordRaw[] | undefined
  if (!c || c.length === 0) return false
  if (c.length === 1 && c[0].meta?.hidden) return false
  return true
})

function resolvePath(p: string) {
  if (p.startsWith('/')) return p
  return props.basePath === '/' ? '/' + p : props.basePath + '/' + p
}

function navigate(item: RouteRecordRaw) {
  router.push(resolvePath(item.path))
}
</script>
