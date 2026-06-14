<template>
  <div class="space-y-5">
    <div class="flex items-center justify-between">
      <h1 class="page-title">报销管理</h1>
      <el-button type="primary" @click="$router.push('/expenses/apply')"><el-icon><Plus /></el-icon> 申请报销</el-button>
    </div>

    <div class="grid grid-cols-2 lg:grid-cols-4 gap-3 mb-4" v-if="expenseStats">
      <GlassCard class="page-fade-up p-4 text-center">
        <p class="text-xs text-[#9C9690] mb-1">总报销金额</p>
        <p class="text-lg font-bold text-[#1C1915] font-display">¥{{ formatMoney(totalAmount) }}</p>
      </GlassCard>
      <GlassCard class="page-fade-up p-4 text-center">
        <p class="text-xs text-[#9C9690] mb-1">已通过</p>
        <p class="text-lg font-bold text-[#6B9E5E] font-display">¥{{ formatMoney(approvedAmount) }}</p>
      </GlassCard>
      <GlassCard class="page-fade-up p-4 text-center">
        <p class="text-xs text-[#9C9690] mb-1">待审核</p>
        <p class="text-lg font-bold text-[#D4A24E] font-display">¥{{ formatMoney(pendingAmount) }}</p>
      </GlassCard>
      <GlassCard class="page-fade-up p-4 text-center">
        <p class="text-xs text-[#9C9690] mb-1">已驳回</p>
        <p class="text-lg font-bold text-[#C45C4E] font-display">¥{{ formatMoney(rejectedAmount) }}</p>
      </GlassCard>
    </div>

    <el-table :data="expenses" stripe border>
      <el-table-column prop="category" label="类别" width="100">
        <template #default="{ row }">{{ categoryMap[row.category] || row.category }}</template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="{ row }">¥{{ Number(row.amount).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column prop="invoiceNo" label="发票号" width="150" />
      <el-table-column label="发票" width="80">
        <template #default="{ row }">
          <el-button v-if="row.invoiceFile" link type="primary" @click="window.open(row.invoiceFile, '_blank')">查看</el-button>
          <span v-else class="text-[#9C9690]">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="applyDate" label="申请日期" width="120" />
      <el-table-column prop="description" label="说明" min-width="150" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING_COLLEGE'" link type="warning" @click="handleWithdraw(row.id)">撤回</el-button>
          <el-button v-if="row.status === 'WITHDRAWN'" link type="primary" @click="$router.push({ path: '/expenses/apply', query: { id: row.id } })">修改</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="flex justify-end mt-4">
      <el-pagination v-model:current="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getExpenseList, withdrawExpense } from '@/api/expense'
import { getExpenseStatistics } from '@/api/statistics'
import { ElMessage, ElMessageBox } from 'element-plus'
import GlassCard from '@/components/GlassCard.vue'

const expenses = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const categoryMap = { TRAVEL: '差旅费', EQUIPMENT: '设备费', MATERIAL: '材料费', LABOR: '劳务费', MEETING: '会议费', PUBLISH: '出版费', OTHER: '其他' }

const statusMap = {
  PENDING_COLLEGE: '待院系审核',
  PENDING_FINANCE: '待财务审核',
  APPROVED: '已通过',
  REJECTED: '已驳回',
  WITHDRAWN: '已撤回',
  PAID: '已打款',
}

const statusTypeMap = {
  PENDING_COLLEGE: 'warning',
  PENDING_FINANCE: 'warning',
  APPROVED: 'success',
  REJECTED: 'danger',
  WITHDRAWN: 'info',
  PAID: 'success',
}

const statusLabel = (s) => statusMap[s] || s
const statusTagType = (s) => statusTypeMap[s] || 'info'

const expenseStats = ref(null)
const totalAmount = ref(0)
const approvedAmount = ref(0)
const pendingAmount = ref(0)
const rejectedAmount = ref(0)

const formatMoney = (val) => {
  return Number(val || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const loadData = async () => {
  try {
    const res = await getExpenseList({ current: current.value, size: size.value })
    expenses.value = res.records || []
    total.value = res.total || 0
  } catch (e) {}
}

const handleWithdraw = async (id) => {
  try {
    await ElMessageBox.confirm('确认撤回该报销申请？', '提示')
    await withdrawExpense(id)
    ElMessage.success('已撤回')
    loadData()
  } catch (e) {}
}

onMounted(async () => {
  loadData()
  try {
    const stats = await getExpenseStatistics()
    expenseStats.value = stats
    const sd = stats?.statusDistribution || []
    totalAmount.value = sd.reduce((s, i) => s + (Number(i.amount) || 0), 0)
    approvedAmount.value = sd.find(i => ['已通过', 'APPROVED'].includes(i.name))?.amount || 0
    pendingAmount.value = sd.reduce((s, i) => {
      if (['待院系审核', '待财务审核', 'PENDING_COLLEGE', 'PENDING_FINANCE'].includes(i.name)) return s + (Number(i.amount) || 0)
      return s
    }, 0)
    rejectedAmount.value = sd.find(i => ['已驳回', 'REJECTED'].includes(i.name))?.amount || 0
  } catch (e) {}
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
