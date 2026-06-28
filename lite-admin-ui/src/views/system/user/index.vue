<template>
  <div class="user-mgmt">
    <!-- Left: Dept Tree -->
    <aside class="left-col">
      <div class="tree-card">
        <div class="tree-head">
          <h3>部门结构</h3>
          <el-icon :size="15"><OfficeBuilding /></el-icon>
        </div>
        <div class="tree-filter">
          <el-input v-model="treeFilter" placeholder="搜索部门..." size="small" clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>
        <div class="tree-body">
          <el-tree
            ref="treeRef"
            :data="deptTree"
            :props="{ children: 'children', label: 'deptName', value: 'deptId' }"
            :filter-node-method="filterDept"
            :default-expand-all="true"
            highlight-current
            node-key="deptId"
            @node-click="onDeptClick"
          >
            <template #default="{ data }">
              <span class="tree-node">
                <span class="tree-dot"></span>
                {{ data.deptName }}
                <span class="tree-count" v-if="data.children?.length">{{ data.children.length }}</span>
              </span>
            </template>
          </el-tree>
        </div>
      </div>
    </aside>

    <!-- Right: Table area -->
    <main class="right-col">
      <!-- Search -->
      <div class="search-card">
        <el-form :model="query" inline>
          <el-form-item label="用户名">
            <el-input v-model="query.userName" placeholder="用户名" clearable style="width:160px" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="query.phonenumber" placeholder="手机号" clearable style="width:160px" />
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
          <el-button type="primary" @click="openForm()" v-if="hasPerm('system:user:add')">
            <el-icon><Plus /></el-icon>新增
          </el-button>
          <el-button
            type="danger"
            :disabled="selectedIds.length === 0"
            @click="handleBatchDelete"
            v-if="hasPerm('system:user:remove')"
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
          :data="userList"
          v-loading="tableLoading"
          stripe
          @selection-change="onSelect"
          style="width:100%"
        >
          <el-table-column type="selection" width="44" />
          <el-table-column prop="userId" label="编号" width="70" align="center" />
          <el-table-column prop="userName" label="用户名" min-width="100" show-overflow-tooltip />
          <el-table-column prop="nickName" label="昵称" min-width="100" show-overflow-tooltip />
          <el-table-column prop="deptName" label="部门" min-width="100" show-overflow-tooltip />
          <el-table-column prop="phonenumber" label="手机号" width="130" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-switch
                :model-value="row.status === '0'"
                :disabled="row.userId === 1"
                active-color="#0d9488"
                @change="(v: boolean) => handleStatusChange(row, v)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="openForm(row.userId)"
                v-if="hasPerm('system:user:edit')">修改</el-button>
              <el-button link type="danger" size="small" @click="handleDelete(row)"
                v-if="hasPerm('system:user:remove')">删除</el-button>
              <el-button link type="warning" size="small" @click="openResetPwd(row)"
                v-if="hasPerm('system:user:resetPwd')">重置</el-button>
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
    </main>

    <!-- UserForm Dialog -->
    <UserForm ref="userFormRef" @submit="loadList" />

    <!-- ResetPwd Dialog -->
    <ResetPwd ref="resetPwdRef" @submit="loadList" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Plus, Delete, Refresh, OfficeBuilding, User, Setting,
} from '@element-plus/icons-vue'
import type { ElTree } from 'element-plus'
import { useUserStore } from '@/store/modules/user'
import { listUser, deleteUser, changeUserStatus, getDeptTree } from '@/api/system'
import type { UserInfo, SysDept } from '@/api/system/user'
import { useDict } from '@/composables/useDict'
import UserForm from './UserForm.vue'
import ResetPwd from './ResetPwd.vue'

const statusOptions = useDict('sys_normal_disable')

const userStore = useUserStore()
const treeRef = ref<InstanceType<typeof ElTree>>()
const userFormRef = ref<InstanceType<typeof UserForm>>()
const resetPwdRef = ref<InstanceType<typeof ResetPwd>>()

const treeFilter = ref('')
const deptTree = ref<SysDept[]>([])
const userList = ref<UserInfo[]>([])
const selectedIds = ref<number[]>([])
const tableLoading = ref(false)
const total = ref(0)

const query = reactive({
  pageNum: 1, pageSize: 10,
  userName: '', phonenumber: '', status: '',
  deptId: null as number | null,
})

function hasPerm(perm: string) {
  return userStore.permissions?.includes('*:*:*') || userStore.permissions?.includes(perm)
}

// ===== Load =====
async function loadDeptTree() {
  const res = await getDeptTree()
  deptTree.value = res.data
}

