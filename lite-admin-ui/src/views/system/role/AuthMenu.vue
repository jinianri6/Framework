<template>
  <el-dialog
    v-model="visible"
    :title="`分配权限 - ${role?.roleName || ''}`"
    width="520px"
    destroy-on-close
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <div v-loading="loading" class="auth-tree-wrap">
      <div class="tree-toolbar">
        <el-checkbox v-model="expandAll" @change="toggleExpand">展开/折叠</el-checkbox>
        <el-checkbox v-model="checkAll" @change="toggleCheckAll">全选/全不选</el-checkbox>
        <el-checkbox v-model="checkStrictly">父子联动</el-checkbox>
      </div>
      <div class="tree-body">
        <el-tree
          ref="treeRef"
          :data="menuTree"
          :props="{ label: 'label', children: 'children' }"
          node-key="id"
          show-checkbox
          :check-strictly="!checkStrictly"
          :default-expand-all="true"
          @check="onCheck"
        >
          <template #default="{ data }">
            <span class="tree-node">
              <span class="node-label">{{ data.label }}</span>
              <span class="node-id">#{{ data.id }}</span>
            </span>
          </template>
        </el-tree>
      </div>
      <div class="tree-stats">
        <span>已选 <b>{{ checkedCount }}</b> 项</span>
        <span>半选 <b>{{ halfCheckedCount }}</b> 项</span>
        <span class="hint">提交时合并全选+半选节点</span>
      </div>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import type { ElTree } from 'element-plus'
import { getMenuTreeSelect } from '@/api/system/menu'
import { getRoleMenuIds, assignRoleMenu } from '@/api/system/role'
import type { MenuTreeSelect } from '@/api/system/menu'
import type { SysRole } from '@/api/system/role'

const emit = defineEmits<{ (e: 'submit'): void }>()

const visible = ref(false)
const loading = ref(false)
const submitting = ref(false)
const role = ref<SysRole | null>(null)
const treeRef = ref<InstanceType<typeof ElTree>>()

const menuTree = ref<MenuTreeSelect[]>([])
const expandAll = ref(true)
const checkAll = ref(false)
// 父子联动开关：true=联动（check-strictly=false），false=不联动（check-strictly=true）
const checkStrictly = ref(true)
const checkedCount = ref(0)
const halfCheckedCount = ref(0)

async function open(row: SysRole) {
  role.value = row
  visible.value = true
  loading.value = true
  // 回显阶段先用严格模式（不联动），避免父节点被自动全选
  checkStrictly.value = false
  try {
    const [treeRes, idsRes] = await Promise.all([
      getMenuTreeSelect(),
      getRoleMenuIds(row.roleId),
    ])
    menuTree.value = treeRes.data
    const checkedIds = idsRes.data || []
    await nextTick()
    // 严格模式下设置已选 keys（只勾选实际拥有的，不会级联勾选子节点）
    treeRef.value?.setCheckedKeys(checkedIds, false)
    updateStats()
    // 回显完成后开启父子联动，后续用户操作正常级联
    await nextTick()
    checkStrictly.value = true
  } finally {
    loading.value = false
  }
}

function onCheck() {
  updateStats()
}

function updateStats() {
  if (!treeRef.value) return
  checkedCount.value = treeRef.value.getCheckedKeys().length
  halfCheckedCount.value = treeRef.value.getHalfCheckedKeys().length
}

function toggleExpand(v: boolean | string | number) {
  const expand = Boolean(v)
  const traverse = (nodes: MenuTreeSelect[]) => {
    nodes.forEach(n => {
      const node = treeRef.value?.getNode(n.id)
      if (node) node.expanded = expand
      if (n.children && n.children.length) traverse(n.children)
    })
  }
  traverse(menuTree.value)
}

function toggleCheckAll(v: boolean | string | number) {
  const check = Boolean(v)
  if (check) {
    treeRef.value?.setCheckedKeys(collectAllIds(menuTree.value), false)
  } else {
    treeRef.value?.setCheckedKeys([], false)
  }
  updateStats()
}

function collectAllIds(nodes: MenuTreeSelect[]): number[] {
  const ids: number[] = []
  const walk = (list: MenuTreeSelect[]) => {
    list.forEach(n => {
      ids.push(n.id)
      if (n.children && n.children.length) walk(n.children)
    })
  }
  walk(nodes)
  return ids
}

async function handleSubmit() {
  if (!role.value) return
  submitting.value = true
  try {
    const checked = treeRef.value?.getCheckedKeys() as number[]
    const halfChecked = treeRef.value?.getHalfCheckedKeys() as number[]
    const menuIds = [...(checked || []), ...(halfChecked || [])]
    await assignRoleMenu({ roleId: role.value.roleId, menuIds })
    ElMessage.success('分配成功')
    visible.value = false
    emit('submit')
  } catch { /* handled */ }
  finally { submitting.value = false }
}

function onClosed() {
  menuTree.value = []
  role.value = null
  expandAll.value = true
  checkAll.value = false
  checkStrictly.value = true
  checkedCount.value = 0
  halfCheckedCount.value = 0
}

defineExpose({ open })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.auth-tree-wrap {
  display: flex; flex-direction: column; gap: 10px;
}

.tree-toolbar {
  display: flex; align-items: center; gap: 18px;
  padding: 8px 12px;
  background: $color-bg-mid;
  border-radius: $glass-radius-xs;
  font-size: 13px;
}

.tree-body {
  max-height: 380px; overflow: auto;
  border: 1px solid #efede8;
  border-radius: $glass-radius-xs;
  padding: 6px 10px;

  :deep(.el-tree) {
    background: transparent;
    .el-tree-node__content {
      height: 32px; border-radius: 6px;
      &:hover { background: $color-bg-mid; }
    }
  }
}

.tree-node {
  display: flex; align-items: center; gap: 8px; font-size: 13px;
  .node-label { color: $color-text; }
  .node-id {
    font-family: $font-mono; font-size: 11px;
    color: $color-text-muted;
  }
}

.tree-stats {
  display: flex; align-items: center; gap: 16px;
  padding: 8px 12px;
  background: rgba(234, 88, 12, 0.06);
  border-radius: $glass-radius-xs;
  font-size: 12.5px;
  color: $color-text-secondary;
  b {
    color: $color-primary; font-family: $font-mono;
    margin: 0 2px;
  }
  .hint {
    margin-left: auto; color: $color-text-muted; font-size: 11.5px;
  }
}
</style>
