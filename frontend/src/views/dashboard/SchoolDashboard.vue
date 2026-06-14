<template>
  <div class="space-y-6">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">校级工作台</h1>
    </div>

    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard icon="Document" label="全校项目" :value="stats.totalProjects || 0" />
      <StatCard icon="Clock" label="待校级审批" :value="stats.pendingApproval || 0" color="#D4A24E" />
      <StatCard icon="Coin" label="经费总额" :value="formatMoney(stats.totalExpense || 0)" color="#C5A54E" />
      <StatCard icon="OfficeBuilding" label="学院数量" :value="stats.departmentCount || 0" color="#9C9690" />
    </div>

    <GlassCard class="dash-fade-up">
      <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">各学院项目对比</h2>
      <EChart :option="deptBarOption" height="300px" />
    </GlassCard>

    <div class="grid grid-cols-1 lg:grid-cols-5 gap-6 dash-fade-up">
      <div class="lg:col-span-2 space-y-6">
        <GlassCard class="dash-fade-up">
          <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">项目类型分布</h2>
          <EChart :option="typePieOption" height="240px" />
        </GlassCard>
        <GlassCard class="dash-fade-up">
          <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">审批通过率</h2>
          <EChart :option="passRateOption" height="200px" />
        </GlassCard>
      </div>

      <GlassCard class="lg:col-span-3 dash-fade-up">
        <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">最近动态</h2>
        <div v-if="activities.length" class="space-y-3 max-h-[460px] overflow-y-auto">
          <div v-for="(item, idx) in activities" :key="item.time + idx" :style="{ animationDelay: idx * 80 + 'ms' }" class="timeline-item flex items-start gap-3 pb-3 border-b border-[#E5E0D5] last:border-0">
            <div class="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-[#F5EFE0]">
              <el-icon :size="16" color="#C5A54E">
                <component :is="getActivityIcon(item.type)" />
              </el-icon>
            </div>
            <div class="flex-1 min-w-0">
              <p class="text-sm text-[#1C1915] truncate">{{ item.projectName }} <span class="text-[#9C9690]">— {{ item.operatorName }}</span></p>
              <div class="flex items-center gap-2 mt-1">
                <el-tag :type="getResultTagType(item.result)" size="small">{{ item.result }}</el-tag>
                <span class="text-xs text-[#9C9690]">{{ item.time }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="text-sm text-[#9C9690] text-center py-8">暂无动态</div>
      </GlassCard>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getDashboardSummary, getRecentActivities, getProjectStatistics } from '@/api/statistics'
import StatCard from '@/layout/components/StatCard.vue'
import EChart from '@/components/EChart.vue'
import GlassCard from '@/components/GlassCard.vue'

const GOLD_COLORS = ['#C5A54E', '#D4A24E', '#6B9E5E', '#C45C4E', '#9C9690', '#E5D9B3', '#8E7432']

const stats = ref({})
const activities = ref([])
const departmentDistribution = ref([])
const typeDistribution = ref([])

const formatMoney = (val) => {
  if (val >= 10000) return (val / 10000).toFixed(1) + '万'
  return val.toLocaleString()
}

const deptBarOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: {
    type: 'value',
    axisLine: { show: false },
    splitLine: { lineStyle: { color: '#F0EBE1' } },
    axisLabel: { color: '#9C9690' },
  },
  yAxis: {
    type: 'category',
    data: departmentDistribution.value.map(d => d.name),
    axisLine: { lineStyle: { color: '#E5E0D5' } },
    axisLabel: { color: '#9C9690' },
  },
  series: [{
    type: 'bar',
    data: departmentDistribution.value.map(d => d.value),
    animationDuration: 1500, animationEasing: 'cubicOut',
    itemStyle: { color: '#C5A54E', borderRadius: [0, 4, 4, 0] },
    barMaxWidth: 24,
  }],
}))

const typePieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  color: GOLD_COLORS,
  series: [{
    type: 'pie',
    animationDuration: 1200, animationEasing: 'cubicOut',
    radius: ['40%', '70%'],
    data: typeDistribution.value,
    label: { color: '#1C1915', fontSize: 12 },
    emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.15)' } },
  }],
}))

const passRateOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {d}%' },
  color: GOLD_COLORS,
  series: [{
    type: 'pie',
    radius: ['45%', '72%'],
    center: ['50%', '50%'],
    animationDuration: 1200,
    animationEasing: 'cubicOut',
    data: [
      { value: stats.value.monthlyApproved || 0, name: '已通过' },
      { value: stats.value.pendingApproval || 0, name: '待审批' },
    ],
    label: { color: '#1C1915', fontSize: 11, formatter: '{b}\n{d}%' },
    emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.15)' } },
  }],
}))

const getActivityIcon = (type) => {
  const map = { 'SUBMIT': 'Upload', 'APPROVE': 'CircleCheck', 'REVIEW': 'Tickets', 'EXPENSE': 'Coin' }
  return map[type] || 'Odometer'
}

const getResultTagType = (result) => {
  if (result === '通过' || result === '已通过') return 'success'
  if (result === '驳回' || result === '已驳回') return 'danger'
  if (result === '待审批' || result === '待审核') return 'warning'
  return 'info'
}

onMounted(async () => {
  try { stats.value = await getDashboardSummary() } catch (e) {}
  try { activities.value = await getRecentActivities() } catch (e) {}
  try {
    const res = await getProjectStatistics()
    departmentDistribution.value = res.departmentDistribution || []
    typeDistribution.value = res.typeDistribution || []
  } catch (e) {}
})
</script>

<style scoped>
.dash-fade-up {
  animation: dashFadeUp 0.7s ease-out both;
  animation-delay: 0.3s;
}
@keyframes dashFadeUp {
  from { opacity: 0; transform: translateY(24px); }
  to { opacity: 1; transform: translateY(0); }
}
.timeline-item {
  animation: timelineSlide 0.4s ease-out both;
}
@keyframes timelineSlide {
  from { opacity: 0; transform: translateX(-12px); }
  to { opacity: 1; transform: translateX(0); }
}
</style>
