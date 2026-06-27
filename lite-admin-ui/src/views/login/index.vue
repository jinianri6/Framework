<template>
  <div class="login-page">
    <!-- Left: Brand panel -->
    <div class="login-left">
      <div class="left-inner">
        <span class="brand-mark">LA</span>
        <h1>LiteAdmin</h1>
        <p class="brand-desc">轻量化后台管理系统</p>
        <div class="feature-list">
          <span>RBAC 权限模型</span>
          <span>动态路由菜单</span>
          <span>操作审计日志</span>
          <span>数据字典管理</span>
        </div>
      </div>
      <!-- floating orbs on left side only -->
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
    </div>

    <!-- Right: Form panel -->
    <div class="login-right">
      <div class="form-card">
        <h2>欢迎回来</h2>
        <p class="form-sub">登录您的管理账户</p>

        <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent>
          <div class="field">
            <el-icon class="field-icon"><User /></el-icon>
            <el-input v-model="form.username" placeholder="用户名" size="large" />
          </div>
          <div class="field">
            <el-icon class="field-icon"><Lock /></el-icon>
            <el-input v-model="form.password" type="password" placeholder="密码" size="large"
              show-password @keyup.enter="handleLogin" />
          </div>
          <button class="btn-login" :class="{ loading }" :disabled="loading" @click="handleLogin">
            <span v-if="!loading">登 录</span>
            <span v-else class="dots"><i></i><i></i><i></i></span>
          </button>
        </el-form>

        <p class="hint">默认账户：admin / admin123</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/store/modules/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const form = reactive({ username: 'admin', password: 'admin123' })
const rules: FormRules = {
  username: [{ required: true, message: '请填写用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请填写密码', trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push((route.query.redirect as string) || '/')
  } catch { /* handled */ }
  finally { loading.value = false }
}
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.login-page {
  display: flex; min-height: 100vh;
}

/* ===== Left: Brand ===== */
.login-left {
  flex: 0 0 46%;
  position: relative;
  background: linear-gradient(160deg, #f5ede0 0%, #faf4e8 40%, #fefaf4 100%);
  display: flex; align-items: center; justify-content: center;
  overflow: hidden;
}

.left-inner {
  position: relative; z-index: 1; text-align: center;
}

.brand-mark {
  display: inline-flex; align-items: center; justify-content: center;
  width: 52px; height: 52px; margin-bottom: 16px;
  font-size: 18px; font-weight: 700; letter-spacing: -0.5px;
  color: #fff;
  background: linear-gradient(135deg, $color-amber, $color-primary);
  border-radius: 14px;
  box-shadow: 0 6px 24px rgba(199, 98, 62, 0.25);
}

.login-left h1 {
  font-size: 30px; font-weight: 650; color: $color-text;
  letter-spacing: 1px; margin-bottom: 8px;
}

.brand-desc {
  font-size: 14px; color: $color-text-muted; letter-spacing: 2px;
  margin-bottom: 32px;
}

.feature-list {
  display: grid; grid-template-columns: 1fr 1fr; gap: 10px;
  max-width: 280px; margin: 0 auto;

  span {
    padding: 8px 0;
    font-size: 13px; color: $color-text-secondary;
    border-bottom: 1px solid rgba(190, 170, 140, 0.18);
  }
}

/* === Orbs === */
.orb {
  position: absolute; border-radius: 50%; filter: blur(80px);
  pointer-events: none;
  animation: orb-drift 14s ease-in-out infinite alternate;
}
.orb-1 {
  width: 340px; height: 340px;
  background: radial-gradient(circle, rgba(232,146,59,0.14) 0%, transparent 70%);
  top: -40px; right: -60px;
}
.orb-2 {
  width: 260px; height: 260px;
  background: radial-gradient(circle, rgba(199,98,62,0.10) 0%, transparent 70%);
  bottom: -60px; left: -40px;
  animation-delay: -5s;
}

@keyframes orb-drift {
  0%   { transform: translate(0,0) scale(1); }
  50%  { transform: translate(-20px,14px) scale(1.06); }
  100% { transform: translate(14px,-10px) scale(0.95); }
}

/* ===== Right: Form ===== */
.login-right {
  flex: 0 0 54%;
  display: flex; align-items: center; justify-content: center;
  background: $color-bg-deep;
}

.form-card {
  width: 380px; padding: 48px 40px;
  background: rgba(255,255,255,0.6);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(200,180,150,0.2);
  border-radius: 18px;
  box-shadow:
    0 4px 24px rgba(120,90,50,0.06),
    inset 0 1px 0 rgba(255,255,255,0.5);
  animation: float-up 0.5s $transition-spring both;
}

@keyframes float-up {
  from { opacity: 0; transform: translateY(16px) scale(0.98); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

.form-card h2 {
  font-size: 22px; font-weight: 600; color: $color-text; margin-bottom: 4px;
}

.form-sub {
  font-size: 13px; color: $color-text-muted; margin-bottom: 28px;
}

/* === Fields === */
.field {
  position: relative; margin-bottom: 16px;

  .field-icon {
    position: absolute; left: 14px; top: 50%; transform: translateY(-50%);
    z-index: 1; color: $color-text-muted; font-size: 17px;
    transition: color $transition-fast;
  }

  &:focus-within .field-icon { color: $color-primary; }

  :deep(.el-input__wrapper) {
    padding-left: 38px; height: 44px;
    background: rgba(255,252,248,0.65) !important;
    border: 1px solid rgba(190,165,135,0.3) !important;
    border-radius: 10px !important;
    transition: all $transition-smooth;

    &:hover {
      background: rgba(255,252,248,0.85) !important;
      border-color: rgba(190,165,135,0.5) !important;
    }
    &.is-focus {
      border-color: $color-primary !important;
      box-shadow: 0 0 0 3px rgba(199,98,62,0.1) !important;
    }
  }
}

/* === Button === */
.btn-login {
  width: 100%; height: 44px; margin-top: 10px;
  font-size: 15px; font-weight: 600; letter-spacing: 3px;
  color: #fff;
  background: linear-gradient(135deg, $color-amber, $color-primary);
  border: none; border-radius: 10px; cursor: pointer;
  position: relative; overflow: hidden;
  transition: all $transition-smooth;

  &::before {
    content: ''; position: absolute; inset: 0;
    background: linear-gradient(135deg, transparent 35%, rgba(255,255,255,0.2) 55%, transparent 75%);
    transform: translateX(-100%); transition: transform 0.6s;
  }

  &:hover:not(:disabled) {
    transform: translateY(-1px);
    box-shadow: 0 6px 24px rgba(199,98,62,0.3);
    &::before { transform: translateX(100%); }
  }

  &:disabled { opacity: 0.65; cursor: not-allowed; }
}

.dots {
  display: flex; gap: 5px; justify-content: center;
  i { width: 6px; height: 6px; border-radius: 50%; background: #fff;
      animation: dot-pop 0.8s ease-in-out infinite;
      &:nth-child(2) { animation-delay: 0.15s; }
      &:nth-child(3) { animation-delay: 0.3s; } }
}

@keyframes dot-pop {
  0%,80%,100% { transform: scale(0.5); opacity: 0.4; }
  40% { transform: scale(1); opacity: 1; }
}

.hint { margin-top: 20px; text-align: center; font-size: 12px; color: $color-text-muted; }

@media (max-width: 768px) {
  .login-left { display: none; }
  .login-right { flex: 1; }
  .form-card { width: 92%; padding: 32px 24px; }
}
</style>
