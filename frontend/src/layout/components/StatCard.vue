<template>
  <div class="card-section p-5 hover:shadow-lg transition-shadow duration-300 relative overflow-hidden group">
    <div class="absolute inset-0 opacity-0 group-hover:opacity-100 transition-opacity duration-500" style="background:linear-gradient(105deg,transparent 40%,rgba(197,165,78,0.06) 45%,rgba(197,165,78,0.12) 50%,rgba(197,165,78,0.06) 55%,transparent 60%);background-size:200% 100%;animation:shimmer 2.5s ease-in-out infinite" />
    <div class="relative z-[1] flex items-center gap-4">
      <div class="flex h-12 w-12 items-center justify-center rounded-xl transition-transform duration-300 group-hover:scale-110" :style="iconBg">
        <el-icon :size="22" :color="color"><component :is="icon" /></el-icon>
      </div>
      <div>
        <p class="text-[13px] text-[#9C9690] font-medium">{{ label }}</p>
        <p class="text-[26px] font-bold text-[#1C1915] tracking-tight font-display tabular-nums">{{ displayValue }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'

const props = defineProps({
  icon: { type: String, default: 'Odometer' },
  label: { type: String, default: '' },
  value: { type: [Number, String], default: 0 },
  color: { type: String, default: '#C5A54E' },
})

const displayValue = ref('0')

const iconBg = computed(() => ({
  background: `linear-gradient(135deg, ${props.color}15, ${props.color}25)`,
  boxShadow: `0 0 20px ${props.color}15`,
}))

function countUp(target) {
  const num = parseFloat(String(target).replace(/[^0-9.-]/g, ''))
  if (isNaN(num)) { displayValue.value = String(target); return }
  const prefix = String(target).match(/^[^0-9.-]*/)?.[0] || ''
  const suffix = String(target).match(/[^0-9.]*$/)?.[0] || ''
  const decimals = (String(target).split('.')[1] || '').replace(/[^0-9]/g, '').length
  const duration = 1200
  const start = performance.now()
  const animate = (now) => {
    const elapsed = now - start
    const progress = Math.min(elapsed / duration, 1)
    const eased = 1 - Math.pow(1 - progress, 3)
    const current = num * eased
    if (suffix === '%') {
      displayValue.value = prefix + current.toFixed(1) + suffix
    } else if (decimals > 0) {
      displayValue.value = prefix + current.toFixed(decimals) + suffix
    } else {
      displayValue.value = prefix + Math.round(current).toLocaleString() + suffix
    }
    if (progress < 1) requestAnimationFrame(animate)
  }
  requestAnimationFrame(animate)
}

onMounted(() => countUp(props.value))
watch(() => props.value, (v) => countUp(v))
</script>

<style scoped>
.stat-card-anim {
  animation: fadeSlideUp 0.6s ease-out both;
}
@keyframes fadeSlideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}
</style>
