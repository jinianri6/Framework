<template>
  <aside class="sidebar" :class="{ collapsed: !isOpen }">
    <!-- ambient ember glow -->
    <div class="side-glow top"></div>

    <div class="sidebar-brand" @click="$router.push('/')">
      <span class="brand-mark">L</span>
      <transition name="brand-fade">
        <span v-show="isOpen" class="brand-text">LiteAdmin</span>
      </transition>
    </div>

    <el-scrollbar class="sidebar-scroll">
      <el-menu
        :default-active="activeMenu"
        :collapse="!isOpen"
        :collapse-transition="false"
        background-color="transparent"
        text-color="rgba(255, 240, 210, 0.55)"
        active-text-color="#fb923c"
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

    <div class="sidebar-foot" v-show="isOpen">
      <div class="foot-card">
        <div class="foot-dot"></div>
        <div class="foot-text">
          <span class="foot-title">系统运行中</span>
          <span class="foot-sub">v1.0 · Ember</span>
        </div>
      </div>
    </div>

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

// Floating obsidian sidebar
.sidebar {
  position: fixed;
  left: 12px; top: 12px; bottom: 12px;
  width: $sideBarWidth;
  z-index: 110;
  display: flex; flex-direction: column;
  overflow: hidden;

  background: $obsidian-900;
  border: 1px solid $obsidian-line;
  border-radius: 18px;
  box-shadow: $shadow-dark;

  transition: width $transition-smooth, border-radius $transition-smooth;

  &.collapsed { width: $hideSideBarWidth; }
}

/* ember glow — breathing aura */
.side-glow {
  position: absolute; left: -20%; width: 140%; height: 50%;
  pointer-events: none;
  animation: glow-breathe 3.2s ease-in-out infinite alternate;
}

.side-glow.top {
  top: 0%;
  background: radial-gradient(ellipse 60% 100% at 50% 0%, rgba(234,88,12,0.32) 0%, transparent 70%);
  animation-delay: -2.5s;
}



@keyframes glow-breathe {
  0%,100% { opacity: 0.4; }
  50%     { opacity: 1; }
}

/* === Brand === */
.sidebar-brand {
  position: relative; z-index: 1;
  display: flex; align-items: center; gap: 12px;
  height: 64px; padding: 0 20px;
  cursor: pointer; overflow: hidden;
  border-bottom: 1px solid $obsidian-line;
  flex-shrink: 0;
}

.brand-mark {
  flex-shrink: 0;
  width: 34px; height: 34px;
  display: flex; align-items: center; justify-content: center;
  font-family: $font-display; font-weight: 800; font-size: 17px;
  color: #fff;
  background: linear-gradient(135deg, $color-amber, $color-primary);
  border-radius: 10px;
  box-shadow: 0 6px 18px rgba(234,88,12,0.4), inset 0 1px 0 rgba(255,255,255,0.25);
  animation: mark-breathe 3s ease-in-out infinite;
}

.brand-text {
  font-family: $font-display; font-weight: 600; font-size: 17px;
  color: $color-dark-text; letter-spacing: 0.2px;
  white-space: nowrap;
}

.brand-fade-enter-active, .brand-fade-leave-active { transition: opacity 0.2s; }
.brand-fade-enter-from, .brand-fade-leave-to { opacity: 0; }

/* === Menu === */
.sidebar-scroll { flex: 1; overflow: hidden; position: relative; z-index: 1; }

.sidebar-menu {
  border: none; padding: 10px;

  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    height: 44px; line-height: 44px;
    margin: 3px 0; padding: 0 14px !important;
    border-radius: 10px;
    font-size: $font-size-base; font-weight: 500;
    color: $color-dark-text-soft;
    transition: all $transition-fast;

    &:hover {
      background: $obsidian-700;
      color: $color-dark-text !important;
    }
  }

  :deep(.el-menu-item.is-active) {
    background: linear-gradient(135deg, rgba(234,88,12,0.18), rgba(234,88,12,0.06));
    color: $color-primary-soft !important;
    box-shadow: inset 0 0 0 1px rgba(234,88,12,0.22);

    &::before {
      content: ''; position: absolute; left: 0; top: 50%; transform: translateY(-50%);
      width: 3px; height: 20px;
      background: linear-gradient(180deg, $color-amber, $color-primary);
      border-radius: 0 3px 3px 0;
      box-shadow: 0 0 10px $color-primary;
    }
  }

  :deep(.el-sub-menu .el-menu) { background: transparent; }
  :deep(.el-sub-menu.is-active > .el-sub-menu__title) { color: $color-primary-soft !important; }
  :deep(.el-icon) { font-size: 18px; color: inherit; }
}

/* === Footer status card === */
.sidebar-foot {
  position: relative; z-index: 1;
  padding: 12px;
  flex-shrink: 0;
}
.foot-card {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 14px;
  background: $obsidian-800;
  border: 1px solid $obsidian-line;
  border-radius: 12px;
}
.foot-dot {
  width: 8px; height: 8px; border-radius: 50%;
  background: #34d399;
  box-shadow: 0 0 10px #34d399, 0 0 0 4px rgba(52,211,153,0.12);
  animation: pulse 2.4s ease-in-out infinite;
}
@keyframes pulse {
  0%,100% { box-shadow: 0 0 10px #34d399, 0 0 0 4px rgba(52,211,153,0.12); }
  50%     { box-shadow: 0 0 14px #34d399, 0 0 0 7px rgba(52,211,153,0.05); }
}
@keyframes mark-breathe {
  0%,100% { box-shadow: 0 6px 18px rgba(234,88,12,0.30), inset 0 1px 0 rgba(255,255,255,0.25); }
  50%     { box-shadow: 0 14px 38px rgba(234,88,12,0.70), inset 0 1px 0 rgba(255,255,255,0.45); }
}
.foot-text { display: flex; flex-direction: column; gap: 1px; }
.foot-title { font-size: 12.5px; font-weight: 600; color: $color-dark-text; }
.foot-sub { font-size: 11px; color: $color-dark-text-mute; font-family: $font-mono; }

/* === Toggle === */
.sidebar-toggle {
  position: relative; z-index: 1;
  display: flex; align-items: center; justify-content: center;
  height: 42px; flex-shrink: 0;
  border-top: 1px solid $obsidian-line;
  color: $color-dark-text-mute; cursor: pointer;
  transition: color $transition-fast, background $transition-fast;
  &:hover { color: $color-primary-soft; background: $obsidian-800; }
}

/* === Mobile backdrop === */
.sidebar-backdrop { display: none; }

@media (max-width: 768px) {
  .sidebar {
    left: 0; top: 0; bottom: 0; border-radius: 0;
    transform: translateX(-100%);
    &:not(.collapsed) { transform: translateX(0); }
  }
  .sidebar-backdrop {
    display: block;
    position: fixed; inset: 0; z-index: -1;
    background: rgba(0,0,0,0.5);
    backdrop-filter: blur(3px);
  }
}
</style>
