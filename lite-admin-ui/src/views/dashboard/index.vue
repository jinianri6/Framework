<template>
  <div class="dash">
    <!-- Hero greeting -->
    <header class="dash-hero">
      <div class="hero-left">
        <p class="hero-kicker">{{ now }}</p>
        <h1 class="hero-title">{{ g }}，<span class="hero-name">{{ userStore.name || 'Admin' }}</span></h1>
        <p class="hero-sub">LiteAdmin Ember Console 运行正常 · 今日有 6 个模块待你查阅</p>
      </div>
      <div class="hero-right">
        <div class="hero-stamp">
          <span class="stamp-label">SYSTEM</span>
          <span class="stamp-value">ONLINE</span>
          <span class="stamp-dot"></span>
        </div>
      </div>
    </header>

    <!-- Stat grid -->
    <section class="stat-grid">
      <article v-for="(c, i) in cards" :key="c.label" class="stat-card" :style="{ '--a': c.color, '--ai': i }">
        <div class="stat-top">
          <div class="stat-icon"><el-icon :size="20"><component :is="c.icon" /></el-icon></div>
          <span class="stat-trend" :class="c.trendDir">
            <el-icon :size="11"><CaretTop v-if="c.trendDir === 'up'" /><CaretBottom v-else /></el-icon>
            {{ c.trend }}
          </span>
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ c.value }}</span>
          <span class="stat-label">{{ c.label }}</span>
        </div>
        <!-- mini sparkline -->
        <svg class="stat-spark" viewBox="0 0 100 28" preserveAspectRatio="none">
          <polyline :points="c.spark" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
      </article>
    </section>

    <!-- Two-column: modules + tech stack -->
    <section class="two-col">
      <!-- Modules -->
      <div class="panel">
        <div class="panel-head">
          <div>
            <h2 class="panel-title">核心模块</h2>
            <p class="panel-sub">RBAC 权限体系的六大支柱</p>
          </div>
          <span class="panel-tag">6 MODULES</span>
        </div>
        <div class="module-list">
          <div v-for="m in modules" :key="m.label" class="module-item" :style="{ '--a': m.color }">
            <div class="module-ico"><el-icon :size="18"><component :is="m.icon" /></el-icon></div>
            <div class="module-main">
              <span class="module-label">{{ m.label }}</span>
              <span class="module-desc">{{ m.desc }}</span>
            </div>
            <div class="module-spark">
              <span class="bar" v-for="(h, idx) in m.bars" :key="idx" :style="{ height: h + '%' }"></span>
            </div>
          </div>
        </div>
      </div>

      <!-- Tech stack -->
      <div class="panel">
        <div class="panel-head">
          <div>
            <h2 class="panel-title">技术栈</h2>
            <p class="panel-sub">驱动本系统的工程基座</p>
          </div>
          <span class="panel-tag">STACK</span>
        </div>
        <div class="stack-list">
          <div v-for="s in stack" :key="s.label" class="stack-item">
            <div class="stack-top">
              <span class="stack-label">{{ s.label }}</span>
              <span class="stack-pct">{{ s.pct }}%</span>
            </div>
            <div class="stack-track">
              <div class="stack-fill" :style="{ width: s.pct + '%', '--a': s.color }"></div>
            </div>
            <span class="stack-val">{{ s.value }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- Bottom: activity log -->
    <section class="panel activity-panel">
      <div class="panel-head">
        <div>
          <h2 class="panel-title">系统活动</h2>
          <p class="panel-sub">最近的关键操作与事件流</p>
        </div>
        <span class="panel-tag live"><span class="live-dot"></span>LIVE</span>
      </div>
      <div class="timeline">
        <div v-for="(t, i) in timeline" :key="i" class="tl-item" :style="{ '--a': t.color }">
          <div class="tl-node"></div>
          <div class="tl-body">
            <span class="tl-text">{{ t.text }}</span>
            <span class="tl-time">{{ t.time }}</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import {
  User, Setting, Menu, DataBoard, Timer, Key,
  CaretTop, CaretBottom,
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'

const userStore = useUserStore()
const now = ref('')
let t: number
onMounted(() => {
  const f = () => {
    const d = new Date()
    now.value = d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
      + ' · ' + d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  f(); t = window.setInterval(f, 30000)
})
onUnmounted(() => clearInterval(t))

const g = computed(() => { const h = new Date().getHours(); if (h < 12) return '早上好'; if (h < 18) return '下午好'; return '晚上好' })

const cards = [
  { icon: User, label: '用户总数', value: '1,284', trend: '12.4%', trendDir: 'up', color: '#ea580c', spark: '0,20 14,16 28,18 42,10 56,12 70,6 84,8 100,2' },
  { icon: Setting, label: '角色数量', value: '36', trend: '3.1%', trendDir: 'up', color: '#f59e0b', spark: '0,18 14,14 28,16 42,12 56,8 70,10 84,6 100,4' },
  { icon: Menu, label: '菜单节点', value: '128', trend: '8.7%', trendDir: 'up', color: '#0d9488', spark: '0,22 14,18 28,14 42,16 56,10 70,8 84,4 100,6' },
  { icon: DataBoard, label: '部门组织', value: '24', trend: '1.2%', trendDir: 'down', color: '#7c3aed', spark: '0,8 14,12 28,10 42,14 56,16 70,12 84,18 100,20' },
]

const modules = [
  { icon: User, label: '用户管理', desc: '账号 · 资料 · 状态', color: '#ea580c', bars: [40, 65, 50, 80, 60, 90, 70] },
  { icon: Setting, label: '角色权限', desc: 'RBAC 动态授权', color: '#f59e0b', bars: [55, 45, 70, 60, 85, 50, 75] },
  { icon: Menu, label: '菜单路由', desc: '前端动态加载', color: '#0d9488', bars: [30, 50, 65, 45, 70, 80, 60] },
  { icon: DataBoard, label: '部门管理', desc: '树形组织结构', color: '#7c3aed', bars: [60, 70, 55, 75, 65, 50, 80] },
  { icon: Key, label: '数据字典', desc: '字典驱动渲染', color: '#d4a574', bars: [45, 60, 40, 70, 55, 85, 65] },
  { icon: Timer, label: '操作审计', desc: 'AOP 自动记录', color: '#e11d48', bars: [50, 55, 75, 60, 45, 70, 90] },
]

const stack = [
  { label: '后端框架', value: 'Spring Boot 3.3 · MyBatis-Plus 3.5', pct: 100, color: '#ea580c' },
  { label: '前端技术', value: 'Vue 3.5 · Vite · TypeScript', pct: 96, color: '#f59e0b' },
  { label: '认证方案', value: 'Spring Security 6 · JWT 无状态', pct: 98, color: '#0d9488' },
  { label: '数据存储', value: 'MySQL 8.0 · Redis 缓存', pct: 92, color: '#7c3aed' },
  { label: '运行环境', value: 'JDK 17 · Node 20+', pct: 94, color: '#d4a574' },
]

const timeline = [
  { text: '管理员 admin 登录系统', time: '刚刚', color: '#34d399' },
  { text: '新增角色「运营主管」并分配 12 项权限', time: '8 分钟前', color: '#ea580c' },
  { text: '更新菜单「系统监控」路由配置', time: '23 分钟前', color: '#f59e0b' },
  { text: '数据字典「订单状态」新增 2 条记录', time: '1 小时前', color: '#0d9488' },
  { text: '用户「张三」状态被切换为停用', time: '2 小时前', color: '#e11d48' },
  { text: '系统完成全量操作日志归档', time: '今天 09:12', color: '#7c3aed' },
]
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.dash { max-width: 1280px; }

/* === Hero === */
.dash-hero {
  display: flex; align-items: flex-start; justify-content: space-between;
  margin-bottom: 28px;
  animation: rise 0.5s $ease-out both;
}
.hero-kicker {
  font-family: $font-mono; font-size: 11.5px; font-weight: 500;
  letter-spacing: 0.5px; color: $color-text-muted;
  margin-bottom: 8px;
}
.hero-title {
  font-family: $font-display;
  font-size: 34px; font-weight: 700; letter-spacing: -0.8px;
  color: $color-text; margin-bottom: 6px;
}
.hero-name {
  background: linear-gradient(120deg, $color-primary 0%, $color-primary-soft 100%);
  -webkit-background-clip: text; background-clip: text;
  -webkit-text-fill-color: transparent;
}
.hero-sub { font-size: 14px; color: $color-text-muted; }

.hero-stamp {
  position: relative;
  display: flex; flex-direction: column; align-items: flex-end; gap: 2px;
  padding: 14px 18px;
  background: $obsidian-900;
  border-radius: $glass-radius-sm;
  box-shadow: $shadow-soft;
  overflow: hidden;
  &::before {
    content: ''; position: absolute; inset: 0;
    background: radial-gradient(ellipse 80% 100% at 100% 0%, rgba(234,88,12,0.32) 0%, transparent 60%);
  }
}
.stamp-label { position: relative; font-family: $font-mono; font-size: 10px; letter-spacing: 1.5px; color: $color-dark-text-mute; }
.stamp-value { position: relative; font-family: $font-display; font-size: 18px; font-weight: 700; color: #34d399; letter-spacing: 0.5px; }
.stamp-dot {
  position: absolute; top: 12px; right: 14px;
  width: 7px; height: 7px; border-radius: 50%; background: #34d399;
  box-shadow: 0 0 10px #34d399;
  animation: pulse 2.4s ease-in-out infinite;
}
@keyframes pulse {
  0%,100% { box-shadow: 0 0 8px #34d399, 0 0 0 3px rgba(52,211,153,0.18); }
  50%     { box-shadow: 0 0 14px #34d399, 0 0 0 6px rgba(52,211,153,0.06); }
}

/* === Stat grid === */
.stat-grid {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px;
  margin-bottom: 24px;
}
.stat-card {
  position: relative;
  padding: 20px;
  background: $color-bg-elevated;
  border: 1px solid #efede8;
  border-radius: $glass-radius;
  overflow: hidden;
  transition: all $transition-smooth;
  animation: rise 0.5s $ease-out both;
  animation-delay: calc(var(--ai) * 0.06s);

  &:hover {
    transform: translateY(-2px);
    border-color: #e7e5e4;
    box-shadow: $shadow-soft;
  }
}
.stat-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18px; }
.stat-icon {
  display: flex; align-items: center; justify-content: center;
  width: 40px; height: 40px; border-radius: 10px;
  background: color-mix(in srgb, var(--a) 12%, white);
  color: var(--a);
}
.stat-trend {
  display: inline-flex; align-items: center; gap: 2px;
  font-size: 12px; font-weight: 600;
  padding: 3px 8px; border-radius: 20px;
  &.up   { color: #0d9488; background: rgba(13,148,136,0.1); }
  &.down { color: #e11d48; background: rgba(225,29,72,0.1); }
}
.stat-body { display: flex; flex-direction: column; gap: 2px; margin-bottom: 10px; }
.stat-value {
  font-family: $font-display; font-size: 28px; font-weight: 700;
  color: $color-text; letter-spacing: -0.5px; line-height: 1;
}
.stat-label { font-size: 13px; color: $color-text-muted; }
.stat-spark {
  width: 100%; height: 28px; color: var(--a);
  opacity: 0.55;
  transition: opacity $transition-smooth;
}
.stat-card:hover .stat-spark { opacity: 0.9; }

/* === Two column === */
.two-col {
  display: grid; grid-template-columns: 1.1fr 1fr; gap: 20px;
  margin-bottom: 24px;
}

.panel {
  background: $color-bg-elevated;
  border: 1px solid #efede8;
  border-radius: $glass-radius;
  padding: 22px 24px;
  animation: rise 0.5s 0.15s $ease-out both;
}
.panel-head {
  display: flex; align-items: flex-start; justify-content: space-between;
  margin-bottom: 18px;
}
.panel-title {
  font-family: $font-display; font-size: 18px; font-weight: 700;
  color: $color-text; letter-spacing: -0.2px; margin-bottom: 3px;
}
.panel-sub { font-size: 12.5px; color: $color-text-muted; }
.panel-tag {
  font-family: $font-mono; font-size: 10.5px; font-weight: 600;
  letter-spacing: 1px; color: $color-text-muted;
  padding: 4px 9px; border-radius: 6px;
  background: $color-bg-mid; border: 1px solid #efede8;
  &.live { color: #0d9488; background: rgba(13,148,136,0.08); border-color: rgba(13,148,136,0.2); display: inline-flex; align-items: center; gap: 5px; }
}
.live-dot {
  width: 6px; height: 6px; border-radius: 50%; background: #0d9488;
  animation: pulse 2.4s ease-in-out infinite;
}

/* module list */
.module-list { display: flex; flex-direction: column; gap: 4px; }
.module-item {
  display: flex; align-items: center; gap: 14px;
  padding: 12px 12px; border-radius: $glass-radius-sm;
  transition: background $transition-fast;
  &:hover { background: $color-bg-mid; }
}
.module-ico {
  display: flex; align-items: center; justify-content: center;
  width: 38px; height: 38px; border-radius: 10px; flex-shrink: 0;
  background: color-mix(in srgb, var(--a) 12%, white);
  color: var(--a);
}
.module-main { display: flex; flex-direction: column; gap: 1px; flex: 1; min-width: 0; }
.module-label { font-size: 14px; font-weight: 600; color: $color-text; }
.module-desc { font-size: 12px; color: $color-text-muted; }
.module-spark { display: flex; align-items: flex-end; gap: 3px; height: 28px; }
.module-spark .bar {
  width: 4px; border-radius: 2px;
  background: var(--a); opacity: 0.4;
  transition: opacity $transition-fast;
}
.module-item:hover .module-spark .bar { opacity: 0.8; }

/* stack list */
.stack-list { display: flex; flex-direction: column; gap: 16px; }
.stack-item { display: flex; flex-direction: column; gap: 6px; }
.stack-top { display: flex; align-items: center; justify-content: space-between; }
.stack-label { font-size: 13.5px; font-weight: 600; color: $color-text; }
.stack-pct { font-family: $font-mono; font-size: 12px; font-weight: 600; color: var(--a, $color-primary); }
.stack-track {
  height: 6px; background: $color-bg-mid; border-radius: 3px; overflow: hidden;
}
.stack-fill {
  height: 100%; border-radius: 3px;
  background: linear-gradient(90deg, var(--a, $color-primary), color-mix(in srgb, var(--a, $color-primary) 60%, #fbbf24));
  transition: width 0.9s $ease-out;
}
.stack-val { font-size: 12px; color: $color-text-muted; }

/* activity timeline */
.activity-panel { animation: rise 0.5s 0.25s $ease-out both; }
.timeline { display: flex; flex-direction: column; gap: 2px; position: relative; }
.timeline::before {
  content: ''; position: absolute; left: 5px; top: 8px; bottom: 8px;
  width: 1px; background: linear-gradient(180deg, transparent, #e7e5e4 15%, #e7e5e4 85%, transparent);
}
.tl-item {
  display: flex; align-items: flex-start; gap: 14px;
  padding: 10px 0; position: relative;
}
.tl-node {
  position: relative; z-index: 1;
  width: 11px; height: 11px; margin-top: 3px; flex-shrink: 0;
  border-radius: 50%; background: var(--a);
  box-shadow: 0 0 0 3px $color-bg-elevated, 0 0 0 4px color-mix(in srgb, var(--a) 30%, transparent);
}
.tl-body { display: flex; flex-direction: column; gap: 2px; flex: 1; }
.tl-text { font-size: 13.5px; color: $color-text; }
.tl-time { font-family: $font-mono; font-size: 11.5px; color: $color-text-muted; }

@keyframes rise {
  from { opacity: 0; transform: translateY(12px); }
  to   { opacity: 1; transform: translateY(0); }
}

@media (max-width: 1024px) {
  .stat-grid { grid-template-columns: repeat(2, 1fr); }
  .two-col { grid-template-columns: 1fr; }
}
@media (max-width: 640px) {
  .stat-grid { grid-template-columns: 1fr; }
  .dash-hero { flex-direction: column; gap: 16px; }
  .hero-title { font-size: 26px; }
}
</style>
