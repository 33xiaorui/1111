<template>
  <div class="space-y-5">
    <div class="flex items-center gap-3">
      <div class="page-title-bar"></div>
      <h1 class="page-title">个人中心</h1>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <div class="card-section p-6">
        <h2 class="text-lg font-semibold text-[#1C1915] mb-4 font-display">基本信息</h2>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户名">{{ userStore.userInfo.username }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ userStore.userInfo.realName }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ roleMap[userStore.userInfo.role] }}</el-descriptions-item>
          <el-descriptions-item label="部门">{{ userStore.userInfo.department }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="card-section p-6">
        <h2 class="text-lg font-semibold text-[#1C1915] mb-4 font-display">修改密码</h2>
        <el-form :model="pwdForm" label-width="80px" style="max-width: 400px">
          <el-form-item label="原密码">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="pwdForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="确认密码">
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary"  @click="handleChangePwd" :loading="pwdLoading">修改密码</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { updatePassword } from '@/api/auth'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const roleMap = { RESEARCHER: '科研人员', COLLEGE_ADMIN: '学院管理员', SCHOOL_ADMIN: '校级管理员', FINANCE: '财务人员' }

const handleChangePwd = async () => {
  if (!pwdForm.oldPassword) { ElMessage.warning('请输入原密码'); return }
  if (!pwdForm.newPassword) { ElMessage.warning('请输入新密码'); return }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) { ElMessage.warning('两次密码不一致'); return }
  pwdLoading.value = true
  try {
    await updatePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功')
    Object.assign(pwdForm, { oldPassword: '', newPassword: '', confirmPassword: '' })
  } catch (e) {} finally { pwdLoading.value = false }
}
</script>
