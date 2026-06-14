<template>
  <div
    ref="cardRef"
    class="glass-card"
    :class="[padding, { 'glass-card--hover': hoverable }]"
    @mousemove="onMouseMove"
    @mouseleave="onMouseLeave"
  >
    <slot />
  </div>
</template>

<script setup>
import { ref } from 'vue'

defineProps({
  hoverable: { type: Boolean, default: true },
  glow: { type: Boolean, default: false },
  padding: { type: String, default: 'p-6' },
  radius: { type: String, default: '16px' },
})

const cardRef = ref(null)
</script>

<style scoped>
.glass-card {
  position: relative;
  border-radius: v-bind(radius);
  background: rgba(255, 255, 255, 0.75);
  border: 1px solid rgba(197, 165, 78, 0.12);
  box-shadow: 0 4px 24px rgba(0,0,0,0.04), inset 0 1px 0 rgba(255,255,255,0.6);
  transition: box-shadow 0.3s ease, border-color 0.3s ease;
}
.glass-card--hover:hover {
  border-color: rgba(197, 165, 78, 0.3);
  box-shadow: 0 12px 40px rgba(197,165,78,0.08), 0 4px 12px rgba(0,0,0,0.04);
}
</style>
