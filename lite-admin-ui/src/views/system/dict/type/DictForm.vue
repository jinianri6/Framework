<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑字典类型' : '新增字典类型'"
    width="560px"
    destroy-on-close
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="dict-form">
      <el-form-item label="字典名称" prop="dictName">
        <el-input v-model="form.dictName" placeholder="如：用户性别" />
      </el-form-item>
      <el-form-item label="字典类型" prop="dictType">
        <el-input v-model="form.dictType" placeholder="如：sys_user_sex" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio v-for="d in statusOptions" :key="d.dictValue" :value="d.dictValue">{{ d.dictLabel }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="备注信息" />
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
import { getDictType, addDictType, updateDictType } from '@/api/system/dict'
import type { SysDictType } from '@/api/system/dict'
import { useDict } from '@/composables/useDict'

const emit = defineEmits<{ (e: 'submit'): void }>()

const statusOptions = useDict('sys_normal_disable')

const visible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editId = ref<number>(0)

const form = reactive({
  dictName: '',
  dictType: '',
  status: '0',
  remark: '',
})

const rules: FormRules = {
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  dictType: [
    { required: true, message: '请输入字典类型', trigger: 'blur' },
    { pattern: /^[a-z][a-z0-9_]*$/, message: '字典类型须以字母开头，仅含小写字母、数字、下划线', trigger: 'blur' },
  ],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

async function open(dictId?: number) {
  visible.value = true
  if (dictId) {
    isEdit.value = true
    editId.value = dictId
    const { data } = await getDictType(dictId)
    Object.assign(form, {
      dictName: data.dictName,
      dictType: data.dictType,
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
    const payload: Partial<SysDictType> = { ...form }
    if (isEdit.value) {
      await updateDictType({ dictId: editId.value, ...payload })
      ElMessage.success('修改成功')
    } else {
      await addDictType(payload)
      ElMessage.success('新增成功')
    }
    visible.value = false
    emit('submit')
  } catch { /* handled */ }
  finally { submitting.value = false }
}

function onClosed() {
  formRef.value?.resetFields()
  Object.assign(form, { dictName: '', dictType: '', status: '0', remark: '' })
  isEdit.value = false; editId.value = 0
}

defineExpose({ open })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.dict-form {
  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner) { border-radius: $glass-radius-xs !important; }
}
</style>
