<template>
  <div class="space-y-5">
    <div class="flex items-center justify-between">
      <div class="flex gap-2">
        <el-button :type="filter==='ALL'?'primary':''"  @click="filter='ALL';loadData()">全部</el-button>
        <el-button :type="filter==='DRAFT'?'primary':''"  @click="filter='DRAFT';loadData()">草稿</el-button>
        <el-button :type="filter==='PENDING'?'primary':''"  @click="filter='PENDING';loadData()">审批中</el-button>
        <el-button :type="filter==='APPROVED'?'primary':''"  @click="filter='APPROVED';loadData()">已通过</el-button>
        <el-button :type="filter==='REJECTED'?'primary':''"  @click="filter='REJECTED';loadData()">已驳回</el-button>
      </div>
      <div class="flex gap-2">
        <el-input v-model="keyword" placeholder="搜索项目名" clearable @clear="loadData()" style="width:200px" />
        <el-button type="primary"  @click="loadData()">搜索</el-button>
        <el-button type="primary"  @click="showCreate=true" v-if="userStore.isResearcher">
          <el-icon><Plus /></el-icon> 新建项目
        </el-button>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-4" v-if="projectStats">
      <GlassCard class="page-fade-up p-4">
        <h3 class="text-sm font-semibold text-[#1C1915] mb-2">项目状态分布</h3>
        <EChart :option="statusChartOption" height="200px" />
      </GlassCard>
      <GlassCard class="page-fade-up p-4">
        <h3 class="text-sm font-semibold text-[#1C1915] mb-2">项目类型分布</h3>
        <EChart :option="typeChartOption" height="200px" />
      </GlassCard>
    </div>

    <el-table :data="projects" stripe border>
      <el-table-column prop="projectName" label="项目名称" min-width="200" />
      <el-table-column prop="projectType" label="类型" width="100">
        <template #default="{ row }">{{ typeMap[row.projectType] }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="budgetTotal" label="总预算" width="120">
        <template #default="{ row }">¥{{ Number(row.budgetTotal).toLocaleString() }}</template>
      </el-table-column>
      <el-table-column prop="applyDate" label="申报日期" width="120" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/projects/${row.id}`)">详情</el-button>
          <el-button link type="primary" @click="submitProject(row.id)" v-if="row.status==='DRAFT'">提交</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="flex justify-end mt-4">
      <el-pagination v-model:current="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="loadData" />
    </div>

    <el-dialog v-model="showCreate" title="新建项目" width="600px">
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="项目名称"><el-input v-model="createForm.projectName" /></el-form-item>
        <el-form-item label="项目类型">
          <el-select v-model="createForm.projectType" placeholder="选择类型">
            <el-option label="国家级" value="NATIONAL" />
            <el-option label="省部级" value="PROVINCIAL" />
            <el-option label="校级" value="SCHOOL" />
            <el-option label="横向" value="HORIZONTAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="总预算"><el-input-number v-model="createForm.budgetTotal" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="createForm.description" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreate=false">取消</el-button>
        <el-button type="primary" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getMyProjects, getProjectList, createProject, submitProject as submitProjectApi } from '@/api/project'
import { getProjectStatistics } from '@/api/statistics'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import EChart from '@/components/EChart.vue'
import GlassCard from '@/components/GlassCard.vue'

const userStore = useUserStore()
const projects = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const filter = ref('ALL')
const keyword = ref('')
const showCreate = ref(false)
const createForm = reactive({ projectName: '', projectType: '', budgetTotal: 0, description: '' })

const projectStats = ref(null)

const statusChartOption = computed(() => {
  if (!projectStats.value?.statusDistribution) return {}
  return {
    tooltip: { trigger: 'item' },
    color: ['#C5A54E', '#D4A24E', '#6B9E5E', '#C45C4E', '#9C9690', '#E5D9B3'],
    series: [{ type: 'pie', radius: ['35%', '65%'], animationDuration: 1500, animationEasing: 'cubicOut', data: projectStats.value.statusDistribution }]
  }
})

const typeChartOption = computed(() => {
  if (!projectStats.value?.typeDistribution) return {}
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: projectStats.value.typeDistribution.map(i => i.name) },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', animationDuration: 1500, animationEasing: 'cubicOut', data: projectStats.value.typeDistribution.map(i => i.value), itemStyle: { color: '#C5A54E', borderRadius: [4, 4, 0, 0] } }]
  }
})

const typeMap = { NATIONAL: '国家级', PROVINCIAL: '省部级', SCHOOL: '校级', HORIZONTAL: '横向' }
const statusMap = { DRAFT: '草稿', PENDING_COLLEGE: '待学院审批', PENDING_SCHOOL: '待校级审批', APPROVED: '已通过', REJECTED: '已驳回', SETTLED: '已结算', CLOSED: '已关闭' }

const statusType = (s) => {
  const m = { DRAFT: 'info', PENDING_COLLEGE: 'warning', PENDING_SCHOOL: 'warning', APPROVED: 'success', REJECTED: 'danger', SETTLED: 'info', CLOSED: 'info' }
  return m[s] || 'info'
}

const loadData = async () => {
  try {
    const status = filter.value === 'ALL' ? undefined : filter.value === 'PENDING' ? 'PENDING_COLLEGE,PENDING_SCHOOL' : filter.value
    const params = { current: current.value, size: size.value, status, keyword: keyword.value }
    const isMgmt = userStore.isCollegeAdmin || userStore.isSchoolAdmin
    const res = isMgmt ? await getProjectList(params) : await getMyProjects(params)
    projects.value = res.records || []
    total.value = res.total || 0
  } catch (e) { ElMessage.error(e.message || '加载失败') }
}

const handleCreate = async () => {
  try {
    await createProject(createForm)
    ElMessage.success('创建成功')
    showCreate.value = false
    Object.assign(createForm, { projectName: '', projectType: '', budgetTotal: 0, description: '' })
    loadData()
  } catch (e) { ElMessage.error(e.message || '创建失败') }
}

const submitProject = async (id) => {
  try {
    await submitProjectApi(id)
    ElMessage.success('提交成功')
    loadData()
  } catch (e) { ElMessage.error(e.message || '提交失败') }
}

onMounted(async () => {
  loadData()
  try {
    projectStats.value = await getProjectStatistics()
  } catch (e) { console.error('Failed to load stats', e) }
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
