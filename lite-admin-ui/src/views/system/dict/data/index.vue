<template>
  <div class="dict-data-mgmt">
    <!-- Search -->
    <div class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="字典类型">
          <el-input v-model="query.dictType" placeholder="字典类型" clearable style="width:200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="字典标签">
          <el-input v-model="query.dictLabel" placeholder="字典标签" clearable style="width:180px" />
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
        <el-button type="primary" @click="openForm()" v-if="hasPerm('system:dict:add')" :disabled="!query.dictType">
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
        <el-tooltip content="返回字典类型">
          <el-button circle @click="goBack"><el-icon><Back /></el-icon></el-button>
        </el-tooltip>
        <el-tooltip content="刷新"><el-button circle @click="loadList"><el-icon><Refresh /></el-icon></el-button></el-tooltip>
      </div>
    </div>

    <!-- Table -->
    <div class="table-card">
      <el-table
        :data="dictDataList"
        v-loading="tableLoading"
        stripe
        @selection-change="onSelect"
        style="width:100%"
      >
        <el-table-column type="selection" width="44" />
        <el-table-column prop="dictCode" label="字典编码" width="100" align="center" />
        <el-table-column prop="dictLabel" label="字典标签" min-width="140">
          <template #default="{ row }">
            <!-- 若配置了 listClass，则用对应 tag 样式回显 -->
            <el-tag v-if="row.listClass && tagTypeList.includes(row.listClass as ListClassType)"
              :type="row.listClass as ListClassType" effect="light" size="small">
              {{ row.dictLabel }}
            </el-tag>
            <span v-else>{{ row.dictLabel }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="dictValue" label="字典键值" min-width="120">
          <template #default="{ row }">
            <span class="mono-text">{{ row.dictValue }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="dictType" label="字典类型" min-width="160">
          <template #default="{ row }">
            <span class="mono-text">{{ row.dictType }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="dictSort" label="排序" width="80" align="center" />
        <el-table-column label="默认" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault === 'Y'" type="warning" effect="plain" size="small">默认</el-tag>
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
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openForm(row.dictCode)"
              v-if="hasPerm('system:dict:edit')">修改</el-button>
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

    <!-- DictDataForm Dialog -->
    <DictDataForm ref="dictDataFormRef" :dict-type="query.dictType" @submit="loadList" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Delete, Refresh, Back } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { listDictData, deleteDictData } from '@/api/system/dict'
import type { SysDictData } from '@/api/system/dict'
import { useDict, useDictTag } from '@/composables/useDict'
import DictDataForm from './DictDataForm.vue'

type ListClassType = 'primary' | 'success' | 'info' | 'warning' | 'danger'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const dictDataFormRef = ref<InstanceType<typeof DictDataForm>>()

const statusOptions = useDict('sys_normal_disable')
const getStatusTag = useDictTag('sys_normal_disable')

const dictDataList = ref<SysDictData[]>([])
const selectedIds = ref<number[]>([])
const tableLoading = ref(false)
const total = ref(0)

// listClass 允许的样式类型
const tagTypeList: ListClassType[] = ['primary', 'success', 'info', 'warning', 'danger']

const query = reactive({
  pageNum: 1, pageSize: 10,
  dictType: '', dictLabel: '', status: '',
})

function hasPerm(perm: string) {
  return userStore.permissions?.includes('*:*:*') || userStore.permissions?.includes(perm)
}

// ===== Load =====
async function loadList() {
  if (!query.dictType) {
    ElMessage.warning('请先输入或从字典类型页跳转选择字典类型')
    return
  }
  tableLoading.value = true
  try {
    const params: Record<string, unknown> = {
      pageNum: query.pageNum, pageSize: query.pageSize,
      dictType: query.dictType,
    }
    if (query.dictLabel) params.dictLabel = query.dictLabel
    if (query.status) params.status = query.status
    const res = await listDictData(params as never)
    dictDataList.value = res.rows
    total.value = res.total
  } finally { tableLoading.value = false }
}

function handleSearch() { query.pageNum = 1; loadList() }
function handleReset() {
  // 重置不清空 dictType（因为是从 URL 带过来的）
  query.dictLabel = ''; query.status = ''
  query.pageNum = 1
  loadList()
}

// ===== Selection =====
function onSelect(rows: SysDictData[]) {
  selectedIds.value = rows.map(r => r.dictCode)
}

// ===== Back to Dict Type =====
function goBack() {
  router.push('/system/dict')
}

// ===== CRUD =====
function openForm(dictCode?: number) { dictDataFormRef.value?.open(dictCode) }

async function handleDelete(row: SysDictData) {
  try {
    await ElMessageBox.confirm(`确认删除字典数据「${row.dictLabel}」？`, '警告', { type: 'warning', confirmButtonText: '确定' })
    await deleteDictData(String(row.dictCode))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 条字典数据？`, '批量删除', { type: 'warning' })
    await deleteDictData(selectedIds.value.join(','))
    ElMessage.success('删除成功')
    loadList()
  } catch { /* cancelled */ }
}

// ===== Watch route.query.dictType（从字典类型页跳转过来时） =====
watch(() => route.query.dictType, (val) => {
  if (val && typeof val === 'string' && val !== query.dictType) {
    query.dictType = val
    query.pageNum = 1
    loadList()
  }
}, { immediate: false })

onMounted(() => {
  // 从 URL 携带 dictType 参数进入
  const dictType = route.query.dictType
  if (dictType && typeof dictType === 'string') {
    query.dictType = dictType
    loadList()
  }
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.dict-data-mgmt {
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
