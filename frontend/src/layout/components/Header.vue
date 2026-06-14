<template>
  <div class="h-[56px] bg-[#FAFAF7] border-b border-[#E5E0D5] flex items-center justify-between px-6 shrink-0">
    <div class="text-sm text-[#9C9690] font-medium">{{ pageTitle }}</div>
    <div class="flex items-center gap-3">
      <span class="text-sm text-[#1C1915] font-medium">{{ userStore.userInfo.realName }}</span>
      <el-tag size="small" :type="roleTagType" class="!border-[#E5E0D5]">{{ roleLabel }}</el-tag>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()

const pageTitle = computed(() => route.meta.title || '首页')

const roleLabel = computed(() => {
  const map = { RESEARCHER: '科研人员', COLLEGE_ADMIN: '学院管理员', SCHOOL_ADMIN: '校级管理员', FINANCE: '财务人员' }
  return map[userStore.role] || userStore.role
})

const roleTagType = computed(() => {
  const map = { RESEARCHER: '', COLLEGE_ADMIN: 'warning', SCHOOL_ADMIN: 'danger', FINANCE: 'success' }
  return map[userStore.role] || 'info'
})
</script>
