<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑用户' : '新增用户'"
    width="600px"
    destroy-on-close
    :close-on-click-modal="false"
    @closed="onClosed"
  >
    <el-form ref="formRef" :model="form" :rules="getRules()" label-width="80px" class="user-form">
      <el-form-item label="登录账号" prop="userName">
        <el-input v-model="form.userName" :disabled="isEdit" placeholder="登录账号" />
      </el-form-item>
      <el-form-item label="用户昵称" prop="nickName">
        <el-input v-model="form.nickName" placeholder="用户昵称" />
      </el-form-item>
      <el-form-item v-if="!isEdit" label="密码" prop="password">
        <el-input v-model="form.password" type="password" placeholder="密码" show-password />
      </el-form-item>
      <el-form-item label="部门" prop="deptId">
        <el-tree-select
          v-model="form.deptId"
          :data="deptTree"
          :props="{ children: 'children', label: 'deptName', value: 'deptId' }"
          placeholder="选择部门"
          check-strictly
          style="width:100%"
        />
      </el-form-item>
      <el-form-item label="手机号" prop="phonenumber">
        <el-input v-model="form.phonenumber" placeholder="手机号" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="邮箱" />
      </el-form-item>
      <el-form-item label="性别">
        <el-radio-group v-model="form.sex">
          <el-radio v-for="d in sexOptions" :key="d.dictValue" :value="d.dictValue">{{ d.dictLabel }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio v-for="d in statusOptions" :key="d.dictValue" :value="d.dictValue">{{ d.dictLabel }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="form.roleIds" multiple placeholder="选择角色" style="width:100%">
          <el-option v-for="r in roleList" :key="r.roleId" :label="r.roleName" :value="r.roleId" />
        </el-select>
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
import { getUser, addUser, updateUser, getDeptTree, getRoleOptions } from '@/api/system'
import type { SysDept, SysRole } from '@/api/system/user'
import { useDict } from '@/composables/useDict'

const sexOptions = useDict('sys_user_sex')
const statusOptions = useDict('sys_normal_disable')

const emit = defineEmits<{ (e: 'submit'): void }>()

const visible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const editId = ref<number>(0)

const deptTree = ref<SysDept[]>([])
const roleList = ref<SysRole[]>([])

const form = reactive({
  userName: '', nickName: '', password: '', deptId: null as number | null,
  phonenumber: '', email: '', sex: '0', status: '0',
  roleIds: [] as number[],
})

const rules: FormRules = {
  userName: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  nickName: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 18, message: '密码6-18位', trigger: 'blur' },
  ],
  phonenumber: [
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' },
  ],
}

function getRules(): FormRules {
  const dynamic: FormRules = { ...rules }
  if (isEdit.value) {
    // 编辑时密码不校验 — 后端也不更新 password 字段
    dynamic.password = []
  }
  return dynamic
}

async function open(userId?: number) {
  visible.value = true
  const [deptRes, roleRes] = await Promise.all([getDeptTree(), getRoleOptions()])
  deptTree.value = deptRes.data
  roleList.value = (Array.isArray(roleRes.data) ? roleRes.data : (roleRes.data as any)?.rows) || []

  if (userId) {
    isEdit.value = true
    editId.value = userId
    const { data } = await getUser(userId)
    Object.assign(form, {
      userName: data.userName,
      nickName: data.nickName,
      password: '',
      deptId: data.deptId,
      phonenumber: data.phonenumber || '',
      email: data.email || '',
      sex: data.sex || '2',
      status: data.status || '0',
      roleIds: data.roles?.map((r: SysRole) => r.roleId) || [],
    })
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = { ...form }
    if (isEdit.value) {
      // 编辑时不发送 password 字段（空密码不更新，避免触发后端长度校验）
      delete (payload as any).password
      await updateUser({ userId: editId.value, ...payload } as never)
      ElMessage.success('修改成功')
    } else {
      await addUser(payload as never)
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
    userName: '', nickName: '', password: '', deptId: null,
    phonenumber: '', email: '', sex: '0', status: '0', roleIds: [],
  })
  isEdit.value = false; editId.value = 0
}

defineExpose({ open })
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.user-form {
  :deep(.el-input__wrapper) { border-radius: $glass-radius-xs !important; }
}
</style>
