<template>
  <div class="space-y-5">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">审批历史</h1>
    </div>
    <div class="flex gap-2 mb-2">
      <el-select v-model="filters.level" placeholder="审批级别" clearable @change="loadData" style="width:140px">
        <el-option label="学院审批" value="COLLEGE" />
        <el-option label="校级审批" value="SCHOOL" />
      </el-select>
      <el-select v-model="filters.result" placeholder="审批结果" clearable @change="loadData" style="width:140px">
        <el-option label="通过" value="APPROVED" />
        <el-option label="驳回" value="REJECTED" />
      </el-select>
    </div>
    <el-table :data="records" stripe border>
      <el-table-column prop="projectName" label="项目名称" min-width="200" />
      <el-table-column prop="approvalLevel" label="审批级别" width="100">
        <template #default="{ row }">{{ row.approvalLevel === 'COLLEGE' ? '学院' : '校级' }}</template>
      </el-table-column>
      <el-table-column prop="result" label="结果" width="80">
        <template #default="{ row }">
          <el-tag :type="row.result === 'APPROVED' ? 'success' : 'danger'" size="small">{{ row.result === 'APPROVED' ? '通过' : '驳回' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="opinion" label="审批意见" min-width="200" show-overflow-tooltip />
      <el-table-column prop="approverName" label="审批人" width="100" />
      <el-table-column prop="approveTime" label="审批时间" width="160" />
    </el-table>
    <el-pagination v-model:current="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="loadData" class="flex justify-end" />
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getApprovalHistory } from '@/api/approval'
const records = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const filters = reactive({ level: '', result: '' })
const loadData = async () => {
  try {
    const params = { current: current.value, size: size.value }
    if (filters.level) params.level = filters.level
    if (filters.result) params.result = filters.result
    const res = await getApprovalHistory(params)
    records.value = res.records || []
    total.value = res.total || 0
  } catch (e) {}
}
onMounted(loadData)
</script>
