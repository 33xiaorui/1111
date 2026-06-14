<template>
  <div class="space-y-5">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">{{ pageTitle }}</h1>
    </div>
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard icon="Folder" label="项目总数" :value="projectCount" color="#C5A54E" />
      <StatCard icon="Wallet" label="总预算" :value="'¥' + totalBudget" color="#D4A24E" />
      <StatCard icon="CreditCard" label="已使用" :value="'¥' + totalExpense" color="#8E7432" />
      <StatCard icon="TrendCharts" label="平均执行率" :value="avgRate + '%'" color="#6B9E5E" />
    </div>
    <GlassCard class="page-fade-up">
      <h3 class="text-[15px] font-semibold text-[#1C1915] mb-4">各项目预算执行率</h3>
      <el-table :data="sortedData" stripe border>
        <el-table-column prop="projectName" label="项目名称" min-width="180" />
        <el-table-column prop="budgetTotal" label="总预算" width="130">
          <template #default="{ row }">¥{{ Number(row.budgetTotal).toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="totalExpense" label="已使用" width="130">
          <template #default="{ row }">¥{{ Number(row.totalExpense).toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="executionRate" label="执行率" width="200">
          <template #default="{ row }">
            <el-progress :percentage="Number(row.executionRate)" :stroke-width="14" :color="getProgressColor(row.executionRate)" :show-text="true" animated />
          </template>
        </el-table-column>
      </el-table>
    </GlassCard>
    <GlassCard class="page-fade-up">
      <h3 class="text-[15px] font-semibold text-[#1C1915] mb-4">经费使用趋势</h3>
      <EChart :option="trendOption" height="300px" />
    </GlassCard>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getFinanceSummary, getMonthlyTrend } from '@/api/statistics'
import EChart from '@/components/EChart.vue'
import GlassCard from '@/components/GlassCard.vue'
import StatCard from '@/layout/components/StatCard.vue'

const userStore = useUserStore()
const pageTitle = computed(() => userStore.isSchoolAdmin ? '校级经费总览' : '学院经费总览')

const summaryData = ref([])
const sortedData = computed(() => [...summaryData.value].sort((a, b) => (Number(b.executionRate) || 0) - (Number(a.executionRate) || 0)))

const projectCount = computed(() => summaryData.value.length)
const totalBudget = computed(() => summaryData.value.reduce((s, i) => s + (Number(i.budgetTotal) || 0), 0).toLocaleString())
const totalExpense = computed(() => summaryData.value.reduce((s, i) => s + (Number(i.totalExpense) || 0), 0).toLocaleString())
const avgRate = computed(() => {
  if (!summaryData.value.length) return '0'
  return (summaryData.value.reduce((s, i) => s + (Number(i.executionRate) || 0), 0) / summaryData.value.length).toFixed(1)
})

function getProgressColor(rate) {
  const r = Number(rate) || 0
  if (r > 80) return '#6B9E5E'
  if (r >= 50) return '#C5A54E'
  return '#C45C4E'
}

const monthlyData = ref([])
const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: monthlyData.value.map(i => i.month) },
  yAxis: { type: 'value' },
  series: [{
    type: 'bar',
    data: monthlyData.value.map(i => Number(i.amount) || 0),
    itemStyle: { color: '#C5A54E', borderRadius: [4, 4, 0, 0] },
    barWidth: '40%',
    animationDuration: 1500,
    animationEasing: 'cubicOut',
  }],
}))

onMounted(async () => {
  try { summaryData.value = (await getFinanceSummary()) || [] } catch (e) {}
  try { monthlyData.value = (await getMonthlyTrend()) || [] } catch (e) {}
})
</script>

<style scoped>
.page-fade-up {
  animation: pageFadeUp 0.6s ease-out both;
}
.page-fade-up:nth-child(2) { animation-delay: 0.15s; }
.page-fade-up:nth-child(3) { animation-delay: 0.3s; }
@keyframes pageFadeUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