async function loadList() {
  tableLoading.value = true
  try {
    const params: Record<string, unknown> = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.userName) params.userName = query.userName
    if (query.phonenumber) params.phonenumber = query.phonenumber
    if (query.status) params.status = query.status
    if (query.deptId) params.deptId = query.deptId
    const res = await listUser(params as never)
    userList.value = res.rows
    total.value = res.total
  } finally { tableLoading.value = false }
}

function handleSearch() { query.pageNum = 1; loadList() }
function handleReset() {
  query.userName = ''; query.phonenumber = ''; query.status = ''; query.deptId = null
  query.pageNum = 1
  loadList()
}

// ===== Dept tree =====
function filterDept(value: string, data: SysDept) {
  return data.deptName?.includes(value) ?? false
}
function onDeptClick(data: SysDept) {
  query.deptId = data.deptId
  query.pageNum = 1
  loadList()
}

watch(treeFilter, (v) => treeRef.value?.filter(v))

// ===== Selection =====
function onSelect(rows: UserInfo[]) {
  selectedIds.value = rows.map(r => r.userId)
}

// ===== Status =====
async function handleStatusChange(row: UserInfo, v: boolean) {
  try {
    await ElMessageBox.confirm(`确认${v ? '启用' : '停用'}用户「${row.userName}」？`, '提示', { type: 'warning' })
    await changeUserStatus({ userId: row.userId, status: v ? '0' : '1' })
    ElMessage.success('操作成功')
    loadList()
  } catch { /* cancelled */ }
}

// ===== CRUD =====
function openForm(userId?: number) { userFormRef.value?.open(userId!) }
async function handleDelete(row: UserInfo) {
  try {
    await ElMessageBox.confirm(`确认删除用户「${row.userName}」？`, '警告', { type: 'warning', confirmButtonText:'确定' })
    await deleteUser(String(row.userId))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 个用户？`, '批量删除', { type: 'warning' })
    await deleteUser(selectedIds.value.join(','))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

function openResetPwd(row: UserInfo) { resetPwdRef.value?.open(row) }

onMounted(() => { loadDeptTree(); loadList() })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.user-mgmt {
  display: flex; gap: 18px;
  height: calc(100vh - #{$navbarHeight} - #{$tagsViewHeight} - 40px);
}

/* ===== Left Dept Tree ===== */
.left-col {
  width: 240px; flex-shrink: 0;
}

.tree-card {
  height: 100%; display: flex; flex-direction: column;
  background: $obsidian-900;
  border: 1px solid $obsidian-line;
  border-radius: $glass-radius;
  overflow: hidden;
}

.tree-head {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16px 16px 12px;
  h3 {
    font-family: $font-display; font-size: 15px; font-weight: 700;
    color: $color-dark-text;
  }
  .el-icon { color: $color-gold; }
}

.tree-filter {
  padding: 0 12px 10px;
  :deep(.el-input__wrapper) {
    background: $obsidian-800 !important;
    border: 1px solid $obsidian-line !important;
    border-radius: $glass-radius-xs !important;
  }
  :deep(.el-input__inner) { color: $color-dark-text; }
}

.tree-body {
  flex: 1; overflow: auto; padding: 4px 8px;

  :deep(.el-tree) {
    background: transparent; color: $color-dark-text-soft;
    .el-tree-node__content {
      height: 36px; padding-right: 8px; border-radius: 6px;
      transition: all $transition-fast;
      &:hover { background: $obsidian-800; }
    }
    .el-tree-node.is-current > .el-tree-node__content {
      background: rgba(234,88,12,0.15);
    }
    .el-tree-node__expand-icon { color: $color-dark-text-mute; }
  }
}

.tree-node {
  display: flex; align-items: center; gap: 8px; font-size: 13px;
}

.tree-dot {
  width: 5px; height: 5px; border-radius: 50%; background: $color-gold; flex-shrink: 0;
}

.tree-count {
  margin-left: auto;
  font-family: $font-mono; font-size: 10.5px;
  color: $color-dark-text-mute;
  padding: 1px 6px;
  background: $obsidian-800; border-radius: 10px;
}

/* ===== Right ===== */
.right-col {
  flex: 1; display: flex; flex-direction: column; gap: 12px;
  min-width: 0;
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

.table-foot {
  padding: 12px 16px;
  display: flex; justify-content: flex-end;
  border-top: 1px solid #f0edea;
}

/* responsive */
@media (max-width: 900px) {
  .user-mgmt { flex-direction: column; height: auto; }
  .left-col { width: 100%; }
  .tree-card { height: 280px; }
}
</style>
