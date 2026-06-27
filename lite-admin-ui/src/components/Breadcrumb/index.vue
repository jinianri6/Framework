<template>
  <el-breadcrumb separator="/">
    <transition-group name="bc">
      <el-breadcrumb-item v-for="i in items" :key="i.path">
        <el-icon v-if="i.meta?.icon" class="bc-i"><component :is="i.meta.icon" /></el-icon>
        <span>{{ i.meta?.title }}</span>
      </el-breadcrumb-item>
    </transition-group>
  </el-breadcrumb>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
const route = useRoute()
const items = computed(() => route.matched.filter(i => i.meta?.title))
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;
:deep(.el-breadcrumb) {
  font-size: 13.5px; font-weight: 500;
  .el-breadcrumb__inner { color: $color-text-muted; &.is-link:hover { color: $color-primary; } }
  .el-breadcrumb__separator { margin: 0 8px; color: $color-text-faint; }
}
.bc-i { margin-right: 4px; vertical-align: -1px; font-size: 14px; color: $color-text-muted; }
</style>
