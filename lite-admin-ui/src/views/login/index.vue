<template>
  <div class="login-page">
    <!-- Left: Obsidian brand panel -->
    <aside class="brand-panel">
      <!-- decorative aurora layers -->
      <div class="aurora aurora-1"></div>
      <div class="aurora aurora-2"></div>
      <div class="aurora aurora-3"></div>
      <div class="grid-overlay"></div>

      <div class="brand-content">
        <header class="brand-top">
          <div class="brand-mark">
            <span>L</span>
          </div>
          <span class="brand-name">LiteAdmin</span>
        </header>

        <div class="brand-hero">
          <p class="kicker">EMBER CONSOLE · v1.0</p>
          <h1 class="hero-title">
            轻量<br /><em>而锋利</em>的<br />后台工程。
          </h1>
          <p class="hero-sub">
            为团队打造的极简权限中台 —— RBAC 动态路由、JWT 无状态鉴权、AOP 操作审计，开箱即用。
          </p>

          <ul class="feature-row">
            <li><span class="dot"></span>动态菜单</li>
            <li><span class="dot"></span>权限模型</li>
            <li><span class="dot"></span>审计日志</li>
            <li><span class="dot"></span>字典驱动</li>
          </ul>
        </div>

        <footer class="brand-foot">
          <span>© 2026 LiteAdmin</span>
          <span class="sep">·</span>
          <span>Crafted with Spring Boot & Vue 3</span>
        </footer>
      </div>
    </aside>

    <!-- Right: Form panel -->
    <main class="form-panel">
      <div class="form-wrap">
        <div class="form-head">
          <h2>欢迎回来</h2>
          <p>登录您的管理账户以继续</p>
        </div>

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

          <div class="field-row">
            <label class="remember">
              <input type="checkbox" v-model="remember" />
              <span>记住我</span>
            </label>
            <a class="forgot" href="javascript:;">忘记密码？</a>
          </div>

          <button class="btn-login" :class="{ loading }" :disabled="loading" @click="handleLogin">
            <span v-if="!loading" class="btn-label">登 录<el-icon class="btn-arr"><ArrowRight /></el-icon></span>
            <span v-else class="dots"><i></i><i></i><i></i></span>
          </button>
        </el-form>

        <div class="hint-card">
          <el-icon><InfoFilled /></el-icon>
          <span>默认账户 <b>admin</b> / <b>admin123</b></span>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, ArrowRight, InfoFilled } from '@element-plus/icons-vue'
import { getToken, setToken, removeToken } from '@/utils/auth'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/store/modules/user'
import Cookies from 'js-cookie'

const REMEMBER_KEY = 'lite-remember'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const remember = ref(false)
const form = reactive({ username: '', password: '' })
const rules: FormRules = {
  username: [{ required: true, message: '请填写用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请填写密码', trigger: 'blur' }],
}

// 初始化：若已登录直接跳转，否则检查记住密码
onMounted(() => {
  if (getToken()) {
    router.replace('/')
    return
  }
  const saved = Cookies.get(REMEMBER_KEY)
  if (saved) {
    try {
      const decoded = JSON.parse(atob(saved))
      form.username = decoded.u || ''
      form.password = decoded.p || ''
      remember.value = true
    } catch { Cookies.remove(REMEMBER_KEY) }
  }
})

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    // 记住密码
    if (remember.value) {
      Cookies.set(REMEMBER_KEY, btoa(JSON.stringify({ u: form.username, p: form.password })), { expires: 30 })
    } else {
      Cookies.remove(REMEMBER_KEY)
    }
    ElMessage.success('登录成功')
    router.push((route.query.redirect as string) || '/')
  } catch { /* handled */ }
  finally { loading.value = false }
}
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.login-page { display: flex; min-height: 100vh; }

/* ============================================================
   Left — Obsidian brand panel
   ============================================================ */
.brand-panel {
  flex: 0 0 52%;
  position: relative;
  display: flex; flex-direction: column;
  background: $obsidian-900;
  overflow: hidden;
  color: $color-dark-text;
}

