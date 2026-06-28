<template>
  <div class="profile">
    <!-- Left: User card -->
    <aside class="profile-side">
      <div class="user-card">
        <div class="avatar-wrap">
          <div class="avatar">{{ (userStore.name || 'A').slice(0,1).toUpperCase() }}</div>
          <div class="online-dot"></div>
        </div>
        <h2 class="card-name">{{ userStore.name || 'Admin' }}</h2>
        <span class="card-role">超级管理员</span>
        <div class="card-info">
          <div class="info-row">
            <span class="info-label">所属部门</span>
            <span class="info-value">若依科技</span>
          </div>
          <div class="info-row">
            <span class="info-label">注册时间</span>
            <span class="info-value">2026-06-26</span>
          </div>
        </div>
      </div>
    </aside>

    <!-- Right: Tabs -->
    <main class="profile-main">
      <div class="tab-card">
        <el-tabs v-model="activeTab">
          <!-- 基本资料 -->
          <el-tab-pane label="基本资料" name="info">
            <el-form ref="infoRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width:480px">
              <el-form-item label="用户名">
                <el-input :model-value="userStore.name" disabled />
              </el-form-item>
              <el-form-item label="昵称" prop="nickName">
                <el-input v-model="infoForm.nickName" />
              </el-form-item>
              <el-form-item label="手机号" prop="phonenumber">
                <el-input v-model="infoForm.phonenumber" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="infoForm.email" />
              </el-form-item>
              <el-form-item label="性别">
                <el-radio-group v-model="infoForm.sex">
                  <el-radio v-for="d in sexOptions" :key="d.dictValue" :value="d.dictValue">{{ d.dictLabel }}</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="infoLoading" @click="saveInfo">保存</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <!-- 修改密码 -->
          <el-tab-pane label="修改密码" name="pwd">
            <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="80px" style="max-width:400px">
              <el-form-item label="旧密码" prop="oldPassword">
                <el-input v-model="pwdForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="pwdForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="pwdLoading" @click="savePwd">保存并重新登录</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/modules/user'
import { updateUser } from '@/api/system'
import { useDict } from '@/composables/useDict'

const sexOptions = useDict('sys_user_sex')

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('info')

// ===== 基本资料 =====
const infoRef = ref<FormInstance>()
const infoLoading = ref(false)
const infoForm = reactive({
  nickName: '',
  phonenumber: '',
  email: '',
  sex: '2',
})

const infoRules: FormRules = {
  nickName: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phonenumber: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
}

async function saveInfo() {
  const valid = await infoRef.value?.validate().catch(() => false)
  if (!valid) return
  infoLoading.value = true
  try {
    await updateUser({
      userId: userStore.userInfo!.userId,
      userName: userStore.name,
      nickName: infoForm.nickName,
      phonenumber: infoForm.phonenumber,
      email: infoForm.email,
      sex: infoForm.sex,
    } as never)
    ElMessage.success('保存成功')
  } catch { /* handled */ }
  finally { infoLoading.value = false }
}

// ===== 修改密码 =====
const pwdRef = ref<FormInstance>()
const pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirm = (_rule: unknown, value: string, callback: (e?: Error) => void) => {
  if (value !== pwdForm.newPassword) callback(new Error('两次密码不一致'))
  else callback()
}

const pwdRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 18, message: '密码6-18位', trigger: 'blur' },
    { validator: (_r, v, cb) => v === pwdForm.oldPassword ? cb(new Error('新密码不能与旧密码相同')) : cb(), trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' },
  ],
}

async function savePwd() {
  const valid = await pwdRef.value?.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  try {
    // 调用修改密码接口
    const { resetUserPwd } = await import('@/api/system')
    await resetUserPwd({ userId: userStore.userInfo!.userId, password: pwdForm.newPassword })
    ElMessage.success('密码修改成功，即将跳转登录页')
    setTimeout(async () => {
      await userStore.logout()
      router.push('/login')
    }, 1500)
  } catch { /* handled */ }
  finally { pwdLoading.value = false }
}
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.profile {
  display: flex; gap: 20px;
}

/* ===== Side ===== */
.profile-side { width: 260px; flex-shrink: 0; }

.user-card {
  padding: 32px 24px;
  background: $obsidian-900;
  border: 1px solid $obsidian-line;
  border-radius: $glass-radius;
  text-align: center;
}

.avatar-wrap {
  position: relative; display: inline-block; margin-bottom: 16px;
}

.avatar {
  width: 72px; height: 72px;
  display: flex; align-items: center; justify-content: center;
  font-family: $font-display; font-size: 28px; font-weight: 800;
  color: #fff;
  background: linear-gradient(135deg, $color-amber, $color-primary);
  border-radius: 50%;
  box-shadow: $shadow-ember;
}

.online-dot {
  position: absolute; bottom: 4px; right: 4px;
  width: 14px; height: 14px; border-radius: 50%;
  background: #34d399; border: 3px solid $obsidian-900;
  box-shadow: 0 0 8px #34d399;
}

.card-name {
  font-family: $font-display; font-size: 20px; font-weight: 700;
  color: $color-dark-text; margin-bottom: 4px;
}

.card-role {
  font-size: 12px; color: $color-amber; letter-spacing: 1px;
  padding: 3px 12px; border-radius: 20px;
  background: rgba(234,88,12,0.12); border: 1px solid rgba(234,88,12,0.2);
}

.card-info {
  margin-top: 24px; display: flex; flex-direction: column; gap: 12px;
}

.info-row {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px 14px;
  background: $obsidian-800; border-radius: $glass-radius-xs;
}

.info-label { font-size: 12px; color: $color-dark-text-mute; }
.info-value { font-size: 13px; color: $color-dark-text-soft; font-weight: 500; }

/* ===== Main ===== */
.profile-main { flex: 1; min-width: 0; }

.tab-card {
  background: $color-bg-elevated;
  border: 1px solid #efede8;
  border-radius: $glass-radius-sm;
  padding: 24px;

  :deep(.el-tabs__header) { margin-bottom: 24px; }
  :deep(.el-tabs__item) { font-weight: 600; font-size: 14px; }
}

@media (max-width: 768px) {
  .profile { flex-direction: column; }
  .profile-side { width: 100%; }
}
</style>
