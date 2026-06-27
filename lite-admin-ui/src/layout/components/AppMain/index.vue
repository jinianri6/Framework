<template>
  <section class="app-main">
    <router-view v-slot="{ Component, route }">
      <transition name="page-fade" mode="out-in">
        <keep-alive :include="cachedViews">
          <component :is="Component" :key="route.path" />
        </keep-alive>
      </transition>
    </router-view>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useTagsViewStore } from '@/store/modules/tagsView'
const tagsViewStore = useTagsViewStore()
const cachedViews = computed(() =>
  tagsViewStore.visitedViews.filter(v => !v.meta?.noCache).map(v => v.name as string)
)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;
.app-main { flex: 1; padding: 24px 28px; overflow-y: auto; }

.page-fade-enter-active { transition: opacity 0.28s $ease-out, transform 0.28s $ease-out; }
.page-fade-leave-active { transition: opacity 0.16s $ease-out, transform 0.16s $ease-out; }
.page-fade-enter-from  { opacity: 0; transform: translateY(8px); }
.page-fade-leave-to    { opacity: 0; transform: translateY(-4px); }
</style>