/* aurora glow layers */
.aurora {
  position: absolute; border-radius: 50%;
  filter: blur(90px); pointer-events: none;
  animation: drift 18s ease-in-out infinite alternate,
             breathe-soft 4s ease-in-out infinite alternate;
}
.aurora-1 {
  width: 520px; height: 520px;
  background: radial-gradient(circle, rgba(234,88,12,0.42) 0%, transparent 65%);
  top: -120px; right: -100px;
  animation-delay: 0s, 0s;
}
.aurora-2 {
  width: 420px; height: 420px;
  background: radial-gradient(circle, rgba(245,158,11,0.26) 0%, transparent 65%);
  bottom: -80px; left: -60px;
  animation-delay: -6s, -2s;
}
.aurora-3 {
  width: 360px; height: 360px;
  background: radial-gradient(circle, rgba(124,58,237,0.18) 0%, transparent 65%);
  top: 40%; left: 35%;
  animation-delay: -11s, -4s;
}
@keyframes drift {
  0%   { transform: translate(0,0) scale(1); }
  50%  { transform: translate(-28px,20px) scale(1.08); }
  100% { transform: translate(22px,-16px) scale(0.94); }
}
@keyframes breathe-soft {
  0%,100% { opacity: 0.55; }
  50%     { opacity: 1; }
}

