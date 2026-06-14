<template>
  <div class="space-y-5">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">经费报表</h1>
    </div>
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard icon="Wallet" label="总预算" :value="'¥' + totalBudget" color="#C5A54E" />
      <StatCard icon="Select" label="已报销" :value="'¥' + totalReimbursed" color="#6B9E5E" />
      <StatCard icon="Clock" label="待审核" :value="'¥' + totalPending" color="#D4A24E" />
      <StatCard icon="CircleCheck" label="通过率" :value="passRate + '%'" color="#8E7432" />
    </div>
    <GlassCard class="page-fade-up">
      <EChart :option="rankOption" height="350px" />
    </GlassCard>
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-5">
      <GlassCard class="page-fade-up">
        <h3 class="text-[15px] font-semibold text-[#1C1915] mb-4">月度报销趋势</h3>
        <EChart :option="lineOption" height="300px" />
      </GlassCard>
      <GlassCard class="page-fade-up">
        <h3 class="text-[15px] font-semibold text-[#1C1915] mb-4">报销类别分布</h3>
        <EChart :option="pieOption" height="300px" />
      </GlassCard>
    </div>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getDashboardSummary, getMonthlyTrend, getExpenseStatistics, getFinanceSummary } from '@/api/statistics'
import EChart from '@/components/EChart.vue'
import GlassCard from '@/components/GlassCard.vue'
import StatCard from '@/layout/components/StatCard.vue'

const dashboardData = ref({})
const totalBudget = computed(() => (Number(dashboardData.value.totalBudget) || 0).toLocaleString())
const totalReimbursed = computed(() => (Number(dashboardData.value.totalReimbursed) || 0).toLocaleString())
const totalPending = computed(() => (Number(dashboardData.value.totalPending) || 0).toLocaleString())
const passRate = computed(() => {
  const r = Number(dashboardData.value.passRate) || 0
  return r.toFixed(1)
})

const summaryData = ref([])
const rankOption = computed(() => {
  const sorted = [...summaryData.value].sort((a, b) => (Number(b.executionRate) || 0) - (Number(a.executionRate) || 0))
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', max: 100 },
    yAxis: { type: 'category', data: sorted.map(i => i.projectName) },
    series: [{
      type: 'bar',
      animationDuration: 1500,
      animationEasing: 'cubicOut',
      data: sorted.map(i => ({
        value: Number(i.executionRate) || 0,
        itemStyle: {
          color: (Number(i.executionRate) || 0) > 80 ? '#6B9E5E' : (Number(i.executionRate) || 0) >= 50 ? '#C5A54E' : '#C45C4E',
          borderRadius: [0, 4, 4, 0],
        },
      })),
      barWidth: 20,
      label: { show: true, position: 'right', formatter: '{c}%' },
    }],
  }
})

const monthlyData = ref([])
const lineOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: monthlyData.value.map(i => i.month), boundaryGap: false },
  yAxis: { type: 'value' },
  series: [{
    type: 'line',
    smooth: true,
    animationDuration: 1500,
    animationEasing: 'cubicOut',
    data: monthlyData.value.map(i => Number(i.amount) || 0),
    lineStyle: { color: '#C5A54E', width: 2 },
    areaStyle: {
      color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(197,165,78,0.3)' },
        { offset: 1, color: 'rgba(197,165,78,0.02)' },
      ]),
    },
    itemStyle: { color: '#C5A54E' },
  }],
}))

const categoryData = ref([])
const pieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
  color: ['#C5A54E', '#D4A24E', '#8E7432', '#E5D9B3', '#6B9E5E', '#9C9690'],
  legend: { orient: 'vertical', right: '5%', top: 'center' },
  series: [{
    type: 'pie',
    radius: ['35%', '65%'],
    animationDuration: 1500,
    animationEasing: 'cubicOut',
    center: ['40%', '50%'],
    avoidLabelOverlap: false,
    label: { show: false },
    emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
    data: categoryData.value,
  }],
}))

onMounted(async () => {
  try { dashboardData.value = (await getDashboardSummary()) || {} } catch (e) {}
  try { summaryData.value = (await getFinanceSummary()) || [] } catch (e) {}
  try { monthlyData.value = (await getMonthlyTrend()) || [] } catch (e) {}
  try { const res = await getExpenseStatistics(); categoryData.value = res?.categoryDistribution || [] } catch (e) {}
})
</script>

<style scoped>
.page-fade-up {
  animation: pageFadeUp 0.6s ease-out both;
}
.page-fade-up:nth-child(2) { animation-delay: 0.1s; }
.page-fade-up:nth-child(3) { animation-delay: 0.2s; }
.page-fade-up:nth-child(4) { animation-delay: 0.3s; }
@keyframes pageFadeUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
