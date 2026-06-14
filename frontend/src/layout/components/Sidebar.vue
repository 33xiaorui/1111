<template>
  <div class="w-[220px] bg-[#1C1915] h-full flex flex-col shrink-0 overflow-y-auto">
    <div class="h-[56px] flex items-center px-5 border-b border-white/[0.08] shrink-0">
      <span class="text-[#C5A54E] text-lg font-bold tracking-wide font-display">科研经费</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      background-color="#1C1915"
      text-color="#9C9690"
      active-text-color="#C5A54E"
      class="border-none flex-1 !py-2"
      router
    >
      <template v-for="item in filteredMenus" :key="item.path">
        <el-menu-item :index="item.path" class="!my-0.5 !mx-2 !rounded-lg !border-l-[3px] !border-l-transparent [&.is-active]:!border-l-[#C5A54E] [&.is-active]:!bg-white/[0.06] [&.is-active]:!text-[#C5A54E] hover:!bg-white/[0.04] hover:!text-[#B8A468]">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </template>
    </el-menu>
    <div class="p-3 border-t border-white/[0.08] shrink-0">
      <el-button link class="text-[#9C9690] w-full hover:!text-[#C5A54E]" @click="handleLogout">
        <el-icon><SwitchButton /></el-icon>
        退出登录
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { SwitchButton } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const allMenus = [
  { path: '/dashboard', label: '首页', icon: 'Odometer', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'FINANCE'] },
  { path: '/projects', label: '项目管理', icon: 'Document', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN'] },
  { path: '/approval/college', label: '学院审批', icon: 'CircleCheck', roles: ['COLLEGE_ADMIN'] },
  { path: '/approval/school', label: '校级审批', icon: 'Select', roles: ['SCHOOL_ADMIN'] },
  { path: '/approvals/history', label: '审批历史', icon: 'Clock', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN'] },
  { path: '/expenses', label: '报销管理', icon: 'Tickets', roles: ['RESEARCHER'] },
  { path: '/expenses/college-audit', label: '报销审核', icon: 'Tickets', roles: ['COLLEGE_ADMIN'] },
  { path: '/expenses/audit', label: '报销审核', icon: 'Tickets', roles: ['FINANCE'] },
  { path: '/expenses/history', label: '报销记录', icon: 'Document', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'FINANCE'] },
  { path: '/expenses/analysis', label: '经费分析', icon: 'Coin', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'FINANCE'] },
  { path: '/finance/overview', label: '经费总览', icon: 'DataAnalysis', roles: ['COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'FINANCE'] },
  { path: '/finance/report', label: '经费报表', icon: 'DataAnalysis', roles: ['FINANCE'] },
  { path: '/settlements', label: '经费结算', icon: 'Coin', roles: ['FINANCE'] },
  { path: '/profile', label: '个人中心', icon: 'User', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'FINANCE'] },
]

const filteredMenus = computed(() => {
  return allMenus.filter(m => m.roles.includes(userStore.role))
})

const handleLogout = async () => {
  await userStore.logoutAction()
  router.push('/login')
}
</script>