/* fine grid texture */
.grid-overlay {
  position: absolute; inset: 0;
  background-image:
    linear-gradient(rgba(255,240,210,0.025) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,240,210,0.025) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: radial-gradient(ellipse 70% 70% at 50% 50%, #000 30%, transparent 80%);
  -webkit-mask-image: radial-gradient(ellipse 70% 70% at 50% 50%, #000 30%, transparent 80%);
  pointer-events: none;
}

.brand-content {
  position: relative; z-index: 1;
  display: flex; flex-direction: column; justify-content: space-between;
  height: 100%; padding: 44px 56px;
}

.brand-top {
  display: flex; align-items: center; gap: 12px;
  animation: fade-down 0.7s $ease-out both;
}
.brand-mark {
  width: 38px; height: 38px;
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, $color-amber, $color-primary);
  border-radius: 11px;
  box-shadow: 0 8px 24px rgba(234,88,12,0.45), inset 0 1px 0 rgba(255,255,255,0.3);
  animation: mark-breathe 3s ease-in-out infinite;
  span {
    font-family: $font-display; font-weight: 800; font-size: 19px;
    color: #fff; letter-spacing: -0.5px;
  }
}
.brand-name {
  font-family: $font-display; font-weight: 600; font-size: 18px;
  letter-spacing: 0.2px; color: $color-dark-text;
}

.brand-hero { max-width: 440px; }
.kicker {
  font-family: $font-mono; font-size: 11px; font-weight: 500;
  letter-spacing: 2.5px; color: $color-amber;
  margin-bottom: 22px;
  animation: fade-up 0.7s 0.1s $ease-out both;
}
.hero-title {
  font-family: $font-display;
  font-size: 52px; font-weight: 700; line-height: 1.06;
  letter-spacing: -1.5px; color: $color-dark-text;
  margin-bottom: 22px;
  animation: fade-up 0.7s 0.2s $ease-out both;

  em {
    font-style: normal;
    background: linear-gradient(120deg, $color-amber 0%, $color-primary-soft 50%, $color-primary 100%);
    -webkit-background-clip: text; background-clip: text;
    -webkit-text-fill-color: transparent;
  }
}
.hero-sub {
  font-size: 14.5px; line-height: 1.75;
  color: $color-dark-text-soft;
  max-width: 400px; margin-bottom: 30px;
  animation: fade-up 0.7s 0.3s $ease-out both;
}
.feature-row {
  list-style: none; display: flex; flex-wrap: wrap; gap: 10px 22px;
  animation: fade-up 0.7s 0.4s $ease-out both;
  li {
    display: flex; align-items: center; gap: 7px;
    font-size: 13px; color: $color-dark-text-soft;
    .dot {
      width: 5px; height: 5px; border-radius: 50%;
      background: $color-primary-soft;
      box-shadow: 0 0 8px $color-primary;
    }
  }
}

.brand-foot {
  display: flex; align-items: center; gap: 8px;
  font-size: 12px; color: $color-dark-text-mute;
  animation: fade-up 0.7s 0.5s $ease-out both;
  .sep { opacity: 0.5; }
}

@keyframes fade-up {
  from { opacity: 0; transform: translateY(18px); }
  to   { opacity: 1; transform: translateY(0); }
}
@keyframes fade-down {
  from { opacity: 0; transform: translateY(-14px); }
  to   { opacity: 1; transform: translateY(0); }
}
@keyframes mark-breathe {
  0%,100% { box-shadow: 0 8px 24px rgba(234,88,12,0.35), inset 0 1px 0 rgba(255,255,255,0.3); }
  50%     { box-shadow: 0 16px 44px rgba(234,88,12,0.75), inset 0 1px 0 rgba(255,255,255,0.45); }
}
@keyframes btn-breathe {
  0%,100% { box-shadow: 0 8px 24px rgba(234,88,12,0.24); }
  50%     { box-shadow: 0 14px 40px rgba(234,88,12,0.58); }
}

/* ============================================================
   Right — Form panel
   ============================================================ */
.form-panel {
  flex: 1;
  display: flex; align-items: center; justify-content: center;
  background: $color-bg-deep;
  position: relative;
}

.form-wrap {
  width: 380px;
  animation: form-in 0.6s 0.15s $ease-out both;
}
@keyframes form-in {
  from { opacity: 0; transform: translateY(14px); }
  to   { opacity: 1; transform: translateY(0); }
}

.form-head {
  margin-bottom: 32px;
  h2 {
    font-family: $font-display;
    font-size: 30px; font-weight: 700; letter-spacing: -0.6px;
    color: $color-text; margin-bottom: 6px;
  }
  p { font-size: 14px; color: $color-text-muted; }
}

/* fields */
.field {
  position: relative; margin-bottom: 16px;

  .field-icon {
    position: absolute; left: 14px; top: 50%; transform: translateY(-50%);
    z-index: 1; color: $color-text-muted; font-size: 17px;
    transition: color $transition-fast;
  }
  &:focus-within .field-icon { color: $color-primary; }

  :deep(.el-input__wrapper) {
    padding-left: 40px; height: 48px;
    background: $color-bg-elevated !important;
    border: 1px solid #e7e5e4 !important;
    border-radius: $glass-radius-sm !important;
    transition: all $transition-fast;

    &:hover { border-color: #d6d3d1 !important; }
    &.is-focus {
      border-color: $color-primary !important;
      box-shadow: 0 0 0 4px rgba(234,88,12,0.10) !important;
    }
  }
}

.field-row {
  display: flex; align-items: center; justify-content: space-between;
  margin: 4px 0 22px;
}
.remember {
  display: flex; align-items: center; gap: 7px;
  font-size: 13px; color: $color-text-secondary; cursor: pointer;
  input {
    appearance: none; width: 15px; height: 15px;
    border: 1.5px solid #d6d3d1; border-radius: 4px;
    cursor: pointer; transition: all $transition-fast;
    position: relative;
    &:checked { background: $color-primary; border-color: $color-primary; }
    &:checked::after {
      content: ''; position: absolute; left: 4px; top: 1px;
      width: 4px; height: 8px; border: solid #fff;
      border-width: 0 2px 2px 0; transform: rotate(45deg);
    }
  }
}
.forgot {
  font-size: 13px; color: $color-primary; text-decoration: none;
  transition: opacity $transition-fast;
  &:hover { opacity: 0.7; }
}

/* button */
.btn-login {
  width: 100%; height: 48px;
  font-size: 15px; font-weight: 600; letter-spacing: 2px;
  color: #fff;
  background: linear-gradient(135deg, $color-primary 0%, $color-primary-deep 100%);
  border: none; border-radius: $glass-radius-sm; cursor: pointer;
  position: relative; overflow: hidden;
  box-shadow: 0 8px 24px rgba(234,88,12,0.32);
  animation: btn-breathe 3s ease-in-out infinite;
  transition: all $transition-smooth;

  &::before {
    content: ''; position: absolute; inset: 0;
    background: linear-gradient(135deg, transparent 30%, rgba(255,255,255,0.25) 50%, transparent 70%);
    transform: translateX(-100%); transition: transform 0.7s;
  }

  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 12px 32px rgba(234,88,12,0.42);
    &::before { transform: translateX(100%); }
  }
  &:active:not(:disabled) { transform: translateY(0); }
  &:disabled { opacity: 0.7; cursor: not-allowed; }
}

.btn-label {
  display: inline-flex; align-items: center; gap: 6px;
}
.btn-arr { font-size: 15px; transition: transform $transition-fast; }
.btn-login:hover:not(:disabled) .btn-arr { transform: translateX(3px); }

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

/* hint */
.hint-card {
  margin-top: 24px;
  display: flex; align-items: center; gap: 8px;
  padding: 12px 16px;
  background: rgba(234,88,12,0.06);
  border: 1px solid rgba(234,88,12,0.14);
  border-radius: $glass-radius-sm;
  font-size: 12.5px; color: $color-text-secondary;
  .el-icon { color: $color-primary; font-size: 15px; }
  b { color: $color-text; font-weight: 600; }
}

@media (max-width: 900px) {
  .brand-panel { display: none; }
  .form-panel { flex: 1; }
  .form-wrap { width: 90%; max-width: 380px; }
}
</style>
