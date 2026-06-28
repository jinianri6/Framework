<template>
  <div class="operlog-mgmt">
    <!-- Search -->
    <div class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="模块标题">
          <el-input v-model="query.title" placeholder="模块标题" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="操作人员">
          <el-input v-model="query.operName" placeholder="操作人员" clearable style="width:140px" />
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select v-model="query.businessType" placeholder="全部" clearable style="width:120px">
            <el-option v-for="(label, val) in BUSINESS_TYPE_MAP" :key="val" :label="label" :value="Number(val)" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:110px">
            <el-option v-for="d in statusOptions" :key="d.dictValue" :label="d.dictLabel" :value="d.dictValue" />
          </el-select>
        </el-form-item>
        <el-form-item label="请求方式">
          <el-select v-model="query.requestMethod" placeholder="全部" clearable style="width:110px">
            <el-option label="GET" value="GET" />
            <el-option label="POST" value="POST" />
            <el-option label="PUT" value="PUT" />
            <el-option label="DELETE" value="DELETE" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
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
          v-if="hasPerm('system:operlog:remove')"
        >
          <el-icon><Delete /></el-icon>删除
        </el-button>
        <el-button
          type="warning"
          @click="handleClean"
          v-if="hasPerm('system:operlog:remove')"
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
        :data="operLogList"
        v-loading="tableLoading"
        stripe
        @selection-change="onSelect"
        style="width:100%"
      >
        <el-table-column type="selection" width="44" />
        <el-table-column prop="operId" label="日志编号" width="90" align="center" />
        <el-table-column prop="title" label="模块标题" min-width="120" show-overflow-tooltip />
        <el-table-column label="业务类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="BUSINESS_TYPE_TAG[row.businessType] || 'info'" effect="light" size="small">
              {{ BUSINESS_TYPE_MAP[row.businessType] || '其它' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="请求方式" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.requestMethod" :type="methodTag(row.requestMethod)" effect="plain" size="small">
              {{ row.requestMethod }}
            </el-tag>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="operName" label="操作人员" width="120" show-overflow-tooltip />
        <el-table-column prop="deptName" label="部门" width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.deptName">{{ row.deptName }}</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="operIp" label="操作IP" width="140">
          <template #default="{ row }">
            <span v-if="row.operIp" class="mono-text">{{ row.operIp }}</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="operLocation" label="操作地点" min-width="140" show-overflow-tooltip />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status).type" effect="plain" size="small">
              {{ getStatusTag(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operTime" label="操作时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDetail(row)">详情</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)"
              v-if="hasPerm('system:operlog:remove')">删除</el-button>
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

    <!-- Detail Drawer -->
    <el-drawer v-model="detailVisible" title="操作日志详情" size="560px" direction="rtl">
      <div v-if="currentLog" class="detail-content">
        <div class="detail-row"><span class="label">日志编号：</span><span>{{ currentLog.operId }}</span></div>
        <div class="detail-row"><span class="label">模块标题：</span><span>{{ currentLog.title }}</span></div>
        <div class="detail-row">
          <span class="label">业务类型：</span>
          <el-tag :type="BUSINESS_TYPE_TAG[currentLog.businessType] || 'info'" effect="light" size="small">
            {{ BUSINESS_TYPE_MAP[currentLog.businessType] || '其它' }}
          </el-tag>
        </div>
        <div class="detail-row"><span class="label">请求方式：</span>{{ currentLog.requestMethod || '—' }}</div>
        <div class="detail-row"><span class="label">操作人员：</span>{{ currentLog.operName }}</div>
        <div class="detail-row"><span class="label">部门名称：</span>{{ currentLog.deptName || '—' }}</div>
        <div class="detail-row"><span class="label">请求URL：</span><span class="mono-text break">{{ currentLog.operUrl }}</span></div>
        <div class="detail-row"><span class="label">操作IP：</span><span class="mono-text">{{ currentLog.operIp }}</span></div>
        <div class="detail-row"><span class="label">操作地点：</span>{{ currentLog.operLocation || '—' }}</div>
        <div class="detail-row">
          <span class="label">操作状态：</span>
          <el-tag :type="getStatusTag(currentLog.status).type" effect="plain" size="small">
            {{ getStatusTag(currentLog.status).label }}
          </el-tag>
        </div>
        <div class="detail-row"><span class="label">操作时间：</span>{{ currentLog.operTime }}</div>
        <div class="detail-block">
          <div class="label">请求方法：</div>
          <pre class="code-block">{{ currentLog.method || '—' }}</pre>
        </div>
        <div class="detail-block">
          <div class="label">请求参数：</div>
          <pre class="code-block">{{ formatJson(currentLog.operParam) }}</pre>
        </div>
        <div class="detail-block">
          <div class="label">返回结果：</div>
          <pre class="code-block">{{ formatJson(currentLog.jsonResult) }}</pre>
        </div>
        <div v-if="currentLog.status === 1" class="detail-block">
          <div class="label">错误信息：</div>
          <pre class="code-block error">{{ currentLog.errorMsg || '—' }}</pre>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Delete, Refresh, Brush } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { listOperLog, deleteOperLog, cleanOperLog, BUSINESS_TYPE_MAP, BUSINESS_TYPE_TAG } from '@/api/system/log'
import type { SysOperLog } from '@/api/system/log'
import { useDict, useDictTag } from '@/composables/useDict'

const userStore = useUserStore()

const statusOptions = useDict('sys_common_status')
const getStatusTag = useDictTag('sys_common_status')

const operLogList = ref<SysOperLog[]>([])
const selectedIds = ref<number[]>([])
const tableLoading = ref(false)
const total = ref(0)
const dateRange = ref<[string, string] | null>(null)

const detailVisible = ref(false)
const currentLog = ref<SysOperLog | null>(null)

const query = reactive({
  pageNum: 1, pageSize: 10,
  title: '', operName: '', businessType: undefined as number | undefined,
  status: undefined as number | undefined, requestMethod: '',
})

function hasPerm(perm: string) {
  return userStore.permissions?.includes('*:*:*') || userStore.permissions?.includes(perm)
}

// ===== Load =====
async function loadList() {
  tableLoading.value = true
  try {
    const params: Record<string, unknown> = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.title) params.title = query.title
    if (query.operName) params.operName = query.operName
    if (query.businessType !== undefined) params.businessType = query.businessType
    if (query.status !== undefined) params.status = query.status
    if (query.requestMethod) params.requestMethod = query.requestMethod
    if (dateRange.value && dateRange.value.length === 2) {
      params.beginTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    const res = await listOperLog(params as never)
    operLogList.value = res.rows
    total.value = res.total
  } finally { tableLoading.value = false }
}

function handleSearch() { query.pageNum = 1; loadList() }
function handleReset() {
  query.title = ''; query.operName = ''
  query.businessType = undefined; query.status = undefined; query.requestMethod = ''
  dateRange.value = null
  query.pageNum = 1
  loadList()
}

// ===== Selection =====
function onSelect(rows: SysOperLog[]) {
  selectedIds.value = rows.map(r => r.operId)
}

// ===== Detail =====
function openDetail(row: SysOperLog) {
  currentLog.value = row
  detailVisible.value = true
}

// ===== Helpers =====
function methodTag(m: string): 'primary' | 'success' | 'warning' | 'danger' | 'info' {
  if (m === 'GET') return 'success'
  if (m === 'POST') return 'primary'
  if (m === 'PUT') return 'warning'
  if (m === 'DELETE') return 'danger'
  return 'info'
}

/** 尝试格式化 JSON 字符串，失败则原样返回 */
function formatJson(str: string): string {
  if (!str) return '—'
  try {
    return JSON.stringify(JSON.parse(str), null, 2)
  } catch {
    return str
  }
}

// ===== Delete / Clean =====
async function handleDelete(row: SysOperLog) {
  try {
    await ElMessageBox.confirm(`确认删除操作日志「${row.operId}」？`, '警告', { type: 'warning', confirmButtonText: '确定' })
    await deleteOperLog(String(row.operId))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 条操作日志？`, '批量删除', { type: 'warning' })
    await deleteOperLog(selectedIds.value.join(','))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

async function handleClean() {
  try {
    await ElMessageBox.confirm('确认清空所有操作日志？此操作不可恢复！', '清空日志', { type: 'warning', confirmButtonText: '确定清空' })
    await cleanOperLog()
    ElMessage.success('清空成功')
    loadList()
  } catch { /* cancelled */ }
}

onMounted(() => { loadList() })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.operlog-mgmt {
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
  &.break { word-break: break-all; }
}

.text-muted {
  color: $color-text-muted;
}

.table-foot {
  padding: 12px 16px;
  display: flex; justify-content: flex-end;
  border-top: 1px solid #f0edea;
}

// ===== Detail Drawer =====
.detail-content {
  padding: 0 20px 20px;
  font-size: 13px;
  color: $color-text;
}

.detail-row {
  display: flex; align-items: center;
  padding: 8px 0;
  border-bottom: 1px dashed #f0edea;
  .label { width: 90px; color: $color-text-secondary; flex-shrink: 0; }
}

.detail-block {
  margin-top: 12px;
  .label { color: $color-text-secondary; margin-bottom: 6px; font-size: 12.5px; }
}

.code-block {
  background: $color-bg-mid;
  border: 1px solid #efede8;
  border-radius: $glass-radius-xs;
  padding: 10px 12px;
  font-family: $font-mono;
  font-size: 12px;
  color: $color-text;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 240px;
  overflow: auto;
  margin: 0;

  &.error {
    background: #fef2f2;
    border-color: #fecaca;
    color: #b91c1c;
  }
}
</style>
