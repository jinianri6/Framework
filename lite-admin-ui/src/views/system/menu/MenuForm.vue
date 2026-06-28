<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑菜单' : '新增菜单'"
    width="640px"
    destroy-on-close
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="menu-form">
      <!-- 菜单类型 -->
      <el-form-item label="菜单类型" prop="menuType">
        <el-radio-group v-model="form.menuType">
          <el-radio v-for="d in menuTypeOptions" :key="d.dictValue" :value="d.dictValue">{{ d.dictLabel }}</el-radio>
        </el-radio-group>
      </el-form-item>

      <!-- 上级菜单 -->
      <el-form-item label="上级菜单" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="parentTreeOptions"
          :props="{ children: 'children', label: 'label', value: 'id' }"
          :render-after-expand="false"
          :check-strictly="true"
          placeholder="选择上级菜单"
          style="width:100%"
        />
      </el-form-item>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="菜单名称" prop="menuName">
            <el-input v-model="form.menuName" placeholder="菜单名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="显示排序" prop="orderNum">
            <el-input-number v-model="form.orderNum" :min="0" :max="999" controls-position="right" style="width:100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 路由地址：目录 / 菜单 显示 -->
      <el-form-item v-if="form.menuType !== 'F'" label="路由地址" prop="path">
        <el-input v-model="form.path" placeholder="如 user / system/role" />
      </el-form-item>

      <!-- 组件路径：仅菜单显示 -->
      <el-form-item v-if="form.menuType === 'C'" label="组件路径" prop="component">
        <el-input v-model="form.component" placeholder="如 system/user/index" />
      </el-form-item>

      <!-- 权限标识：菜单 / 按钮 显示 -->
      <el-form-item v-if="form.menuType !== 'M'" label="权限标识" prop="perms">
        <el-input v-model="form.perms" placeholder="如 system:user:list" />
      </el-form-item>

      <!-- 图标：目录 / 菜单 显示 -->
      <el-form-item v-if="form.menuType !== 'F'" label="菜单图标">
        <el-input v-model="form.icon" placeholder="图标名称（如 dashboard）" />
      </el-form-item>

      <el-row :gutter="16" v-if="form.menuType !== 'F'">
        <el-col :span="12">
          <el-form-item label="是否外链">
            <el-radio-group v-model="form.isFrame">
              <el-radio value="0">是</el-radio>
              <el-radio value="1">否</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="是否缓存">
            <el-radio-group v-model="form.isCache">
              <el-radio value="0">缓存</el-radio>
              <el-radio value="1">不缓存</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16" v-if="form.menuType !== 'F'">
        <el-col :span="12">
          <el-form-item label="显示状态">
            <el-radio-group v-model="form.visible">
              <el-radio value="0">显示</el-radio>
              <el-radio value="1">隐藏</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="菜单状态">
            <el-radio-group v-model="form.status">
              <el-radio v-for="d in statusOptions" :key="d.dictValue" :value="d.dictValue">{{ d.dictLabel }}</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getMenu, addMenu, updateMenu, getMenuTreeSelect } from '@/api/system/menu'
import type { SysMenu, MenuType, MenuTreeSelect } from '@/api/system/menu'
import { useDict } from '@/composables/useDict'

const emit = defineEmits<{ (e: 'submit'): void }>()

const statusOptions = useDict('sys_normal_disable')
const menuTypeOptions = useDict('sys_menu_type')

const visible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editId = ref<number>(0)

const menuTreeData = ref<MenuTreeSelect[]>([])

const form = reactive({
  parentId: 0 as number,
  menuType: 'M' as MenuType,
  menuName: '',
  orderNum: 0,
  path: '',
  component: '',
  perms: '',
  icon: '',
  isFrame: '1',
  isCache: '0',
  visible: '0',
  status: '0',
})

// 上级菜单树选项：含「主类目」根节点（id=0）
const parentTreeOptions = computed(() => {
  return [{
    id: 0,
    label: '主类目',
    children: menuTreeData.value,
  }] as MenuTreeSelect[]
})

const rules: FormRules = {
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  parentId: [{ required: true, message: '请选择上级菜单', trigger: 'change' }],
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  orderNum: [{ required: true, message: '请输入显示排序', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由地址', trigger: 'blur' }],
  component: [{ required: true, message: '请输入组件路径', trigger: 'blur' }],
  perms: [{ required: true, message: '请输入权限标识', trigger: 'blur' }],
}

async function open(menuId?: number, parent?: SysMenu) {
  visible.value = true
  // 加载菜单下拉树
  const treeRes = await getMenuTreeSelect()
  menuTreeData.value = treeRes.data || []

  if (menuId) {
    // 编辑
    isEdit.value = true
    editId.value = menuId
    const { data } = await getMenu(menuId)
    Object.assign(form, {
      parentId: data.parentId ?? 0,
      menuType: data.menuType || 'M',
      menuName: data.menuName,
      orderNum: data.orderNum ?? 0,
      path: data.path || '',
      component: data.component || '',
      perms: data.perms || '',
      icon: data.icon || '',
      isFrame: data.isFrame || '1',
      isCache: data.isCache || '0',
      visible: data.visible || '0',
      status: data.status || '0',
    })
  } else if (parent) {
    // 新增子级：预填上级菜单
    form.parentId = parent.menuId
    form.menuType = parent.menuType === 'M' ? 'C' : 'F'
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload: Partial<SysMenu> = { ...form }
    // 按钮类型不需要的字段置空，避免脏数据
    if (form.menuType === 'F') {
      payload.path = ''
      payload.component = ''
      payload.icon = ''
    } else if (form.menuType === 'M') {
      // 目录不需要组件路径与权限标识
      payload.component = ''
      payload.perms = ''
    }
    if (isEdit.value) {
      await updateMenu({ menuId: editId.value, ...payload })
      ElMessage.success('修改成功')
    } else {
      await addMenu(payload)
      ElMessage.success('新增成功')
    }
    visible.value = false
    emit('submit')
  } catch { /* handled */ }
  finally { submitting.value = false }
}

function onClosed() {
  formRef.value?.resetFields()
  Object.assign(form, {
    parentId: 0, menuType: 'M', menuName: '', orderNum: 0,
    path: '', component: '', perms: '', icon: '',
    isFrame: '1', isCache: '0', visible: '0', status: '0',
  })
  isEdit.value = false; editId.value = 0
  menuTreeData.value = []
}

defineExpose({ open })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.menu-form {
  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner),
  :deep(.el-input-number) { border-radius: $glass-radius-xs !important; }
}
</style>
