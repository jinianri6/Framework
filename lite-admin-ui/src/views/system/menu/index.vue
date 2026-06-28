<template>
  <div class="menu-mgmt">
    <!-- Search -->
    <div class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="菜单名称">
          <el-input v-model="query.menuName" placeholder="菜单名称" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:110px">
            <el-option v-for="d in statusOptions" :key="d.dictValue" :label="d.dictLabel" :value="d.dictValue" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- Toolbar -->
    <div class="toolbar-card">
      <div class="toolbar-left">
        <el-button type="primary" @click="openForm()" v-if="hasPerm('system:menu:add')">
          <el-icon><Plus /></el-icon>新增
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-tooltip content="展开/折叠">
          <el-button circle @click="toggleExpandAll"><el-icon><Sort /></el-icon></el-button>
        </el-tooltip>
        <el-tooltip content="刷新"><el-button circle @click="loadList"><el-icon><Refresh /></el-icon></el-button></el-tooltip>
      </div>
    </div>

    <!-- Tree Table -->
    <div class="table-card">
      <el-table
        v-if="refreshTable"
        :data="menuList"
        v-loading="tableLoading"
        row-key="menuId"
        :tree-props="{ children: 'children' }"
        :default-expand-all="expandAll"
        border
        style="width:100%"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="180" show-overflow-tooltip />
        <el-table-column label="图标" width="70" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon" :size="16"><component :is="resolveIcon(row.icon)" /></el-icon>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderNum" label="排序" width="70" align="center" />
        <el-table-column label="权限标识" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.perms" class="mono-text">{{ row.perms }}</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="组件路径" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.component" class="mono-text">{{ row.component }}</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getMenuTypeTag(row.menuType).type" effect="light" size="small">{{ getMenuTypeTag(row.menuType).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status).type" effect="plain" size="small">
              {{ getStatusTag(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openForm(row.menuId)"
              v-if="hasPerm('system:menu:edit')">修改</el-button>
            <el-button link type="primary" size="small" @click="openForm(undefined, row)"
              v-if="hasPerm('system:menu:add')">新增子级</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)"
              v-if="hasPerm('system:menu:remove')">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- MenuForm Dialog -->
    <MenuForm ref="menuFormRef" @submit="loadList" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Refresh, Sort, Folder, Document, Setting } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { listMenu, deleteMenu, buildMenuTree } from '@/api/system/menu'
import type { SysMenu } from '@/api/system/menu'
import { useDict, useDictTag } from '@/composables/useDict'
import MenuForm from './MenuForm.vue'

const userStore = useUserStore()
const menuFormRef = ref<InstanceType<typeof MenuForm>>()

const statusOptions = useDict('sys_normal_disable')
const getStatusTag = useDictTag('sys_normal_disable')
const getMenuTypeTag = useDictTag('sys_menu_type')

const menuList = ref<SysMenu[]>([])
const tableLoading = ref(false)
const expandAll = ref(true)
const refreshTable = ref(true)

const query = reactive({ menuName: '', status: '' })

function hasPerm(perm: string) {
  return userStore.permissions?.includes('*:*:*') || userStore.permissions?.includes(perm)
}

// ===== Load =====
async function loadList() {
  tableLoading.value = true
  try {
    const params: Record<string, unknown> = {}
    if (query.menuName) params.menuName = query.menuName
    if (query.status) params.status = query.status
    const res = await listMenu(params)
    // 后端返回扁平列表，前端构建树（空 children 设为 null 避免假箭头）
    menuList.value = buildMenuTree(res.data || [])
  } finally { tableLoading.value = false }
}

function handleSearch() { loadList() }
function handleReset() { query.menuName = ''; query.status = ''; loadList() }

// ===== Expand toggle =====
async function toggleExpandAll() {
  refreshTable.value = false
  expandAll.value = !expandAll.value
  await nextTick()
  refreshTable.value = true
}

// ===== Helpers =====
function resolveIcon(name: string) {
  // 简化图标解析：仅返回已注册的 Element Plus 图标组件名
  // 后端种子数据使用若依风格图标名（如 dashboard/tree-table/peoples），
  // 这里映射到 Element Plus 图标，未匹配则用兜底图标
  const map: Record<string, unknown> = { dashboard: Document, 'tree-table': Setting, peoples: Folder }
  return map[name] || Document
}

// ===== CRUD =====
function openForm(menuId?: number, parent?: SysMenu) {
  menuFormRef.value?.open(menuId, parent)
}

async function handleDelete(row: SysMenu) {
  try {
    await ElMessageBox.confirm(`确认删除菜单「${row.menuName}」？`, '警告', { type: 'warning', confirmButtonText: '确定' })
    await deleteMenu(row.menuId)
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

onMounted(() => { loadList() })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.menu-mgmt {
  display: flex; flex-direction: column; gap: 12px;
  height: calc(100vh - #{$navbarHeight} - #{$tagsViewHeight} - 40px);
}

.search-card, .toolbar-card, .table-card {
  background: $color-bg-elevated;
  border: 1px solid #efede8;
  border-radius: $glass-radius-sm;
}

.search-card {
  padding: 16px 20px 4px;
  :deep(.el-form-item) { margin-bottom: 12px; }
}

.toolbar-card {
  display: flex; align-items: center; justify-content: space-between;
  padding: 10px 16px;
  .toolbar-right { display: flex; gap: 8px; }
}

.table-card {
  flex: 1; overflow: auto;
  padding: 0;

  :deep(.el-table) {
    --el-table-border-color: #f0edea;
    .el-table__header th { background: $color-bg-mid; font-weight: 600; color: $color-text-secondary; font-size: 12.5px; }
  }
}

.mono-text {
  font-family: $font-mono; font-size: 12px;
  color: $color-primary-deep;
}

.text-muted {
  color: $color-text-muted;
}
</style>
