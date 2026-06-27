<template>
  <div class="tags-view" v-if="visitedViews.length > 0">
    <div class="tags-scroll">
      <router-link v-for="tag in visitedViews" :key="tag.path" :to="tag.path"
        class="tags-item" :class="{ active: isActive(tag) }"
        @contextmenu.prevent="openMenu($event, tag)">
        <span class="tags-dot"></span>
        <span class="tags-title">{{ tag.title }}</span>
        <span v-if="!tag.meta?.affix" class="tags-close" @click.prevent.stop="closeTag(tag)">
          <el-icon :size="11"><Close /></el-icon>
        </span>
      </router-link>
    </div>

    <ul v-show="ctx.visible" class="ctx-menu"
      :style="{ left: ctx.left + 'px', top: ctx.top + 'px' }">
      <li @click="closeCurrent"><el-icon><Close /></el-icon>关闭当前</li>
      <li @click="closeOthers"><el-icon><CircleClose /></el-icon>关闭其他</li>
      <li @click="closeAll"><el-icon><Delete /></el-icon>关闭所有</li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { reactive, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Close, CircleClose, Delete } from '@element-plus/icons-vue'
import { useTagsViewStore } from '@/store/modules/tagsView'
import type { TagView } from '@/store/modules/tagsView'

const route = useRoute()
const router = useRouter()
const tagsViewStore = useTagsViewStore()
const { visitedViews } = tagsViewStore
const ctx = reactive({ visible: false, left: 0, top: 0, selectedTag: null as TagView | null })

function isActive(t: TagView) { return t.path === route.path }
function closeTag(t: TagView) {
  const idx = visitedViews.findIndex(v => v.path === t.path)
  tagsViewStore.delView(t)
  if (isActive(t) && visitedViews.length > 0) router.push(visitedViews[Math.min(idx, visitedViews.length - 1)].path)
}
function openMenu(e: MouseEvent, t: TagView) { Object.assign(ctx, { visible: true, left: e.clientX, top: e.clientY, selectedTag: t }) }
function closeMenu() { ctx.visible = false }
function closeCurrent() { if (ctx.selectedTag) closeTag(ctx.selectedTag); closeMenu() }
function closeOthers() { if (ctx.selectedTag) { tagsViewStore.delOthersViews(ctx.selectedTag); router.push(ctx.selectedTag.path) } closeMenu() }
function closeAll() { tagsViewStore.delAllViews(); router.push('/'); closeMenu() }

watch(() => route.path, () => nextTick(() => tagsViewStore.addView(route)), { immediate: true })
document.addEventListener('click', closeMenu)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.tags-view {
  height: $tagsViewHeight;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur($glass-blur-light);
  -webkit-backdrop-filter: blur($glass-blur-light);
  border-bottom: 1px solid #f0efec;
}

.tags-scroll {
  display: flex; align-items: center; height: 100%;
  padding: 0 16px; gap: 6px;
  overflow-x: auto; overflow-y: hidden;
  &::-webkit-scrollbar { height: 0; }
}

.tags-item {
  display: inline-flex; align-items: center; gap: 6px;
  height: 30px; padding: 0 12px;
  font-size: 12.5px; font-weight: 500; color: $color-text-muted;
  background: transparent;
  border: 1px solid transparent;
  border-radius: 8px; text-decoration: none; cursor: pointer;
  transition: all $transition-fast;

  &:hover { color: $color-text-secondary; background: $color-bg-mid; }

  &.active {
    color: $color-primary;
    background: rgba(234, 88, 12, 0.08);
    border-color: rgba(234, 88, 12, 0.2);
    .tags-dot { background: $color-primary; box-shadow: 0 0 6px $color-primary; }
  }
}

.tags-dot {
  width: 6px; height: 6px; border-radius: 50%;
  background: $color-text-faint; transition: all $transition-fast;
}

.tags-close {
  display: flex; align-items: center; justify-content: center;
  width: 16px; height: 16px; border-radius: 50%; margin-left: 2px;
  transition: all $transition-fast;
  &:hover { background: rgba(234, 88, 12, 0.18); color: $color-primary; }
}

.ctx-menu {
  position: fixed; z-index: 3000;
  min-width: 130px; padding: 5px;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur($glass-blur);
  border: 1px solid $color-glass-border;
  border-radius: $glass-radius-sm; list-style: none;
  box-shadow: $shadow-soft;

  li {
    display: flex; align-items: center; gap: 8px;
    padding: 8px 14px; font-size: 13px; color: $color-text-secondary; cursor: pointer;
    border-radius: $glass-radius-xs;
    .el-icon { font-size: 14px; color: $color-text-muted; }
    &:hover { background: rgba(234, 88, 12, 0.08); color: $color-primary; .el-icon { color: $color-primary; } }
  }
}
</style>
