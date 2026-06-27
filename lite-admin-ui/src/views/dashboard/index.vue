<template>
  <div class="dash">
    <div class="dash-head">
      <div>
        <h1>{{ g }}, {{ userStore.name || 'Admin' }}</h1>
        <p>LiteAdmin 轻量化后台管理系统运行正常</p>
      </div>
      <span class="dash-clock">{{ now }}</span>
    </div>

    <div class="card-grid">
      <div v-for="c in cards" :key="c.label" class="card" :style="{ '--a': c.color }">
        <div class="card-icon"><el-icon :size="22"><component :is="c.icon" /></el-icon></div>
        <div class="card-body"><span class="card-val">{{ c.value }}</span><span class="card-lbl">{{ c.label }}</span></div>
        <div class="card-glow"></div>
      </div>
    </div>

    <div class="info-grid">
      <div v-for="i in info" :key="i.label" class="info-card">
        <span class="info-lbl">{{ i.label }}</span>
        <span class="info-val">{{ i.value }}</span>
        <div class="info-bar"><div class="info-fill" :style="{ width: i.pct }"></div></div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { User, Setting, Menu, DataBoard, Timer, Key } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'

const userStore = useUserStore()
const now = ref('')
let t: number
onMounted(() => {
  const f = () => { const d = new Date(); now.value = d.toLocaleDateString('zh-CN',{year:'numeric',month:'long',day:'numeric',weekday:'long'}) + ' ' + d.toLocaleTimeString('zh-CN',{hour:'2-digit',minute:'2-digit'}) }
  f(); t = window.setInterval(f, 30000)
})
onUnmounted(() => clearInterval(t))

const g = computed(() => { const h = new Date().getHours(); if (h<12)return'早上好'; if (h<18)return'下午好'; return'晚上好' })

const cards = [
  { icon:User, label:'用户管理', value:'RBAC',      color:'#c7623e' },
  { icon:Setting, label:'角色权限', value:'动态授权', color:'#e8923b' },
  { icon:Menu, label:'菜单路由', value:'动态加载',   color:'#3b8877' },
  { icon:DataBoard, label:'部门管理', value:'树形结构',color:'#d4726a' },
  { icon:Key, label:'数据字典', value:'字典驱动',    color:'#b0884a' },
  { icon:Timer, label:'操作审计', value:'AOP 记录',   color:'#8c7460' },
]

const info = [
  { label:'后端框架', value:'Spring Boot 3.3 + MyBatis-Plus 3.5', pct:'100%' },
  { label:'前端技术', value:'Vue 3.4 + Vite + TypeScript', pct:'100%' },
  { label:'认证方案', value:'Spring Security 6 + JWT 无状态', pct:'100%' },
  { label:'数据库',   value:'MySQL 8.0 · JDK 17', pct:'100%' },
]
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.dash { max-width: 1100px; }
.dash-head {
  display: flex; justify-content: space-between; align-items: flex-end;
  margin-bottom: 26px;
  h1 { font-size: 22px; font-weight: 600; color: $color-text; margin-bottom: 4px; }
  p  { font-size: 13px; color: $color-text-muted; }
}
.dash-clock { font-size: 13px; color: $color-text-muted; }

/* === Glass cards === */
.card-grid {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; margin-bottom: 22px;
}

.card {
  position: relative; display: flex; align-items: center; gap: 14px;
  padding: 20px;
  background: rgba(255, 254, 250, 0.6);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(190, 170, 140, 0.18);
  border-radius: $glass-radius;
  overflow: hidden; cursor: default;
  transition: all $transition-smooth;

  &:hover {
    background: rgba(255, 254, 250, 0.85);
    border-color: rgba(190, 170, 140, 0.3);
    transform: translateY(-1px);
    box-shadow: $shadow-elevated;
    .card-glow { opacity: 0.7; }
  }
}

.card-icon {
  display: flex; align-items: center; justify-content: center;
  width: 44px; height: 44px; border-radius: 10px;
  background: rgba(200, 160, 120, 0.12);
  color: var(--a, $color-primary); flex-shrink: 0;
}

.card-body { display: flex; flex-direction: column; gap: 3px; }
.card-val { font-size: 15px; font-weight: 600; color: $color-text; }
.card-lbl { font-size: 12px; color: $color-text-muted; }

.card-glow {
  position: absolute; right: -20px; bottom: -20px;
  width: 80px; height: 80px; border-radius: 50%;
  background: radial-gradient(circle, var(--a, $color-primary) 0%, transparent 70%);
  opacity: 0.2; transition: opacity $transition-smooth; pointer-events: none;
}

/* === Info cards === */
.info-grid {
  display: grid; grid-template-columns: repeat(2, 1fr); gap: 14px;
}

.info-card {
  padding: 18px 20px;
  background: rgba(255, 254, 250, 0.6);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(190, 170, 140, 0.18);
  border-radius: $glass-radius;
}

.info-lbl {
  display: block; font-size: 11px; color: $color-text-muted;
  text-transform: uppercase; letter-spacing: 0.8px; margin-bottom: 6px;
}

.info-val {
  display: block; font-size: $font-size-base; color: $color-text-secondary; margin-bottom: 10px;
}

.info-bar {
  height: 3px; background: rgba(200, 175, 140, 0.2); border-radius: 2px; overflow: hidden;
}

.info-fill {
  height: 100%;
  background: linear-gradient(90deg, $color-amber, $color-primary);
  border-radius: 2px; transition: width 0.8s ease;
}

@media (max-width: 768px) {
  .card-grid, .info-grid { grid-template-columns: 1fr; }
}
</style>
