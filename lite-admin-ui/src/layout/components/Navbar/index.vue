<template>
  <nav class="navbar">
    <div class="navbar-left">
      <Hamburger :is-active="appStore.sidebarOpened" @toggle="appStore.toggleSidebar()" />
      <Breadcrumb />
    </div>
    <div class="navbar-right">
      <div class="nav-search" title="搜索">
        <el-icon :size="15"><Search /></el-icon>
        <span class="nav-search-kbd">⌘K</span>
      </div>
      <div class="nav-act" @click="toggleFs" title="全屏">
        <el-icon :size="17"><FullScreen /></el-icon>
      </div>
      <el-dropdown trigger="click" @command="onCmd">
        <div class="nav-user">
          <div class="nav-avatar">{{ (userStore.name || 'A').slice(0, 1).toUpperCase() }}</div>
          <span class="nav-name">{{ userStore.name || 'Admin' }}</span>
          <el-icon :size="12" class="nav-arr"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile"><el-icon><User /></el-icon>个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </nav>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { FullScreen, ArrowDown, User, SwitchButton, Search } from '@element-plus/icons-vue'
import { useAppStore } from '@/store/modules/app'
import { useUserStore } from '@/store/modules/user'
import Hamburger from '@/components/Hamburger/index.vue'
import Breadcrumb from '@/components/Breadcrumb/index.vue'

const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

function toggleFs() { document.fullscreenElement ? document.exitFullscreen() : document.documentElement.requestFullscreen() }
async function onCmd(cmd: string) {
  if (cmd === 'profile') { router.push('/profile') }
  if (cmd === 'logout') { await userStore.logout(); window.location.href = '/login' }
}
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.navbar {
  display: flex; align-items: center; justify-content: space-between;
  height: $navbarHeight; padding: 0 24px;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur($glass-blur);
  -webkit-backdrop-filter: blur($glass-blur);
  border-bottom: 1px solid #f0efec;
}

.navbar-left  { display: flex; align-items: center; gap: 20px; }
.navbar-right { display: flex; align-items: center; gap: 8px; }

.nav-search {
  display: flex; align-items: center; gap: 8px;
  height: 34px; padding: 0 12px;
  background: $color-bg-mid;
  border: 1px solid transparent;
  border-radius: $glass-radius-sm;
  color: $color-text-muted; cursor: pointer;
  transition: all $transition-fast;
  &:hover { border-color: #e7e5e4; background: $color-bg-elevated; color: $color-text-secondary; }
}
.nav-search-kbd {
  font-family: $font-mono; font-size: 11px; font-weight: 500;
  padding: 2px 6px; border-radius: 4px;
  background: $color-bg-elevated; color: $color-text-muted;
  border: 1px solid #e7e5e4;
}

.nav-act {
  display: flex; align-items: center; justify-content: center;
  width: 36px; height: 36px; border-radius: $glass-radius-sm;
  color: $color-text-muted; cursor: pointer;
  transition: all $transition-fast;
  &:hover { background: rgba(234, 88, 12, 0.08); color: $color-primary; }
}

.nav-user {
  display: flex; align-items: center; gap: 9px;
  padding: 5px 10px 5px 5px; border-radius: 20px; cursor: pointer;
  transition: background $transition-fast;
  &:hover { background: $color-bg-mid; }
}
.nav-avatar {
  width: 30px; height: 30px;
  display: flex; align-items: center; justify-content: center;
  font-family: $font-display; font-weight: 700; font-size: 13px;
  color: #fff;
  background: linear-gradient(135deg, $color-primary, $color-primary-deep);
  border-radius: 50%;
  box-shadow: 0 3px 10px rgba(234,88,12,0.32);
}
.nav-name { font-size: $font-size-base; font-weight: 500; color: $color-text; }
.nav-arr  { color: $color-text-muted; }
</style>
