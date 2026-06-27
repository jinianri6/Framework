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
.app-main { flex: 1; padding: 20px; overflow-y: auto; }

.page-fade-enter-active { transition: opacity 0.2s ease, transform 0.2s ease; }
.page-fade-leave-active { transition: opacity 0.14s ease, transform 0.14s ease; }
.page-fade-enter-from  { opacity: 0; transform: translateY(5px); }
.page-fade-leave-to    { opacity: 0; transform: translateY(-3px); }
</style>
