<template>
  <div class="dict-type-mgmt">
    <!-- Search -->
    <div class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="字典名称">
          <el-input v-model="query.dictName" placeholder="字典名称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="字典类型">
          <el-input v-model="query.dictType" placeholder="字典类型" clearable style="width:180px" />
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
        <el-button type="primary" @click="openForm()" v-if="hasPerm('system:dict:add')">
          <el-icon><Plus /></el-icon>新增
        </el-button>
        <el-button
          type="danger"
          :disabled="selectedIds.length === 0"
          @click="handleBatchDelete"
          v-if="hasPerm('system:dict:remove')"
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
        :data="dictTypeList"
        v-loading="tableLoading"
        stripe
        @selection-change="onSelect"
        style="width:100%"
      >
        <el-table-column type="selection" width="44" />
        <el-table-column prop="dictId" label="字典编号" width="100" align="center" />
        <el-table-column label="字典名称" min-width="160">
          <template #default="{ row }">
            <!-- 点击字典名称跳转到字典数据页面 -->
            <el-link type="primary" :underline="false" @click="goDictData(row)">
              {{ row.dictName }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column label="字典类型" min-width="180">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="goDictData(row)">
              <span class="mono-text">{{ row.dictType }}</span>
            </el-link>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status).type" effect="plain" size="small">
              {{ getStatusTag(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openForm(row.dictId)"
              v-if="hasPerm('system:dict:edit')">修改</el-button>
            <el-button link type="primary" size="small" @click="goDictData(row)">数据</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)"
              v-if="hasPerm('system:dict:remove')">删除</el-button>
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

    <!-- DictForm Dialog -->
    <DictForm ref="dictFormRef" @submit="loadList" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Delete, Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { listDictType, deleteDictType } from '@/api/system/dict'
import type { SysDictType } from '@/api/system/dict'
import { useDict, useDictTag } from '@/composables/useDict'
import DictForm from './DictForm.vue'

const router = useRouter()
const userStore = useUserStore()
const dictFormRef = ref<InstanceType<typeof DictForm>>()

const statusOptions = useDict('sys_normal_disable')
const getStatusTag = useDictTag('sys_normal_disable')

const dictTypeList = ref<SysDictType[]>([])
const selectedIds = ref<number[]>([])
const tableLoading = ref(false)
const total = ref(0)

const query = reactive({
  pageNum: 1, pageSize: 10,
  dictName: '', dictType: '', status: '',
})

function hasPerm(perm: string) {
  return userStore.permissions?.includes('*:*:*') || userStore.permissions?.includes(perm)
}

// ===== Load =====
async function loadList() {
  tableLoading.value = true
  try {
    const params: Record<string, unknown> = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.dictName) params.dictName = query.dictName
    if (query.dictType) params.dictType = query.dictType
    if (query.status) params.status = query.status
    const res = await listDictType(params as never)
    dictTypeList.value = res.rows
    total.value = res.total
  } finally { tableLoading.value = false }
}

function handleSearch() { query.pageNum = 1; loadList() }
function handleReset() {
  query.dictName = ''; query.dictType = ''; query.status = ''
  query.pageNum = 1
  loadList()
}

// ===== Selection =====
function onSelect(rows: SysDictType[]) {
  selectedIds.value = rows.map(r => r.dictId)
}

// ===== Navigate to Dict Data =====
function goDictData(row: SysDictType) {
  router.push({ path: '/system/dict/data', query: { dictType: row.dictType } })
}

// ===== CRUD =====
function openForm(dictId?: number) { dictFormRef.value?.open(dictId) }

async function handleDelete(row: SysDictType) {
  try {
    await ElMessageBox.confirm(`确认删除字典类型「${row.dictName}」？\n注意：该字典下的所有字典数据将一并被引用失效。`, '警告', { type: 'warning', confirmButtonText: '确定' })
    await deleteDictType(String(row.dictId))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 个字典类型？`, '批量删除', { type: 'warning' })
    await deleteDictType(selectedIds.value.join(','))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

onMounted(() => { loadList() })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.dict-type-mgmt {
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
