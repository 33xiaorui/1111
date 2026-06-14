<template>
  <div class="space-y-6">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">工作台</h1>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
      <div class="card-section p-6 bg-gradient-to-br from-[#C5A54E]/[0.08] to-[#C5A54E]/[0.03] border border-[#C5A54E]/15 relative overflow-hidden dash-fade-up">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-[#9C9690] text-sm">我的项目</p>
            <p class="text-3xl font-bold text-[#1C1915] font-display mt-1">{{ stats.totalProjects || 0 }} 个</p>
          </div>
          <el-icon :size="40" color="#C5A54E"><Document /></el-icon>
        </div>
      </div>
      <div class="card-section p-6 bg-gradient-to-br from-[#D4A24E]/[0.08] to-[#D4A24E]/[0.03] border border-[#D4A24E]/15 relative overflow-hidden dash-fade-up" style="animation-delay:0.15s">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-[#9C9690] text-sm">待处理事项</p>
            <p class="text-3xl font-bold text-[#1C1915] font-display mt-1">{{ (stats.pendingApproval || 0) + (stats.pendingExpense || 0) }} 项</p>
          </div>
          <el-icon :size="40" color="#D4A24E"><Bell /></el-icon>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 dash-fade-up" style="animation-delay:0.25s">
      <div class="lg:col-span-2 space-y-6">
        <GlassCard class="dash-fade-up">
          <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">月度报销趋势</h2>
          <EChart :option="monthlyOption" height="300px" />
        </GlassCard>
      </div>

      <div class="space-y-6">
        <GlassCard padding="p-4" class="dash-fade-up">
          <h2 class="text-base font-semibold text-[#1C1915] mb-3 font-display">最近动态</h2>
          <div v-if="activities.length" class="space-y-3 max-h-[240px] overflow-y-auto">
            <div v-for="(item, idx) in activities" :key="item.time" class="timeline-item flex items-start gap-2.5 pb-2.5 border-b border-[#E5E0D5] last:border-0" :style="{ animationDelay: idx * 80 + 'ms' }">
              <div class="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-[#F5EFE0]">
                <el-icon :size="14" color="#C5A54E"><component :is="getActivityIcon(item.type)" /></el-icon>
              </div>
              <div class="flex-1 min-w-0">
                <p class="text-sm text-[#1C1915] truncate">{{ item.projectName }}</p>
                <div class="flex items-center gap-1.5 mt-0.5">
                  <el-tag :type="getResultTagType(item.result)" size="small">{{ item.result }}</el-tag>
                  <span class="text-xs text-[#9C9690]">{{ item.time }}</span>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="text-sm text-[#9C9690] text-center py-6">暂无动态</div>
        </GlassCard>
        <div class="card-section p-4 dash-fade-up">
          <p class="text-[13px] font-semibold text-[#1C1915] mb-3">快捷入口</p>
          <div class="grid grid-cols-2 gap-2">
            <router-link to="/projects" class="card-section p-3 flex items-center gap-2 text-sm text-[#1C1915] hover:text-[#C5A54E] transition-colors">
              <el-icon :size="16" color="#C5A54E"><Document /></el-icon>
              <span>项目管理</span>
            </router-link>
            <router-link to="/expenses" class="card-section p-3 flex items-center gap-2 text-sm text-[#1C1915] hover:text-[#C5A54E] transition-colors">
              <el-icon :size="16" color="#C5A54E"><Tickets /></el-icon>
              <span>报销管理</span>
            </router-link>
            <router-link to="/expenses/analysis" class="card-section p-3 flex items-center gap-2 text-sm text-[#1C1915] hover:text-[#C5A54E] transition-colors">
              <el-icon :size="16" color="#C5A54E"><Coin /></el-icon>
              <span>经费分析</span>
            </router-link>
            <router-link to="/profile" class="card-section p-3 flex items-center gap-2 text-sm text-[#1C1915] hover:text-[#C5A54E] transition-colors">
              <el-icon :size="16" color="#C5A54E"><User /></el-icon>
              <span>个人中心</span>
            </router-link>
          </div>
        </div>
      </div>
    </div>

    <GlassCard class="dash-fade-up" style="animation-delay:0.4s">
      <h2 class="text-base font-semibold text-[#1C1915] mb-4 font-display">我的项目经费使用</h2>
      <div v-if="financeItems.length" class="space-y-4">
        <div v-for="(item, idx) in financeItems" :key="item.projectName" class="space-y-1.5">
          <div class="flex justify-between text-sm">
            <span class="text-[#1C1915] truncate max-w-[60%]">{{ item.projectName }}</span>
            <span class="text-[#C5A54E] font-medium">{{ (item.executionRate || 0).toFixed(1) }}%</span>
          </div>
          <div class="h-2.5 bg-[#F5F0E8] rounded-full overflow-hidden">
            <div class="h-full rounded-full transition-all duration-1000 ease-out" :style="{ width: '0%', background: `linear-gradient(90deg, #C5A54E, ${getBarColor(item.executionRate)})` }" :class="'progress-bar-anim'" :data-target="item.executionRate || 0" />
          </div>
        </div>
      </div>
      <div v-else class="text-sm text-[#9C9690] text-center py-8">暂无数据</div>
    </GlassCard>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { getDashboardSummary, getMonthlyTrend, getRecentActivities, getFinanceSummary } from '@/api/statistics'
import StatCard from '@/layout/components/StatCard.vue'
import EChart from '@/components/EChart.vue'
import GlassCard from '@/components/GlassCard.vue'
import { Document, Bell, Tickets, Coin, User } from '@element-plus/icons-vue'

const stats = ref({})
const monthlyData = ref([])
const activities = ref([])
const financeItems = ref([])

const formatMoney = (val) => {
  if (val >= 10000) return (val / 10000).toFixed(1) + '万'
  return val.toLocaleString()
}

const getBarColor = (rate) => {
  if (rate > 80) return '#6B9E5E'
  if (rate >= 50) return '#D4A24E'
  return '#C45C4E'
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
    animationDuration: 1500,
    animationEasing: 'cubicOut',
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

function animateProgressBars() {
  nextTick(() => {
    document.querySelectorAll('.progress-bar-anim').forEach((bar, i) => {
      setTimeout(() => {
        bar.style.width = bar.dataset.target + '%'
      }, i * 200 + 300)
    })
  })
}

onMounted(async () => {
  try { stats.value = await getDashboardSummary() } catch (e) {}
  try { monthlyData.value = await getMonthlyTrend() } catch (e) {}
  try { activities.value = await getRecentActivities() } catch (e) {}
  try {
    const res = await getFinanceSummary()
    financeItems.value = res || []
  } catch (e) {}
  animateProgressBars()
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
