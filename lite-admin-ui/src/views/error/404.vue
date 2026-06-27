<template>
  <div class="err">
    <div class="err-aurora"></div>
    <div class="err-box">
      <span class="err-num">4<span class="err-zero">0</span>4</span>
      <p class="err-text">页面不存在或已被移除</p>
      <p class="err-sub">你访问的链接可能已失效，或权限不足以查看此页面。</p>
      <button @click="$router.push('/')">
        返回首页<el-icon class="err-arr"><ArrowRight /></el-icon>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ArrowRight } from '@element-plus/icons-vue'
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.err {
  position: relative;
  display: flex; align-items: center; justify-content: center;
  min-height: 70vh; overflow: hidden;
}

.err-aurora {
  position: absolute; width: 600px; height: 600px;
  background: radial-gradient(circle, rgba(234,88,12,0.12) 0%, transparent 65%);
  filter: blur(60px); pointer-events: none;
  animation: drift 16s ease-in-out infinite alternate;
}
@keyframes drift {
  from { transform: translate(-30px, -20px); }
  to   { transform: translate(30px, 20px); }
}

.err-box {
  position: relative; z-index: 1; text-align: center;
  padding: 56px 64px;
  animation: rise 0.5s $ease-out both;
}
@keyframes rise { from { opacity: 0; transform: translateY(14px); } to { opacity: 1; transform: translateY(0); } }

.err-num {
  font-family: $font-display;
  font-size: 140px; font-weight: 800; line-height: 1;
  letter-spacing: -4px;
  background: linear-gradient(180deg, $color-text 0%, rgba(28,25,23,0.15) 100%);
  -webkit-background-clip: text; background-clip: text;
  -webkit-text-fill-color: transparent;
}
.err-zero {
  background: linear-gradient(135deg, $color-primary, $color-primary-soft);
  -webkit-background-clip: text; background-clip: text;
  -webkit-text-fill-color: transparent;
}

.err-text { font-family: $font-display; font-size: 22px; font-weight: 600; color: $color-text; margin-top: 8px; }
.err-sub { font-size: 14px; color: $color-text-muted; margin: 8px 0 28px; }

button {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 11px 26px; font-size: 14px; font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, $color-primary, $color-primary-deep);
  border: none; border-radius: $glass-radius-sm; cursor: pointer;
  box-shadow: 0 8px 24px rgba(234,88,12,0.3);
  transition: all $transition-smooth;
  &:hover { transform: translateY(-2px); box-shadow: 0 12px 32px rgba(234,88,12,0.4); }
  &:active { transform: translateY(0); }
}
.err-arr { font-size: 14px; transition: transform $transition-fast; }
button:hover .err-arr { transform: translateX(3px); }
</style>
