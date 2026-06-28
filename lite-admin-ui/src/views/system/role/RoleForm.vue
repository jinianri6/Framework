<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑角色' : '新增角色'"
    width="560px"
    destroy-on-close
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="role-form">
      <el-form-item label="角色名称" prop="roleName">
        <el-input v-model="form.roleName" placeholder="请输入角色名称" />
      </el-form-item>
      <el-form-item label="权限字符" prop="roleKey">
        <el-input v-model="form.roleKey" placeholder="如 system:user:list" />
      </el-form-item>
      <el-form-item label="显示顺序" prop="roleSort">
        <el-input-number v-model="form.roleSort" :min="0" :max="999" controls-position="right" style="width:100%" />
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio v-for="d in statusOptions" :key="d.dictValue" :value="d.dictValue">{{ d.dictLabel }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getRole, addRole, updateRole } from '@/api/system/role'
import type { SysRole } from '@/api/system/role'
import { useDict } from '@/composables/useDict'

const emit = defineEmits<{ (e: 'submit'): void }>()

const statusOptions = useDict('sys_normal_disable')

const visible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editId = ref<number>(0)

const form = reactive({
  roleName: '',
  roleKey: '',
  roleSort: 0,
  status: '0',
  remark: '',
})

const rules: FormRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入权限字符', trigger: 'blur' }],
  roleSort: [{ required: true, message: '请输入显示顺序', trigger: 'blur' }],
}

async function open(roleId?: number) {
  visible.value = true
  if (roleId) {
    isEdit.value = true
    editId.value = roleId
    const { data } = await getRole(roleId)
    Object.assign(form, {
      roleName: data.roleName,
      roleKey: data.roleKey,
      roleSort: data.roleSort ?? 0,
      status: data.status || '0',
      remark: data.remark || '',
    })
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload: Partial<SysRole> = { ...form }
    if (isEdit.value) {
      await updateRole({ roleId: editId.value, ...payload })
      ElMessage.success('修改成功')
    } else {
      await addRole(payload)
      ElMessage.success('新增成功')
    }
    visible.value = false
    emit('submit')
  } catch { /* handled */ }
  finally { submitting.value = false }
}

function onClosed() {
  formRef.value?.resetFields()
  Object.assign(form, { roleName: '', roleKey: '', roleSort: 0, status: '0', remark: '' })
  isEdit.value = false; editId.value = 0
}

defineExpose({ open })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.role-form {
  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner) { border-radius: $glass-radius-xs !important; }
}
</style>
