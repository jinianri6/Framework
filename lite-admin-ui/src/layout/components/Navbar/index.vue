<template>
  <nav class="navbar">
    <div class="navbar-left">
      <Hamburger :is-active="appStore.sidebarOpened" @toggle="appStore.toggleSidebar()" />
      <Breadcrumb />
    </div>
    <div class="navbar-right">
      <div class="nav-act" @click="toggleFs" title="全屏">
        <el-icon :size="17"><FullScreen /></el-icon>
      </div>
      <el-dropdown trigger="click" @command="onCmd">
        <div class="nav-user">
          <el-avatar :size="28" icon="UserFilled" />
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
import { FullScreen, ArrowDown, User, SwitchButton } from '@element-plus/icons-vue'
import { useAppStore } from '@/store/modules/app'
import { useUserStore } from '@/store/modules/user'
import Hamburger from '@/components/Hamburger/index.vue'
import Breadcrumb from '@/components/Breadcrumb/index.vue'

const appStore = useAppStore()
const userStore = useUserStore()

function toggleFs() { document.fullscreenElement ? document.exitFullscreen() : document.documentElement.requestFullscreen() }
async function onCmd(cmd: string) { if (cmd === 'logout') { await userStore.logout(); window.location.href = '/login' } }
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.navbar {
  display: flex; align-items: center; justify-content: space-between;
  height: $navbarHeight; padding: 0 20px;
  background: rgba(255, 252, 245, 0.55);
  backdrop-filter: blur($glass-blur);
  -webkit-backdrop-filter: blur($glass-blur);
  border-bottom: 1px solid rgba(190, 170, 140, 0.15);
}

.navbar-left  { display: flex; align-items: center; gap: 18px; }
.navbar-right { display: flex; align-items: center; gap: 4px; }

.nav-act {
  display: flex; align-items: center; justify-content: center;
  width: 34px; height: 34px; border-radius: 8px;
  color: $color-text-muted; cursor: pointer;
  transition: all $transition-fast;
  &:hover { background: rgba(199, 98, 62, 0.08); color: $color-primary; }
}

.nav-user {
  display: flex; align-items: center; gap: 8px;
  padding: 4px 10px; border-radius: 8px; cursor: pointer;
  transition: background $transition-fast;
  &:hover { background: rgba(199, 98, 62, 0.05); }
}

.nav-name { font-size: $font-size-base; color: $color-text-secondary; }
.nav-arr  { color: $color-text-muted; }
</style>
