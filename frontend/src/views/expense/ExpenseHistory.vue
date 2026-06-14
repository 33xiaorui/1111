<template>
  <div class="space-y-5">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">报销记录</h1>
    </div>
    <div class="flex gap-2 mb-2">
      <el-select v-model="filters.status" placeholder="状态" clearable @change="loadData" style="width:140px">
        <el-option label="待院系审核" value="PENDING_COLLEGE" />
        <el-option label="待财务审核" value="PENDING_FINANCE" />
        <el-option label="已通过" value="APPROVED" />
        <el-option label="已驳回" value="REJECTED" />
        <el-option label="已撤回" value="WITHDRAWN" />
        <el-option label="已打款" value="PAID" />
      </el-select>
      <el-select v-model="filters.category" placeholder="类别" clearable @change="loadData" style="width:140px">
        <el-option v-for="(label, key) in categoryMap" :key="key" :label="label" :value="key" />
      </el-select>
    </div>
    <el-table :data="records" stripe border>
      <el-table-column prop="projectName" label="项目名称" min-width="180" />
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="category" label="类别" width="100">
        <template #default="{ row }">{{ categoryMap[row.category] || row.category }}</template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="{ row }">¥{{ Number(row.amount).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="auditOpinion" label="审核意见" min-width="150" show-overflow-tooltip />
      <el-table-column prop="applyDate" label="申请日期" width="120" />
    </el-table>
    <el-pagination v-model:current="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="loadData" class="flex justify-end" />
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getExpenseHistory } from '@/api/expense'
const records = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const filters = reactive({ status: '', category: '' })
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

const loadData = async () => {
  try {
    const params = { current: current.value, size: size.value }
    if (filters.status) params.status = filters.status
    if (filters.category) params.category = filters.category
    const res = await getExpenseHistory(params)
    records.value = res.records || []
    total.value = res.total || 0
  } catch (e) {}
}
onMounted(loadData)
</script>
