<template>
  <div class="role-mgmt">
    <!-- Search -->
    <div class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="角色名称">
          <el-input v-model="query.roleName" placeholder="角色名称" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="权限字符">
          <el-input v-model="query.roleKey" placeholder="权限字符" clearable style="width:160px" />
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
        <el-button type="primary" @click="openForm()" v-if="hasPerm('system:role:add')">
          <el-icon><Plus /></el-icon>新增
        </el-button>
        <el-button
          type="danger"
          :disabled="selectedIds.length === 0"
          @click="handleBatchDelete"
          v-if="hasPerm('system:role:remove')"
        >
          <el-icon><Delete /></el-icon>删除
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-tooltip content="刷新"><el-button circle @click="loadList"><el-icon><Refresh /></el-icon></el-button></el-tooltip>
      </div>
    </div>

    <!-- Table -->
    <div class="table-card">
      <el-table
        :data="roleList"
        v-loading="tableLoading"
        stripe
        @selection-change="onSelect"
        style="width:100%"
      >
        <el-table-column type="selection" width="44" />
        <el-table-column prop="roleId" label="角色编号" width="90" align="center" />
        <el-table-column prop="roleName" label="角色名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="roleKey" label="权限字符" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="mono-text">{{ row.roleKey }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="roleSort" label="显示顺序" width="100" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === '0'"
              :disabled="row.roleId === 1"
              active-color="#0d9488"
              @change="(v: boolean) => handleStatusChange(row, v)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openForm(row.roleId)"
              v-if="hasPerm('system:role:edit')">修改</el-button>
            <el-button link type="warning" size="small" @click="openAuthMenu(row)"
              v-if="hasPerm('system:role:edit')">分配权限</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)"
              v-if="hasPerm('system:role:remove')">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="table-foot">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          background
          layout="total, sizes, prev, pager, next"
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </div>

    <!-- RoleForm Dialog -->
    <RoleForm ref="roleFormRef" @submit="loadList" />

    <!-- AuthMenu Dialog -->
    <AuthMenu ref="authMenuRef" @submit="loadList" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Delete, Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { listRole, deleteRole, changeRoleStatus } from '@/api/system/role'
import type { SysRole } from '@/api/system/role'
import { useDict } from '@/composables/useDict'
import RoleForm from './RoleForm.vue'
import AuthMenu from './AuthMenu.vue'

const userStore = useUserStore()
const roleFormRef = ref<InstanceType<typeof RoleForm>>()
const authMenuRef = ref<InstanceType<typeof AuthMenu>>()

const statusOptions = useDict('sys_normal_disable')

const roleList = ref<SysRole[]>([])
const selectedIds = ref<number[]>([])
const tableLoading = ref(false)
const total = ref(0)

const query = reactive({
  pageNum: 1, pageSize: 10,
  roleName: '', roleKey: '', status: '',
})

function hasPerm(perm: string) {
  return userStore.permissions?.includes('*:*:*') || userStore.permissions?.includes(perm)
}

// ===== Load =====
async function loadList() {
  tableLoading.value = true
  try {
    const params: Record<string, unknown> = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.roleName) params.roleName = query.roleName
    if (query.roleKey) params.roleKey = query.roleKey
    if (query.status) params.status = query.status
    const res = await listRole(params as never)
    roleList.value = res.rows
    total.value = res.total
  } finally { tableLoading.value = false }
}

function handleSearch() { query.pageNum = 1; loadList() }
function handleReset() {
  query.roleName = ''; query.roleKey = ''; query.status = ''
  query.pageNum = 1
  loadList()
}

// ===== Selection =====
function onSelect(rows: SysRole[]) {
  selectedIds.value = rows.map(r => r.roleId)
}

// ===== Status =====
async function handleStatusChange(row: SysRole, v: boolean) {
  const oldStatus = row.status
  try {
    await ElMessageBox.confirm(`确认${v ? '启用' : '停用'}角色「${row.roleName}」？`, '提示', { type: 'warning' })
    await changeRoleStatus({ roleId: row.roleId, status: v ? '0' : '1' })
    ElMessage.success('操作成功')
    loadList()
  } catch {
    // 失败/取消时回滚 switch
    row.status = oldStatus
  }
}

// ===== CRUD =====
function openForm(roleId?: number) { roleFormRef.value?.open(roleId) }
function openAuthMenu(row: SysRole) { authMenuRef.value?.open(row) }

async function handleDelete(row: SysRole) {
  try {
    await ElMessageBox.confirm(`确认删除角色「${row.roleName}」？`, '警告', { type: 'warning', confirmButtonText: '确定' })
    await deleteRole(String(row.roleId))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 个角色？`, '批量删除', { type: 'warning' })
    await deleteRole(selectedIds.value.join(','))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

onMounted(() => { loadList() })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.role-mgmt {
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
}

.table-card {
  flex: 1; display: flex; flex-direction: column;
  padding: 0; overflow: hidden;

  :deep(.el-table) {
    --el-table-border-color: #f0edea;
    .el-table__header th { background: $color-bg-mid; font-weight: 600; color: $color-text-secondary; font-size: 12.5px; }
  }
}

.mono-text {
  font-family: $font-mono; font-size: 12.5px;
  color: $color-primary-deep;
}

.table-foot {
  padding: 12px 16px;
  display: flex; justify-content: flex-end;
  border-top: 1px solid #f0edea;
}
</style>
