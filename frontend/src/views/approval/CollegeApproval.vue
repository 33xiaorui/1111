<template>
  <div class="space-y-5">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">学院审批</h1>
    </div>

    <el-table :data="projects" stripe border>
      <el-table-column prop="projectName" label="项目名称" min-width="200" />
      <el-table-column prop="projectType" label="类型" width="100">
        <template #default="{ row }">{{ typeMap[row.projectType] }}</template>
      </el-table-column>
      <el-table-column prop="budgetTotal" label="总预算" width="120">
        <template #default="{ row }">¥{{ Number(row.budgetTotal).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column prop="applyDate" label="申报日期" width="120" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="success" @click="handleApprove(row.id, 'APPROVED')">通过</el-button>
          <el-button link type="danger" @click="handleApprove(row.id, 'REJECTED')">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination v-model:current="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="loadData" class="flex justify-end" />

    <el-dialog v-model="showDialog" :title="approvalResult==='APPROVED'?'审批通过':'审批驳回'" width="500px">
      <el-form label-width="60px">
        <el-form-item label="意见">
          <el-input v-model="opinion" type="textarea" :rows="4" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button :type="approvalResult==='APPROVED'?'success':'danger'" @click="confirmApprove">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPendingApprovals, approve } from '@/api/approval'
import { ElMessage } from 'element-plus'

const projects = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const showDialog = ref(false)
const approvalResult = ref('')
const opinion = ref('')
const approveProjectId = ref(null)
const level = 'COLLEGE'
const typeMap = { NATIONAL: '国家级', PROVINCIAL: '省部级', SCHOOL: '校级', HORIZONTAL: '横向' }

const loadData = async () => {
  try {
    const res = await getPendingApprovals({ level, current: current.value, size: size.value })
    projects.value = res.records || []
    total.value = res.total || 0
  } catch (e) {}
}

const handleApprove = (id, result) => {
  approveProjectId.value = id
  approvalResult.value = result
  opinion.value = ''
  showDialog.value = true
}

const confirmApprove = async () => {
  try {
    await approve({ projectId: approveProjectId.value, approvalLevel: level, result: approvalResult.value, opinion: opinion.value })
    ElMessage.success(approvalResult.value === 'APPROVED' ? '审批通过' : '已驳回')
    showDialog.value = false
    loadData()
  } catch (e) {}
}

onMounted(loadData)
</script>
