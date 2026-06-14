<template>
  <div class="space-y-6">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">学院工作台</h1>
    </div>

    <!-- 4 stat cards -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard icon="Document" label="学院项目总数" :value="stats.totalProjects || 0" />
      <StatCard icon="Clock" label="待审批" :value="stats.pendingApproval || 0" color="#D4A24E" />
      <StatCard icon="CircleCheck" label="本月已审批" :value="stats.monthlyApproved || 0" color="#6B9E5E" />
      <StatCard icon="Coin" label="学院经费总额" :value="formatMoney(stats.totalExpense || 0)" color="#C5A54E" />
    </div>

    <!-- Full-width approval trend chart -->
    <GlassCard class="dash-fade-up">
      <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">月度审批趋势</h2>
      <EChart :option="trendOption" height="280px" />
    </GlassCard>

    <!-- 3-column bottom -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 dash-fade-up">
      <GlassCard class="dash-fade-up">
        <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">项目状态分布</h2>
        <EChart :option="statusPieOption" height="280px" />
      </GlassCard>

      <GlassCard class="dash-fade-up" padding="p-4">
        <h2 class="text-base font-semibold text-[#1C1915] mb-3 font-display">最近审批动态</h2>
        <div v-if="activities.length" class="space-y-2.5 max-h-[300px] overflow-y-auto pr-1">
          <div v-for="(item, idx) in activities" :key="item.time + idx" class="timeline-item flex items-start gap-2.5 pb-2.5 border-b border-[#E5E0D5] last:border-0" :style="{ animationDelay: idx * 80 + 'ms' }">
            <div class="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-[#F5EFE0]">
              <el-icon :size="14" color="#C5A54E"><component :is="getActivityIcon(item.type)" /></el-icon>
            </div>
            <div class="flex-1 min-w-0">
              <p class="text-sm text-[#1C1915] truncate">{{ item.projectName }} <span class="text-[#9C9690]">— {{ item.operatorName }}</span></p>
              <div class="flex items-center gap-1.5 mt-0.5">
                <el-tag :type="getResultTagType(item.result)" size="small">{{ item.result }}</el-tag>
                <span class="text-xs text-[#9C9690] whitespace-nowrap">{{ item.time }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="text-sm text-[#9C9690] text-center py-6">暂无动态</div>
      </GlassCard>

      <!-- Monthly overview mini cards -->
      <GlassCard class="dash-fade-up">
        <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">本月概览</h2>
        <div class="space-y-3">
          <div class="card-section p-4 flex items-center justify-between">
            <span class="text-sm text-[#9C9690]">待审批项目</span>
            <span class="text-lg font-bold text-[#D4A24E] font-display">{{ stats.pendingApproval || 0 }}</span>
          </div>
          <div class="card-section p-4 flex items-center justify-between">
            <span class="text-sm text-[#9C9690]">本月已审批</span>
            <span class="text-lg font-bold text-[#6B9E5E] font-display">{{ stats.monthlyApproved || 0 }}</span>
          </div>
          <div class="card-section p-4 flex items-center justify-between">
            <span class="text-sm text-[#9C9690]">经费总额</span>
            <span class="text-lg font-bold text-[#C5A54E] font-display">{{ formatMoney(stats.totalExpense || 0) }}</span>
          </div>
        </div>
      </GlassCard>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { getDashboardSummary, getMonthlyTrend, getRecentActivities, getProjectStatistics } from '@/api/statistics'
import StatCard from '@/layout/components/StatCard.vue'
import EChart from '@/components/EChart.vue'
import GlassCard from '@/components/GlassCard.vue'

const GOLD_COLORS = ['#C5A54E', '#D4A24E', '#6B9E5E', '#C45C4E', '#9C9690', '#E5D9B3', '#8E7432']

const stats = ref({})
const monthlyData = ref([])
const activities = ref([])
const statusDistribution = ref([])

const formatMoney = (val) => {
  if (val >= 10000) return (val / 10000).toFixed(1) + '万'
  return val.toLocaleString()
}

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: {
    type: 'category',
    data: monthlyData.value.map(d => d.month),
    axisLine: { lineStyle: { color: '#E5E0D5' } },
    axisLabel: { color: '#9C9690' },
  },
  yAxis: {
    type: 'value',
    axisLine: { show: false },
    splitLine: { lineStyle: { color: '#F0EBE1' } },
    axisLabel: { color: '#9C9690' },
  },
  series: [{
    type: 'line',
    smooth: true,
    animationDuration: 1500,
    animationEasing: 'cubicOut',
    data: monthlyData.value.map(d => d.count),
    lineStyle: { color: '#C5A54E', width: 2 },
    itemStyle: { color: '#C5A54E' },
    areaStyle: {
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: 'rgba(197,165,78,0.3)' },
          { offset: 1, color: 'rgba(197,165,78,0.02)' },
        ],
      },
    },
  }],
}))

const statusPieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  color: GOLD_COLORS,
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    animationDuration: 1200,
    animationEasing: 'cubicOut',
    data: statusDistribution.value,
    label: { color: '#1C1915', fontSize: 12 },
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
  try { monthlyData.value = await getMonthlyTrend() } catch (e) {}
  try { activities.value = await getRecentActivities() } catch (e) {}
  try {
    const res = await getProjectStatistics()
    statusDistribution.value = res.statusDistribution || []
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
.card-section {
  background: #FAF7F2;
  border-radius: 10px;
  transition: background 0.2s;
}
.card-section:hover {
  background: #F5EFE0;
}
</style>
