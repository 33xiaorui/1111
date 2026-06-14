<template>
  <div class="space-y-6">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">财务工作台</h1>
    </div>

    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard icon="Clock" label="待审核" :value="stats.pendingAudit || 0" color="#D4A24E" />
      <StatCard icon="CircleCheck" label="本月已审" :value="stats.monthlyAudited || 0" color="#6B9E5E" />
      <StatCard icon="DataLine" label="通过率" :value="(stats.passRate || 0) + '%'" color="#C5A54E" />
      <StatCard icon="Coin" label="总报销金额" :value="formatMoney(stats.totalAmount || 0)" color="#C5A54E" />
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 dash-fade-up">
      <GlassCard class="dash-fade-up">
        <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">月度报销趋势</h2>
        <EChart :option="monthlyOption" height="280px" />
      </GlassCard>
      <GlassCard class="dash-fade-up">
        <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">报销类别分布</h2>
        <EChart :option="categoryOption" height="280px" />
      </GlassCard>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 dash-fade-up">
      <GlassCard class="lg:col-span-2 dash-fade-up">
        <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">项目经费健康度</h2>
        <el-table :data="healthData" stripe border style="width:100%">
          <el-table-column prop="projectName" label="项目" min-width="180" />
          <el-table-column label="执行率" width="200">
            <template #default="{ row }">
              <div class="flex items-center gap-2">
                <el-progress :percentage="Number(row.executionRate)" :stroke-width="14" :color="getHealthColor(row.executionRate)" :show-text="true" animated />
              </div>
            </template>
          </el-table-column>
        </el-table>
      </GlassCard>

      <div class="space-y-6">
        <GlassCard class="dash-fade-up">
          <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">通过率</h2>
          <EChart :option="passRateOption" height="250px" />
        </GlassCard>
        <GlassCard class="dash-fade-up">
          <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">资金概览</h2>
          <div class="space-y-3">
            <div class="card-section p-3 flex items-center justify-between">
              <span class="text-sm text-[#9C9690]">总预算</span>
              <span class="text-sm font-bold text-[#1C1915]">¥{{ formatMoney(stats.totalBudget || 0) }}</span>
            </div>
            <div class="card-section p-3 flex items-center justify-between">
              <span class="text-sm text-[#9C9690]">总报销</span>
              <span class="text-sm font-bold text-[#6B9E5E]">¥{{ formatMoney(stats.totalAmount || 0) }}</span>
            </div>
            <div class="card-section p-3 flex items-center justify-between">
              <span class="text-sm text-[#9C9690]">待审核</span>
              <span class="text-sm font-bold text-[#D4A24E]">¥{{ formatMoney(stats.totalPending || 0) }}</span>
            </div>
          </div>
        </GlassCard>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getDashboardSummary, getMonthlyTrend, getRecentActivities, getExpenseStatistics, getFinanceSummary } from '@/api/statistics'
import StatCard from '@/layout/components/StatCard.vue'
import EChart from '@/components/EChart.vue'
import GlassCard from '@/components/GlassCard.vue'

const GOLD_COLORS = ['#C5A54E', '#D4A24E', '#6B9E5E', '#C45C4E', '#9C9690', '#E5D9B3', '#8E7432']

const stats = ref({})
const monthlyData = ref([])
const activities = ref([])
const categoryDistribution = ref([])
const financeSummary = ref([])

const formatMoney = (val) => {
  if (val >= 10000) return (val / 10000).toFixed(1) + '万'
  return val.toLocaleString()
}

const monthlyOption = computed(() => ({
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
    data: monthlyData.value.map(d => d.amount),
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

const categoryOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  color: GOLD_COLORS,
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    animationDuration: 1200,
    animationEasing: 'cubicOut',
    data: categoryDistribution.value,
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

const healthData = computed(() => {
  if (!financeSummary.value.length) return []
  return financeSummary.value.map(item => ({
    ...item,
  }))
})

const passRateOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {d}%' },
  color: ['#6B9E5E', '#C5A54E', '#C45C4E', '#D4A24E'],
  series: [{
    type: 'pie',
    radius: ['45%', '72%'],
    center: ['50%', '50%'],
    animationDuration: 1200,
    animationEasing: 'cubicOut',
    data: [
      { value: stats.value.monthlyAudited || 0, name: '已审' },
      { value: stats.value.pendingAudit || 0, name: '待审' },
      { value: 0, name: '其他', color: '#E5E0D5' },
    ],
    label: { color: '#1C1915', fontSize: 11, formatter: '{b}\n{d}%' },
  }],
}))

const getHealthColor = (rate) => {
  const r = Number(rate) || 0
  if (r > 80) return '#6B9E5E'
  if (r >= 50) return '#C5A54E'
  return '#C45C4E'
}

onMounted(async () => {
  try { stats.value = await getDashboardSummary() } catch (e) {}
  try { monthlyData.value = await getMonthlyTrend() } catch (e) {}
  try { activities.value = await getRecentActivities() } catch (e) {}
  try {
    const res = await getExpenseStatistics()
    categoryDistribution.value = res.categoryDistribution || []
  } catch (e) {}
  try {
    financeSummary.value = (await getFinanceSummary()) || []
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
  background: #F8F5EE;
  border-radius: 8px;
}
</style>
