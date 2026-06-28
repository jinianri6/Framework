<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑部门' : '新增部门'"
    width="640px"
    destroy-on-close
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="dept-form">
      <!-- 上级部门 -->
      <el-form-item label="上级部门" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="parentTreeOptions"
          :props="{ children: 'children', label: 'label', value: 'id' }"
          :render-after-expand="false"
          :check-strictly="true"
          placeholder="选择上级部门"
          style="width:100%"
        />
      </el-form-item>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="部门名称" prop="deptName">
            <el-input v-model="form.deptName" placeholder="部门名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="显示排序" prop="orderNum">
            <el-input-number v-model="form.orderNum" :min="0" :max="999" controls-position="right" style="width:100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="负责人" prop="leader">
            <el-input v-model="form.leader" placeholder="负责人姓名" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="form.phone" placeholder="联系电话" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="邮箱地址" />
      </el-form-item>

      <el-form-item label="部门状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio v-for="d in statusOptions" :key="d.dictValue" :value="d.dictValue">{{ d.dictLabel }}</el-radio>
        </el-radio-group>
      </el-form-item>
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
import { getDept, addDept, updateDept, listDept, buildDeptTree, deptTreeToSelect } from '@/api/system/dept'
import type { SysDept, DeptTreeSelect } from '@/api/system/dept'
import { useDict } from '@/composables/useDict'

const emit = defineEmits<{ (e: 'submit'): void }>()

const statusOptions = useDict('sys_normal_disable')

const visible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editId = ref<number>(0)

const deptTreeData = ref<SysDept[]>([])

const form = reactive({
  parentId: 0 as number,
  deptName: '',
  orderNum: 0,
  leader: '',
  phone: '',
  email: '',
  status: '0',
})

// 上级部门树选项：含「主类目」根节点（id=0）
const parentTreeOptions = computed((): DeptTreeSelect[] => {
  return deptTreeToSelect(deptTreeData.value)
})

const rules: FormRules = {
  parentId: [{ required: true, message: '请选择上级部门', trigger: 'change' }],
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  orderNum: [{ required: true, message: '请输入显示排序', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$|^0\d{2,3}-?\d{7,8}$/, message: '请输入正确的手机号或座机号', trigger: 'blur' }],
}

async function open(deptId?: number, parent?: SysDept) {
  visible.value = true
  // 加载部门树用于上级部门选择器
  const listRes = await listDept()
  deptTreeData.value = buildDeptTree(listRes.data || [])

  if (deptId) {
    // 编辑：排除自身及其子部门（防止把自己挂到自己下面）
    // 这里简单实现：直接展示完整树，提交时由后端校验循环引用
    isEdit.value = true
    editId.value = deptId
    const { data } = await getDept(deptId)
    Object.assign(form, {
      parentId: data.parentId ?? 0,
      deptName: data.deptName,
      orderNum: data.orderNum ?? 0,
      leader: data.leader || '',
      phone: data.phone || '',
      email: data.email || '',
      status: data.status || '0',
    })
  } else if (parent) {
    // 新增子级：预填上级部门
    form.parentId = parent.deptId
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  // 编辑时禁止将上级设为自己
  if (isEdit.value && form.parentId === editId.value) {
    ElMessage.error('上级部门不能选择自己')
    return
  }
  submitting.value = true
  try {
    const payload: Partial<SysDept> = { ...form }
    if (isEdit.value) {
      await updateDept({ deptId: editId.value, ...payload })
      ElMessage.success('修改成功')
    } else {
      await addDept(payload)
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
    parentId: 0, deptName: '', orderNum: 0,
    leader: '', phone: '', email: '', status: '0',
  })
  isEdit.value = false; editId.value = 0
  deptTreeData.value = []
}

defineExpose({ open })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.dept-form {
  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner),
  :deep(.el-input-number) { border-radius: $glass-radius-xs !important; }
}
</style>
