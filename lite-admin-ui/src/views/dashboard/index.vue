<template>
  <div class="dash">
    <!-- Hero greeting -->
    <header class="dash-hero">
      <div class="hero-left">
        <p class="hero-kicker">{{ now }}</p>
        <h1 class="hero-title">{{ greeting }}，<span class="hero-name">{{ userStore.name || 'Admin' }}</span></h1>
        <p class="hero-sub">欢迎使用 LiteAdmin 管理控制台</p>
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
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ loading ? '—' : c.value }}</span>
          <span class="stat-label">{{ c.label }}</span>
        </div>
      </article>
    </section>

    <!-- Recent operations -->
    <section class="panel activity-panel">
      <div class="panel-head">
        <div>
          <h2 class="panel-title">最近操作</h2>
          <p class="panel-sub">系统近期关键操作记录</p>
        </div>
        <span class="panel-tag live"><span class="live-dot"></span>LIVE</span>
      </div>
      <div v-if="loading" class="timeline-loading">
        <el-icon class="is-loading" :size="24"><Loading /></el-icon>
        <span>加载中...</span>
      </div>
      <div v-else-if="timeline.length === 0" class="timeline-empty">
        暂无操作记录
      </div>
      <div v-else class="timeline">
        <div v-for="(t, i) in timeline" :key="i" class="tl-item" :style="{ '--a': t.color }">
          <div class="tl-node"></div>
          <div class="tl-body">
            <span class="tl-text">
              <span class="tl-user">{{ t.operName || '未知' }}</span>
              对 <span class="tl-module">{{ t.title || '未知模块' }}</span>
              执行了 <span class="tl-action">{{ t.action }}</span> 操作
              <el-tag v-if="t.status === 1" size="small" type="danger" effect="plain">失败</el-tag>
            </span>
            <span class="tl-time">{{ t.operTime }}</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { User, Setting, Menu, DataBoard, Loading } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { listUser } from '@/api/system'
import { listRole } from '@/api/system/role'
import { listMenu } from '@/api/system/menu'
import { listDept } from '@/api/system/dept'
import { listOperLog, BUSINESS_TYPE_MAP } from '@/api/system/log'
import type { SysOperLog } from '@/api/system/log'

const userStore = useUserStore()
const now = ref('')
const loading = ref(true)
let timer: number

onMounted(() => {
  updateTime()
  timer = window.setInterval(updateTime, 30000)
  loadDashboard()
})
onUnmounted(() => clearInterval(timer))

function updateTime() {
  const d = new Date()
  now.value = d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
    + ' · ' + d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 12) return '早上好'
  if (h < 18) return '下午好'
  return '晚上好'
})

// === 统计卡片 ===
const cards = ref([
  { icon: User, label: '用户总数', value: 0, color: '#ea580c' },
  { icon: Setting, label: '角色数量', value: 0, color: '#f59e0b' },
  { icon: Menu, label: '菜单节点', value: 0, color: '#0d9488' },
  { icon: DataBoard, label: '部门组织', value: 0, color: '#7c3aed' },
])

// === 最近操作时间线 ===
const timeline = ref<{
  operName: string; title: string; action: string
  status: number; operTime: string; color: string
}[]>([])

const ACTION_COLORS: Record<number, string> = {
  1: '#34d399',  // 新增 - green
  2: '#f59e0b',  // 修改 - amber
  3: '#e11d48',  // 删除 - red
  4: '#7c3aed',  // 授权 - purple
  0: '#6b7280',  // 其它 - gray
}

function formatTime(dateStr: string): string {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const min = Math.floor(diff / 60000)
  if (min < 1) return '刚刚'
  if (min < 60) return `${min} 分钟前`
  const hour = Math.floor(min / 60)
  if (hour < 24) return `${hour} 小时前`
  return d.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
    + ' ' + d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

async function loadDashboard() {
  loading.value = true
  try {
    // 并行请求统计数据 + 最近操作
    const [userRes, roleRes, menuRes, deptRes, logRes] = await Promise.all([
      listUser({ pageNum: 1, pageSize: 1 }),
      listRole({ pageNum: 1, pageSize: 1 }),
      listMenu(),
      listDept(),
      listOperLog({ pageNum: 1, pageSize: 6 }),
    ])

    cards.value[0].value = userRes.total
    cards.value[1].value = roleRes.total
    cards.value[2].value = menuRes.data?.length || 0
    cards.value[3].value = deptRes.data?.length || 0

    const logs: SysOperLog[] = logRes.rows || []
    timeline.value = logs.map(log => ({
      operName: log.operName,
      title: log.title,
      action: BUSINESS_TYPE_MAP[log.businessType] || '其它',
      status: log.status,
      operTime: formatTime(log.operTime),
      color: ACTION_COLORS[log.businessType] || '#6b7280',
    }))
  } catch {
    // 静默失败，首页不弹错误
  } finally {
    loading.value = false
  }
}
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
.stat-body { display: flex; flex-direction: column; gap: 2px; }
.stat-value {
  font-family: $font-display; font-size: 28px; font-weight: 700;
  color: $color-text; letter-spacing: -0.5px; line-height: 1;
}
.stat-label { font-size: 13px; color: $color-text-muted; }

/* === Panel === */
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

/* timeline */
.activity-panel { animation: rise 0.5s 0.25s $ease-out both; }
.timeline-loading, .timeline-empty {
  display: flex; align-items: center; justify-content: center; gap: 8px;
  padding: 40px 0; color: $color-text-muted; font-size: 14px;
}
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
.tl-text { font-size: 13.5px; color: $color-text; line-height: 1.6; }
.tl-user { font-weight: 600; color: $color-primary; }
.tl-module { font-weight: 600; }
.tl-action { font-weight: 600; color: var(--a, $color-text); }
.tl-time { font-family: $font-mono; font-size: 11.5px; color: $color-text-muted; }

@keyframes rise {
  from { opacity: 0; transform: translateY(12px); }
  to   { opacity: 1; transform: translateY(0); }
}

@media (max-width: 1024px) {
  .stat-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 640px) {
  .stat-grid { grid-template-columns: 1fr; }
  .dash-hero { flex-direction: column; gap: 16px; }
  .hero-title { font-size: 26px; }
}
</style>
