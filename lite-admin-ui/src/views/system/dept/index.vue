<template>
  <div class="dept-mgmt">
    <!-- Search -->
    <div class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="部门名称">
          <el-input v-model="query.deptName" placeholder="部门名称" clearable style="width:180px" />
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
        <el-button type="primary" @click="openForm()" v-if="hasPerm('system:dept:add')">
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
        :data="deptList"
        v-loading="tableLoading"
        row-key="deptId"
        :tree-props="{ children: 'children' }"
        :default-expand-all="expandAll"
        border
        style="width:100%"
      >
        <el-table-column prop="deptName" label="部门名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="orderNum" label="排序" width="80" align="center" />
        <el-table-column prop="leader" label="负责人" width="120" align="center" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.leader">{{ row.leader }}</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="140" align="center">
          <template #default="{ row }">
            <span v-if="row.phone" class="mono-text">{{ row.phone }}</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.email" class="mono-text">{{ row.email }}</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status).type" effect="plain" size="small">
              {{ getStatusTag(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openForm(row.deptId)"
              v-if="hasPerm('system:dept:edit')">修改</el-button>
            <el-button link type="primary" size="small" @click="openForm(undefined, row)"
              v-if="hasPerm('system:dept:add')">新增子级</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)"
              v-if="hasPerm('system:dept:remove')">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- DeptForm Dialog -->
    <DeptForm ref="deptFormRef" @submit="loadList" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Refresh, Sort } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { listDept, deleteDept, buildDeptTree } from '@/api/system/dept'
import type { SysDept } from '@/api/system/dept'
import { useDict, useDictTag } from '@/composables/useDict'
import DeptForm from './DeptForm.vue'

const userStore = useUserStore()
const deptFormRef = ref<InstanceType<typeof DeptForm>>()

const statusOptions = useDict('sys_normal_disable')
const getStatusTag = useDictTag('sys_normal_disable')

const deptList = ref<SysDept[]>([])
const tableLoading = ref(false)
const expandAll = ref(true)
const refreshTable = ref(true)

const query = reactive({ deptName: '', status: '' })

function hasPerm(perm: string) {
  return userStore.permissions?.includes('*:*:*') || userStore.permissions?.includes(perm)
}

// ===== Load =====
async function loadList() {
  tableLoading.value = true
  try {
    const params: Record<string, unknown> = {}
    if (query.deptName) params.deptName = query.deptName
    if (query.status) params.status = query.status
    const res = await listDept(params)
    // 后端返回扁平列表，前端构建树（空 children 设为 null 避免假箭头）
    deptList.value = buildDeptTree(res.data || [])
  } finally { tableLoading.value = false }
}

function handleSearch() { loadList() }
function handleReset() { query.deptName = ''; query.status = ''; loadList() }

// ===== Expand toggle =====
async function toggleExpandAll() {
  refreshTable.value = false
  expandAll.value = !expandAll.value
  await nextTick()
  refreshTable.value = true
}

// ===== CRUD =====
function openForm(deptId?: number, parent?: SysDept) {
  deptFormRef.value?.open(deptId, parent)
}

async function handleDelete(row: SysDept) {
  try {
    await ElMessageBox.confirm(`确认删除部门「${row.deptName}」？\n注意：若存在子部门，需先删除子部门。`, '警告', { type: 'warning', confirmButtonText: '确定' })
    await deleteDept(row.deptId)
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

onMounted(() => { loadList() })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.dept-mgmt {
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
