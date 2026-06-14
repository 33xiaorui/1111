import { createRouter, createWebHistory } from 'vue-router'
import { getUserInfo } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/login', name: 'Login', component: () => import('@/views/Login.vue'), meta: { title: '登录' } },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '首页' } },
      { path: 'projects', name: 'Projects', component: () => import('@/views/project/ProjectList.vue'), meta: { title: '项目管理' } },
      { path: 'projects/:id', name: 'ProjectDetail', component: () => import('@/views/project/ProjectDetail.vue'), meta: { title: '项目详情' } },
      { path: 'approval/college', name: 'CollegeApproval', component: () => import('@/views/approval/CollegeApproval.vue'), meta: { title: '学院审批', roles: ['COLLEGE_ADMIN'] } },
      { path: 'approval/school', name: 'SchoolApproval', component: () => import('@/views/approval/SchoolApproval.vue'), meta: { title: '校级审批', roles: ['SCHOOL_ADMIN'] } },
      { path: 'budget/:projectId', name: 'BudgetManage', component: () => import('@/views/budget/BudgetManage.vue'), meta: { title: '经费预算', roles: ['RESEARCHER'] } },
      { path: 'expenses', name: 'ExpenseList', component: () => import('@/views/expense/ExpenseList.vue'), meta: { title: '报销管理' } },
      { path: 'expenses/apply', name: 'ExpenseApply', component: () => import('@/views/expense/ExpenseApply.vue'), meta: { title: '报销申请', roles: ['RESEARCHER'] } },
      { path: 'expenses/audit', name: 'ExpenseAudit', component: () => import('@/views/expense/ExpenseAudit.vue'), meta: { title: '报销审核', roles: ['FINANCE'] } },
      { path: 'expenses/college-audit', name: 'CollegeExpenseAudit', component: () => import('@/views/expense/CollegeExpenseAudit.vue'), meta: { title: '报销审核', roles: ['COLLEGE_ADMIN'] } },
      { path: 'settlements', name: 'Settlements', component: () => import('@/views/settlement/SettlementList.vue'), meta: { title: '经费结算', roles: ['FINANCE'] } },
      { path: 'approvals/history', name: 'ApprovalHistory', component: () => import('@/views/approval/ApprovalHistory.vue'), meta: { title: '审批历史', roles: ['COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'RESEARCHER'] } },
      { path: 'expenses/history', name: 'ExpenseHistory', component: () => import('@/views/expense/ExpenseHistory.vue'), meta: { title: '报销记录', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'FINANCE'] } },
      { path: 'expenses/analysis', name: 'ExpenseAnalysis', component: () => import('@/views/expense/ExpenseAnalysis.vue'), meta: { title: '经费分析', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'FINANCE'] } },
      { path: 'finance/overview', name: 'FinanceOverview', component: () => import('@/views/finance/FinanceOverview.vue'), meta: { title: '经费总览', roles: ['COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'FINANCE'] } },
      { path: 'finance/report', name: 'FinanceReport', component: () => import('@/views/finance/FinanceReport.vue'), meta: { title: '经费报表', roles: ['FINANCE'] } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/profile/Profile.vue'), meta: { title: '个人中心' } },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    if (token) {
      try {
        const res = await fetch('/api/auth/info', { headers: { Authorization: `Bearer ${token}` } })
        if (res.ok) return next('/dashboard')
      } catch (e) {}
      localStorage.removeItem('token')
    }
    return next()
  }
  if (!token) return next('/login')
  try {
    const res = await fetch('/api/auth/info', { headers: { Authorization: `Bearer ${token}` } })
    if (!res.ok) { localStorage.removeItem('token'); return next('/login') }
    const resData = await res.json()
    const userData = resData?.data
    if (userData) {
      const userStore = useUserStore()
      userStore.userInfo = {
        userId: userData.userId,
        username: userData.username,
        realName: userData.realName,
        role: userData.role,
        department: userData.department,
      }
      localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
    }
    if (to.meta.roles) {
      const role = userData?.role || ''
      if (!to.meta.roles.includes(role)) return next('/dashboard')
    }
    return next()
  } catch (e) {}
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  next('/login')
})

export default router
