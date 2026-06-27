<template>
  <el-dialog
    v-model="visible"
    title="重置密码"
    width="420px"
    destroy-on-close
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="用户名">
        <el-input :model-value="userName" disabled />
      </el-form-item>
      <el-form-item label="新密码" prop="password">
        <el-input v-model="form.password" type="password" placeholder="请输入新密码" show-password />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取 消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">确 定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { resetUserPwd } from '@/api/system'

const emit = defineEmits<{ (e: 'submit'): void }>()

const visible = ref(false)
const loading = ref(false)
const formRef = ref<FormInstance>()
const userName = ref('')
const userId = ref(0)

const form = reactive({ password: '' })

const rules: FormRules = {
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 18, message: '密码6-18位', trigger: 'blur' },
  ],
}

function open(row: { userId: number; userName: string }) {
  visible.value = true
  userId.value = row.userId
  userName.value = row.userName
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await resetUserPwd({ userId: userId.value, password: form.password })
    ElMessage.success('密码重置成功')
    visible.value = false
    emit('submit')
  } catch { /* handled */ }
  finally { loading.value = false }
}

function onClosed() {
  formRef.value?.resetFields()
  form.password = ''
}

defineExpose({ open })
</script>
