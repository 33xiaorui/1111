<template>
  <div class="space-y-4">
    <div class="flex items-center gap-2">
      <el-button @click="$router.back()" link class="!text-[#9C9690]">返回</el-button>
      <h1 class="text-xl font-bold text-[#1C1915] font-display">{{ project.projectName || '项目详情' }}</h1>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="基本信息" name="info">
        <div class="card-section p-6">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="项目名称">{{ project.projectName }}</el-descriptions-item>
            <el-descriptions-item label="项目类型">{{ typeMap[project.projectType] }}</el-descriptions-item>
            <el-descriptions-item label="状态"><el-tag :type="statusType(project.status)" size="small">{{ statusMap[project.status] }}</el-tag></el-descriptions-item>
            <el-descriptions-item label="总预算">¥{{ Number(project.budgetTotal || 0).toLocaleString() }}</el-descriptions-item>
            <el-descriptions-item label="申报日期">{{ project.applyDate }}</el-descriptions-item>
            <el-descriptions-item label="描述" :span="2">{{ project.description }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-tab-pane>
      <el-tab-pane label="经费预算" name="budget">
        <div class="card-section p-4 text-center text-[#9C9690] py-10">
          <router-link :to="`/budget/${$route.params.id}`" class="text-[#C5A54E] hover:text-[#A88B3D] font-medium">前往预算管理</router-link>
        </div>
      </el-tab-pane>
      <el-tab-pane label="报销记录" name="expenses">
        <div class="card-section p-4 text-center text-[#9C9690] py-10">报销记录</div>
      </el-tab-pane>
      <el-tab-pane label="审批记录" name="approvals">
        <div class="card-section p-4 text-center text-[#9C9690] py-10">审批记录</div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getProjectDetail } from '@/api/project'

const route = useRoute()
const project = ref({})
const activeTab = ref('info')
const typeMap = { NATIONAL: '国家级', PROVINCIAL: '省部级', SCHOOL: '校级', HORIZONTAL: '横向' }
const statusMap = { DRAFT: '草稿', PENDING_COLLEGE: '待学院审批', PENDING_SCHOOL: '待校级审批', APPROVED: '已通过', REJECTED: '已驳回', SETTLED: '已结算', CLOSED: '已关闭' }
const statusType = (s) => ({ DRAFT:'info', PENDING_COLLEGE:'warning', PENDING_SCHOOL:'warning', APPROVED:'success', REJECTED:'danger', SETTLED:'info' }[s] || 'info')

onMounted(async () => {
  try { project.value = await getProjectDetail(route.params.id) } catch(e) {}
})
</script>
