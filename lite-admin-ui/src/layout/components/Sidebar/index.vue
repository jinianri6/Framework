<template>
  <aside class="sidebar" :class="{ collapsed: !isOpen }">
    <div class="sidebar-brand" @click="$router.push('/')">
      <span class="brand-mark">LA</span>
      <span class="brand-text" :class="{ hide: !isOpen }">LiteAdmin</span>
    </div>

    <el-scrollbar class="sidebar-scroll">
      <el-menu
        :default-active="activeMenu"
        :collapse="!isOpen"
        :collapse-transition="false"
        background-color="transparent"
        text-color="rgba(80,60,40,0.5)"
        active-text-color="#5c3820"
        class="sidebar-menu"
      >
        <sidebar-item
          v-for="route in permissionStore.addRoutes"
          :key="route.path"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>

    <div class="sidebar-toggle" @click="appStore.toggleSidebar()">
      <el-icon :size="16"><Fold v-if="isOpen" /><Expand v-else /></el-icon>
    </div>

    <!-- Overlay backdrop (mobile: tap to close) -->
    <div v-if="isOpen" class="sidebar-backdrop" @click="appStore.closeSidebar()"></div>
  </aside>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Fold, Expand } from '@element-plus/icons-vue'
import { useAppStore } from '@/store/modules/app'
import { usePermissionStore } from '@/store/modules/permission'
import SidebarItem from './SidebarItem.vue'

const route = useRoute()
const appStore = useAppStore()
const permissionStore = usePermissionStore()
const isOpen = computed(() => appStore.sidebarOpened)
const activeMenu = computed(() => route.path)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

// Floating glass sidebar — overlay mode
.sidebar {
  position: fixed;
  left: 10px; top: 10px; bottom: 10px;
  width: $sideBarWidth;
  z-index: 110;
  display: flex; flex-direction: column;

  // Strong warm glass
  background: rgba(255, 251, 245, 0.78);
  backdrop-filter: blur(28px);
  -webkit-backdrop-filter: blur(28px);
  border: 1px solid rgba(200, 180, 150, 0.22);
  border-radius: 16px;
  box-shadow:
    0 8px 40px rgba(100, 70, 40, 0.12),
    0 2px 8px  rgba(100, 70, 40, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.5);

  transition: width $transition-smooth, border-radius $transition-smooth;
  transform: translateX(0);
  transition: transform $transition-smooth, width $transition-smooth;

  &.collapsed {
    width: $hideSideBarWidth;
    border-radius: 14px;
  }
}

/* === Brand === */
.sidebar-brand {
  display: flex; align-items: center; gap: 10px;
  height: 52px; padding: 0 18px;
  cursor: pointer; overflow: hidden;
  border-bottom: 1px solid rgba(190, 170, 140, 0.12);
  flex-shrink: 0;
}

.brand-mark {
  flex-shrink: 0;
  width: 28px; height: 28px;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 700; letter-spacing: -0.5px;
  color: #fff;
  background: linear-gradient(135deg, $color-amber, $color-primary);
  border-radius: 8px;
}

.brand-text {
  font-size: 15px; font-weight: 600;
  color: $color-text; letter-spacing: 0.3px;
  white-space: nowrap; opacity: 1; transition: opacity 0.15s;
  &.hide { opacity: 0; }
}

/* === Menu === */
.sidebar-scroll { flex: 1; overflow: hidden; }

.sidebar-menu {
  border: none; padding: 8px;

  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    height: 42px; line-height: 42px;
    margin: 2px 6px; padding: 0 14px !important;
    border-radius: 8px;
    font-size: $font-size-base;
    color: rgba(80, 55, 35, 0.5);
    transition: all $transition-fast;

    &:hover {
      background: rgba(199, 98, 62, 0.06);
      color: rgba(80, 55, 35, 0.8) !important;
    }
  }

  :deep(.el-menu-item.is-active) {
    background: rgba(199, 98, 62, 0.1);
    color: #5c3820 !important;

    &::before {
      content: ''; position: absolute; left: 0; top: 50%; transform: translateY(-50%);
      width: 3px; height: 18px;
      background: linear-gradient(180deg, $color-amber, $color-primary);
      border-radius: 0 2px 2px 0;
    }
  }

  :deep(.el-sub-menu .el-menu) { background: transparent; }
  :deep(.el-icon) { font-size: 18px; }
}

/* === Toggle === */
.sidebar-toggle {
  display: flex; align-items: center; justify-content: center;
  height: 38px; flex-shrink: 0;
  border-top: 1px solid rgba(190, 170, 140, 0.12);
  color: $color-text-muted; cursor: pointer;
  transition: color $transition-fast;
  &:hover { color: $color-primary; }
}

/* === Mobile backdrop === */
.sidebar-backdrop {
  display: none;
}

@media (max-width: 768px) {
  .sidebar {
    left: 0; top: 0; bottom: 0; border-radius: 0;
    transform: translateX(-100%);
    &:not(.collapsed) { transform: translateX(0); }
  }

  .sidebar-backdrop {
    display: block;
    position: fixed; inset: 0; z-index: -1;
    background: rgba(0,0,0,0.25);
    backdrop-filter: blur(2px);
  }
}
</style>
