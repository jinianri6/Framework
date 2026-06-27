<template>
  <div class="err">
    <div class="err-box">
      <span class="err-num">404</span>
      <p>页面不存在或已被移除</p>
      <button @click="$router.push('/')">返回首页</button>
    </div>
  </div>
</template>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.err { display: flex; align-items: center; justify-content: center; min-height: 60vh; }

.err-box {
  text-align: center; padding: 56px 48px;
  background: rgba(255, 254, 250, 0.6);
  backdrop-filter: blur(18px);
  border: 1px solid rgba(190, 170, 140, 0.18);
  border-radius: 20px;
  box-shadow: $shadow-card;
}

.err-num {
  font-size: 120px; font-weight: 700;
  background: linear-gradient(180deg, $color-text-muted 0%, transparent 100%);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text;
  line-height: 1;
}

p { font-size: 15px; color: $color-text-secondary; margin: 16px 0 28px; }

button {
  padding: 10px 28px; font-size: 14px; font-weight: 500;
  color: $color-primary; background: rgba(199, 98, 62, 0.08);
  border: 1px solid rgba(199, 98, 62, 0.18); border-radius: 8px; cursor: pointer;
  transition: all $transition-fast;
  &:hover { background: rgba(199, 98, 62, 0.15); }
}
</style>
