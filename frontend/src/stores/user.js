import { defineStore } from 'pinia'
import { login, logout, getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    role: (state) => state.userInfo.role || '',
    isResearcher: (state) => state.userInfo.role === 'RESEARCHER',
    isCollegeAdmin: (state) => state.userInfo.role === 'COLLEGE_ADMIN',
    isSchoolAdmin: (state) => state.userInfo.role === 'SCHOOL_ADMIN',
    isFinance: (state) => state.userInfo.role === 'FINANCE',
  },
  actions: {
    async loginAction(loginForm) {
      const data = await login(loginForm)
      this.token = data.token
      this.userInfo = { userId: data.userId, username: data.username, realName: data.realName, role: data.role, department: data.department }
      localStorage.setItem('token', data.token)
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    },
    async logoutAction() {
      try { await logout() } catch (e) {}
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },
    async fetchUserInfo() {
      const data = await getUserInfo()
      this.userInfo = { userId: data.userId, username: data.username, realName: data.realName, role: data.role, department: data.department }
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    },
  },
})
