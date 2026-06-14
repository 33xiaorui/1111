<template>
  <div class="space-y-5">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">经费分析</h1>
    </div>
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard icon="Wallet" label="总预算" :value="'¥' + totalBudget" color="#C5A54E" />
      <StatCard icon="CreditCard" label="已使用" :value="'¥' + totalExpense" color="#D4A24E" />
      <StatCard icon="Coin" label="剩余" :value="'¥' + remainBudget" color="#6B9E5E" />
      <StatCard icon="TrendCharts" label="平均执行率" :value="avgRate + '%'" color="#8E7432" />
    </div>
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-5">
      <GlassCard class="page-fade-up">
        <h3 class="text-[15px] font-semibold text-[#1C1915] mb-4">各项目预算执行率</h3>
        <EChart :option="barOption" height="350px" />
      </GlassCard>
      <GlassCard class="page-fade-up">
        <h3 class="text-[15px] font-semibold text-[#1C1915] mb-4">各类别经费占比</h3>
        <EChart :option="doughnutOption" height="350px" />
      </GlassCard>
    </div>
    <GlassCard class="page-fade-up">
      <h3 class="text-[15px] font-semibold text-[#1C1915] mb-4">经费明细</h3>
      <el-table :data="summaryData" stripe border>
        <el-table-column prop="projectName" label="项目名称" min-width="180" />
        <el-table-column prop="budgetTotal" label="总预算" width="130">
          <template #default="{ row }">¥{{ Number(row.budgetTotal).toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="totalExpense" label="已使用" width="130">
          <template #default="{ row }">¥{{ Number(row.totalExpense).toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="executionRate" label="执行率(%)" width="180">
          <template #default="{ row }">
            <el-progress :percentage="Number(row.executionRate)" :stroke-width="14" :color="'#C5A54E'" />
          </template>
        </el-table-column>
      </el-table>
    </GlassCard>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { getFinanceSummary, getExpenseStatistics } from '@/api/statistics'
import EChart from '@/components/EChart.vue'
import GlassCard from '@/components/GlassCard.vue'
import StatCard from '@/layout/components/StatCard.vue'

const summaryData = ref([])

const totalBudget = computed(() => {
  const sum = summaryData.value.reduce((s, i) => s + (Number(i.budgetTotal) || 0), 0)
  return sum.toLocaleString()
})
const totalExpense = computed(() => {
  const sum = summaryData.value.reduce((s, i) => s + (Number(i.totalExpense) || 0), 0)
  return sum.toLocaleString()
})
const remainBudget = computed(() => {
  const b = summaryData.value.reduce((s, i) => s + (Number(i.budgetTotal) || 0), 0)
  const e = summaryData.value.reduce((s, i) => s + (Number(i.totalExpense) || 0), 0)
  return Math.max(0, b - e).toLocaleString()
})
const avgRate = computed(() => {
  if (!summaryData.value.length) return '0'
  const avg = summaryData.value.reduce((s, i) => s + (Number(i.executionRate) || 0), 0) / summaryData.value.length
  return avg.toFixed(1)
})

const barOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  legend: { data: ['预算', '已使用'], top: 0 },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'value' },
  yAxis: { type: 'category', data: summaryData.value.map(i => i.projectName) },
  series: [
    { name: '预算', type: 'bar', stack: 'total', barWidth: 20, animationDuration: 1500, animationEasing: 'cubicOut', itemStyle: { color: '#E5E0D5' }, data: summaryData.value.map(i => Number(i.budgetTotal) || 0) },
    { name: '已使用', type: 'bar', stack: 'total', barWidth: 20, animationDuration: 1500, animationEasing: 'cubicOut', itemStyle: { color: '#C5A54E' }, data: summaryData.value.map(i => Number(i.totalExpense) || 0) },
  ],
}))

const categoryData = ref([])
const doughnutOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
  color: ['#C5A54E', '#D4A24E', '#8E7432', '#E5D9B3', '#6B9E5E', '#9C9690'],
  legend: { orient: 'vertical', right: '5%', top: 'center' },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    center: ['40%', '50%'],
    avoidLabelOverlap: false,
    animationDuration: 1500,
    animationEasing: 'cubicOut',
    label: { show: false },
    emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
    data: categoryData.value,
  }],
}))

onMounted(async () => {
  try { summaryData.value = (await getFinanceSummary()) || [] } catch (e) {}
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
