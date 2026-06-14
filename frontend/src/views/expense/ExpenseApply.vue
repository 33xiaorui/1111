<template>
  <div class="space-y-5">
    <div class="flex items-center gap-2">
      <el-button @click="$router.back()" link class="!text-[#9C9690]">返回</el-button>
      <h1 class="page-title">{{ isEdit ? '修改报销' : '报销申请' }}</h1>
    </div>

    <div class="card-section p-6" style="max-width: 700px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="项目">
          <el-select v-model="form.projectId" placeholder="选择项目" style="width: 100%" :disabled="isEdit">
            <el-option v-for="p in projectList" :key="p.id" :label="p.projectName" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类别">
          <el-select v-model="form.category" placeholder="选择类别" style="width: 100%">
            <el-option v-for="(label, key) in categoryMap" :key="key" :label="label" :value="key" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="发票号">
          <el-input v-model="form.invoiceNo" placeholder="请输入发票号" />
        </el-form-item>
        <el-form-item label="发票附件">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="true"
            :limit="1"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :file-list="fileList"
            accept=".jpg,.jpeg,.png,.pdf"
          >
            <el-button size="small" type="primary">上传发票</el-button>
            <template #tip>
              <div class="el-upload__tip text-xs text-[#9C9690]">支持 JPG/PNG/PDF，最大 10MB</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="收款账号">
          <el-input v-model="form.payeeAccount" placeholder="请输入收款银行账号" />
        </el-form-item>
        <el-form-item label="收款人">
          <el-input v-model="form.payeeName" placeholder="请输入收款人姓名" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入报销说明" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">{{ isEdit ? '保存修改' : '提交申请' }}</el-button>
          <el-button v-if="isEdit" type="success" @click="handleResubmit" :loading="resubmitLoading" :disabled="!saved">重新提交</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getMyProjects } from '@/api/project'
import { submitExpenseClaim, updateExpense, resubmitExpense, getExpenseDetail } from '@/api/expense'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const resubmitLoading = ref(false)
const saved = ref(false)
const projectList = ref([])
const fileList = ref([])
const form = reactive({ projectId: '', category: '', amount: 0, invoiceNo: '', description: '', invoiceFile: '', payeeAccount: '', payeeName: '' })
const categoryMap = { TRAVEL: '差旅费', EQUIPMENT: '设备费', MATERIAL: '材料费', LABOR: '劳务费', MEETING: '会议费', PUBLISH: '出版费', OTHER: '其他' }

const editId = computed(() => route.query.id || null)
const isEdit = computed(() => !!editId.value)

const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.invoiceFile = response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const loadProjects = async () => {
  try {
    const res = await getMyProjects({ current: 1, size: 100 })
    projectList.value = res.records || []
  } catch (e) {}
}

const loadDetail = async () => {
  if (!editId.value) return
  try {
    const res = await getExpenseDetail(editId.value)
    Object.assign(form, {
      projectId: res.projectId,
      category: res.category,
      amount: res.amount,
      invoiceNo: res.invoiceNo || '',
      description: res.description || '',
      invoiceFile: res.invoiceFile || '',
      payeeAccount: res.payeeAccount || '',
      payeeName: res.payeeName || '',
    })
    if (form.invoiceFile) {
      fileList.value = [{ name: '已上传发票', url: form.invoiceFile }]
    }
  } catch (e) {}
}

const handleSubmit = async () => {
  if (!form.projectId) { ElMessage.warning('请选择项目'); return }
  if (!form.category) { ElMessage.warning('请选择类别'); return }
  if (!form.amount || form.amount <= 0) { ElMessage.warning('请输入金额'); return }
  if (!form.invoiceNo) { ElMessage.warning('请输入发票号'); return }
  if (!form.payeeAccount) { ElMessage.warning('请输入收款账号'); return }
  if (!form.payeeName) { ElMessage.warning('请输入收款人'); return }
  loading.value = true
  try {
    if (isEdit.value) {
      await updateExpense(editId.value, form)
      ElMessage.success('保存成功')
      saved.value = true
    } else {
      await submitExpenseClaim(form)
      ElMessage.success('提交成功')
      router.push('/expenses')
    }
  } catch (e) {} finally { loading.value = false }
}

const handleResubmit = async () => {
  if (!saved.value) { ElMessage.warning('请先保存修改'); return }
  resubmitLoading.value = true
  try {
    await resubmitExpense(editId.value)
    ElMessage.success('已重新提交')
    router.push('/expenses')
  } catch (e) {} finally { resubmitLoading.value = false }
}

onMounted(() => {
  loadProjects()
  loadDetail()
})
</script>
