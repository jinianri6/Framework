<template>
  <div class="logininfor-mgmt">
    <!-- Search -->
    <div class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="登录账号">
          <el-input v-model="query.userName" placeholder="登录账号" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="登录IP">
          <el-input v-model="query.ipaddr" placeholder="登录IP" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="登录状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:110px">
            <el-option v-for="d in statusOptions" :key="d.dictValue" :label="d.dictLabel" :value="d.dictValue" />
          </el-select>
        </el-form-item>
        <el-form-item label="登录时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="—"
            start-placeholder="开始"
            end-placeholder="结束"
            value-format="YYYY-MM-DD"
            style="width:240px"
          />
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
        <el-button
          type="danger"
          :disabled="selectedIds.length === 0"
          @click="handleBatchDelete"
          v-if="hasPerm('system:logininfor:remove')"
        >
          <el-icon><Delete /></el-icon>删除
        </el-button>
        <el-button
          type="warning"
          @click="handleClean"
          v-if="hasPerm('system:logininfor:remove')"
        >
          <el-icon><Brush /></el-icon>清空
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-tooltip content="刷新"><el-button circle @click="loadList"><el-icon><Refresh /></el-icon></el-button></el-tooltip>
      </div>
    </div>

    <!-- Table -->
    <div class="table-card">
      <el-table
        :data="logininforList"
        v-loading="tableLoading"
        stripe
        @selection-change="onSelect"
        style="width:100%"
      >
        <el-table-column type="selection" width="44" />
        <el-table-column prop="infoId" label="日志编号" width="90" align="center" />
        <el-table-column prop="userName" label="登录账号" min-width="120" show-overflow-tooltip />
        <el-table-column prop="ipaddr" label="登录IP" min-width="140">
          <template #default="{ row }">
            <span v-if="row.ipaddr" class="mono-text">{{ row.ipaddr }}</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="loginLocation" label="登录地点" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.loginLocation">{{ row.loginLocation }}</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="browser" label="浏览器" min-width="120" show-overflow-tooltip />
        <el-table-column prop="os" label="操作系统" min-width="140" show-overflow-tooltip />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status).type" effect="plain" size="small">
              {{ getStatusTag(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="msg" label="提示信息" min-width="140" show-overflow-tooltip />
        <el-table-column prop="loginTime" label="登录时间" width="170" />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" size="small" @click="handleDelete(row)"
              v-if="hasPerm('system:logininfor:remove')">删除</el-button>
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Delete, Refresh, Brush } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { listLogininfor, deleteLogininfor, cleanLogininfor } from '@/api/system/log'
import type { SysLogininfor } from '@/api/system/log'
import { useDict, useDictTag } from '@/composables/useDict'

const userStore = useUserStore()

const statusOptions = useDict('sys_common_status')
const getStatusTag = useDictTag('sys_common_status')

const logininforList = ref<SysLogininfor[]>([])
const selectedIds = ref<number[]>([])
const tableLoading = ref(false)
const total = ref(0)
const dateRange = ref<[string, string] | null>(null)

const query = reactive({
  pageNum: 1, pageSize: 10,
  userName: '', ipaddr: '', status: '',
})

function hasPerm(perm: string) {
  return userStore.permissions?.includes('*:*:*') || userStore.permissions?.includes(perm)
}

// ===== Load =====
async function loadList() {
  tableLoading.value = true
  try {
    const params: Record<string, unknown> = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.userName) params.userName = query.userName
    if (query.ipaddr) params.ipaddr = query.ipaddr
    if (query.status) params.status = query.status
    if (dateRange.value && dateRange.value.length === 2) {
      params.beginTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    const res = await listLogininfor(params as never)
    logininforList.value = res.rows
    total.value = res.total
  } finally { tableLoading.value = false }
}

function handleSearch() { query.pageNum = 1; loadList() }
function handleReset() {
  query.userName = ''; query.ipaddr = ''; query.status = ''
  dateRange.value = null
  query.pageNum = 1
  loadList()
}

// ===== Selection =====
function onSelect(rows: SysLogininfor[]) {
  selectedIds.value = rows.map(r => r.infoId)
}

// ===== Delete / Clean =====
async function handleDelete(row: SysLogininfor) {
  try {
    await ElMessageBox.confirm(`确认删除登录日志「${row.infoId}」？`, '警告', { type: 'warning', confirmButtonText: '确定' })
    await deleteLogininfor(String(row.infoId))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 条登录日志？`, '批量删除', { type: 'warning' })
    await deleteLogininfor(selectedIds.value.join(','))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

async function handleClean() {
  try {
    await ElMessageBox.confirm('确认清空所有登录日志？此操作不可恢复！', '清空日志', { type: 'warning', confirmButtonText: '确定清空' })
    await cleanLogininfor()
    ElMessage.success('清空成功')
    loadList()
  } catch { /* cancelled */ }
}

onMounted(() => { loadList() })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.logininfor-mgmt {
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

.text-muted {
  color: $color-text-muted;
}

.table-foot {
  padding: 12px 16px;
  display: flex; justify-content: flex-end;
  border-top: 1px solid #f0edea;
}
</style>
