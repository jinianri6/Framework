<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑字典数据' : '新增字典数据'"
    width="600px"
    destroy-on-close
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="dict-data-form">
      <el-form-item label="字典类型" prop="dictType">
        <!-- 字典类型字段自动填充且禁用修改 -->
        <el-input v-model="form.dictType" disabled placeholder="字典类型" />
      </el-form-item>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="数据标签" prop="dictLabel">
            <el-input v-model="form.dictLabel" placeholder="如：男" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="数据键值" prop="dictValue">
            <el-input v-model="form.dictValue" placeholder="如：0" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="显示排序" prop="dictSort">
            <el-input-number v-model="form.dictSort" :min="0" :max="999" controls-position="right" style="width:100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="是否默认" prop="isDefault">
            <el-radio-group v-model="form.isDefault">
              <el-radio value="Y">是</el-radio>
              <el-radio value="N">否</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="表格回显样式" prop="listClass">
        <el-select v-model="form.listClass" placeholder="请选择" clearable style="width:100%">
          <el-option label="默认" value="" />
          <el-option label="主要（primary）" value="primary" />
          <el-option label="成功（success）" value="success" />
          <el-option label="信息（info）" value="info" />
          <el-option label="警告（warning）" value="warning" />
          <el-option label="危险（danger）" value="danger" />
        </el-select>
      </el-form-item>

      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio v-for="d in statusOptions" :key="d.dictValue" :value="d.dictValue">{{ d.dictLabel }}</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getDictData, addDictData, updateDictData } from '@/api/system/dict'
import type { SysDictData } from '@/api/system/dict'
import { useDict, clearDictCache } from '@/composables/useDict'

const props = defineProps<{ dictType: string }>()
const emit = defineEmits<{ (e: 'submit'): void }>()

const statusOptions = useDict('sys_normal_disable')

const visible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editId = ref<number>(0)

const form = reactive({
  dictType: '',
  dictLabel: '',
  dictValue: '',
  dictSort: 0,
  listClass: '',
  isDefault: 'N',
  status: '0',
  remark: '',
})

const rules: FormRules = {
  dictType: [{ required: true, message: '字典类型不能为空', trigger: 'blur' }],
  dictLabel: [{ required: true, message: '请输入数据标签', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入数据键值', trigger: 'blur' }],
  dictSort: [{ required: true, message: '请输入显示排序', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

// 字典类型 prop 变化时同步到表单
watch(() => props.dictType, (val) => {
  if (val && !isEdit.value) {
    form.dictType = val
  }
})

async function open(dictCode?: number) {
  visible.value = true
  // 新增时使用父组件传入的字典类型
  form.dictType = props.dictType
  if (dictCode) {
    isEdit.value = true
    editId.value = dictCode
    const { data } = await getDictData(dictCode)
    Object.assign(form, {
      dictType: data.dictType || props.dictType,
      dictLabel: data.dictLabel,
      dictValue: data.dictValue,
      dictSort: data.dictSort ?? 0,
      listClass: data.listClass || '',
      isDefault: data.isDefault || 'N',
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
    const payload: Partial<SysDictData> = { ...form }
    if (isEdit.value) {
      await updateDictData({ dictCode: editId.value, ...payload })
      ElMessage.success('修改成功')
    } else {
      await addDictData(payload)
      ElMessage.success('新增成功')
    }
    visible.value = false
    clearDictCache(props.dictType)
    emit('submit')
  } catch { /* handled */ }
  finally { submitting.value = false }
}

function onClosed() {
  formRef.value?.resetFields()
  Object.assign(form, {
    dictType: '', dictLabel: '', dictValue: '',
    dictSort: 0, listClass: '', isDefault: 'N',
    status: '0', remark: '',
  })
  isEdit.value = false; editId.value = 0
}

defineExpose({ open })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.dict-data-form {
  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner),
  :deep(.el-input-number) { border-radius: $glass-radius-xs !important; }
}
</style>
