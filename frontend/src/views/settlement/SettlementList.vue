<template>
  <div class="space-y-5">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">经费结算</h1>
    </div>

    <el-table :data="settlements" stripe border>
      <el-table-column prop="projectName" label="项目名称" min-width="200" />
      <el-table-column prop="totalBudget" label="总预算" width="130">
        <template #default="{ row }">¥{{ Number(row.totalBudget).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column prop="totalExpense" label="已报销" width="130">
        <template #default="{ row }">¥{{ Number(row.totalExpense || 0).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column label="剩余" width="130">
        <template #default="{ row }">¥{{ Number(row.balance || 0).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.settlementId ? 'success' : 'warning'" size="small">
            {{ row.settlementId ? '已结算' : '待结算' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="结算日期" width="120">
        <template #default="{ row }">{{ row.settlementDate || '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleSettle(row.projectId)" v-if="!row.settlementId && row.status === 'APPROVED'">结算</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination v-model:current="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="loadData" class="flex justify-end" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSettlementList, settleProject } from '@/api/settlement'
import { ElMessage, ElMessageBox } from 'element-plus'

const settlements = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)

const loadData = async () => {
  try {
    const res = await getSettlementList({ current: current.value, size: size.value })
    settlements.value = res.records || []
    total.value = res.total || 0
  } catch (e) {}
}

const handleSettle = async (projectId) => {
  try {
    await ElMessageBox.confirm('确认结算该项目？', '提示')
    await settleProject(projectId)
    ElMessage.success('结算成功')
    loadData()
  } catch (e) {}
}

onMounted(loadData)
</script>
