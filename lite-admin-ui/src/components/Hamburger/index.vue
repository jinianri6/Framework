<template>
  <button class="hb" :class="{ on: isActive }" @click="toggle" aria-label="toggle sidebar">
    <span></span><span></span><span></span>
  </button>
</template>

<script setup lang="ts">
defineProps<{ isActive: boolean }>()
const emit = defineEmits<{ (e: 'toggle'): void }>()
function toggle() { emit('toggle') }
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;
.hb {
  display: flex; flex-direction: column; gap: 5px; justify-content: center;
  width: 34px; height: 34px; padding: 0 8px;
  background: transparent; border: 1px solid transparent; border-radius: $glass-radius-xs;
  cursor: pointer; transition: all $transition-fast;

  span {
    display: block; height: 2px; border-radius: 1px;
    background: $color-text-muted; transition: all $transition-fast;
    &:nth-child(2) { width: 65%; }
  }
  &:hover { background: $color-bg-mid; span { background: $color-primary; &:nth-child(2) { width: 100%; } } }
  &.on span { background: $color-text; &:nth-child(2) { width: 100%; } }
}
</style>
