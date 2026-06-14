<template>
  <div class="space-y-5">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">报销审核</h1>
    </div>

    <el-table :data="expenses" stripe border>
      <el-table-column prop="projectName" label="项目名称" min-width="150">
        <template #default="{ row }">{{ getProjectName(row) }}</template>
      </el-table-column>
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
      <el-table-column prop="applyDate" label="申请日期" width="120" />
      <el-table-column prop="description" label="说明" min-width="150" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'PENDING_FINANCE'">
            <el-button link type="success" @click="handleAudit(row.id, 'APPROVED')">通过</el-button>
            <el-button link type="danger" @click="handleAudit(row.id, 'REJECTED')">驳回</el-button>
          </template>
          <el-button v-if="row.status === 'APPROVED'" link type="primary" @click="handlePay(row.id)">打款</el-button>
          <el-tag v-if="row.status === 'PAID'" type="success" size="small">已打款</el-tag>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination v-model:current="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="loadData" class="flex justify-end" />

    <el-dialog v-model="showDialog" :title="auditResult==='APPROVED'?'审核通过':'审核驳回'" width="500px">
      <el-form label-width="60px">
        <el-form-item label="意见">
          <el-input v-model="opinion" type="textarea" :rows="4" placeholder="请输入审核意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button :type="auditResult==='APPROVED'?'success':'danger'" @click="confirmAudit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPendingFinanceExpenses, financeAuditExpense, payExpense } from '@/api/expense'
import { ElMessage, ElMessageBox } from 'element-plus'

const expenses = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const showDialog = ref(false)
const auditResult = ref('')
const opinion = ref('')
const auditId = ref(null)
const categoryMap = { TRAVEL: '差旅费', EQUIPMENT: '设备费', MATERIAL: '材料费', LABOR: '劳务费', MEETING: '会议费', PUBLISH: '出版费', OTHER: '其他' }

const projectCache = ref({})
const getProjectName = (row) => {
  return row.projectName || projectCache.value[row.projectId] || `项目#${row.projectId}`
}

const loadData = async () => {
  try {
    const res = await getPendingFinanceExpenses({ current: current.value, size: size.value })
    expenses.value = res.records || []
    total.value = res.total || 0
  } catch (e) {}
}

const handleAudit = (id, result) => {
  auditId.value = id
  auditResult.value = result
  opinion.value = ''
  showDialog.value = true
}

const confirmAudit = async () => {
  try {
    await financeAuditExpense(auditId.value, { result: auditResult.value, opinion: opinion.value })
    ElMessage.success(auditResult.value === 'APPROVED' ? '审核通过' : '已驳回')
    showDialog.value = false
    loadData()
  } catch (e) {}
}

const handlePay = async (id) => {
  try {
    await ElMessageBox.confirm('确认对该报销进行打款？', '打款确认')
    await payExpense(id)
    ElMessage.success('打款成功')
    loadData()
  } catch (e) {}
}

onMounted(loadData)
</script>
