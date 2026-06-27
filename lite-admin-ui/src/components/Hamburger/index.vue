<template>
  <div class="hb" :class="{ on: isActive }" @click="toggle">
    <span></span><span></span><span></span>
  </div>
</template>

<script setup lang="ts">
defineProps<{ isActive: boolean }>()
const emit = defineEmits<{ (e: 'toggle'): void }>()
function toggle() { emit('toggle') }
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;
.hb { display: flex; flex-direction: column; gap: 4px; width: 18px; cursor: pointer;
  span { display: block; height: 2px; background: $color-text-muted; border-radius: 1px; transition: all $transition-fast;
    &:nth-child(2) { width: 60%; } }
  &:hover span { background: $color-primary; &:nth-child(2) { width: 100%; } }
}
</style>
