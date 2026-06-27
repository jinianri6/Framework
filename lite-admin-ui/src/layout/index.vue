<template>
  <div class="app-layout" :class="{ 'sidebar-open': appStore.sidebarOpened }">
    <Sidebar />
    <div class="main-wrap">
      <Navbar />
      <TagsView />
      <AppMain />
    </div>
  </div>
</template>

<script setup lang="ts">
import { useAppStore } from '@/store/modules/app'
import Sidebar from './components/Sidebar/index.vue'
import Navbar from './components/Navbar/index.vue'
import TagsView from './components/TagsView/index.vue'
import AppMain from './components/AppMain/index.vue'

const appStore = useAppStore()
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.app-layout { display: flex; height: 100%; }

.main-wrap {
  flex: 1;
  display: flex; flex-direction: column;
  overflow: hidden;
  margin-left: $sideBarWidth + 16px;
  transition: margin-left $transition-smooth;
}

.app-layout:not(.sidebar-open) .main-wrap {
  margin-left: $hideSideBarWidth + 16px;
}

@media (max-width: 768px) {
  .main-wrap { margin-left: 0 !important; }
}
</style>
