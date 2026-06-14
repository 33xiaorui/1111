import { setActivePinia, createPinia } from 'pinia'
import { useUserStore } from '@/stores/user'
import { login, logout, getUserInfo } from '@/api/auth'
import { vi, describe, it, expect, beforeEach } from 'vitest'

vi.mock('@/api/auth', () => ({
  login: vi.fn(),
  logout: vi.fn(),
  getUserInfo: vi.fn(),
}))

describe('userStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  it('initial state has no token and empty userInfo', () => {
    const store = useUserStore()
    expect(store.token).toBe('')
    expect(store.userInfo).toEqual({})
    expect(store.isLoggedIn).toBe(false)
  })

  it('restores token and userInfo from localStorage', () => {
    localStorage.setItem('token', 'saved-token')
    localStorage.setItem('userInfo', JSON.stringify({
      userId: 1, username: 'researcher1', role: 'RESEARCHER',
    }))
    const store = useUserStore()
    expect(store.token).toBe('saved-token')
    expect(store.isLoggedIn).toBe(true)
    expect(store.role).toBe('RESEARCHER')
    expect(store.isResearcher).toBe(true)
    expect(store.isCollegeAdmin).toBe(false)
  })

  it('loginAction sets token and userInfo', async () => {
    login.mockResolvedValue({
      token: 'new-token',
      userId: 2,
      username: 'college_admin',
      realName: '李四',
      role: 'COLLEGE_ADMIN',
      department: '计算机学院',
    })

    const store = useUserStore()
    await store.loginAction({ username: 'college_admin', password: '123456' })

    expect(store.token).toBe('new-token')
    expect(store.userInfo.role).toBe('COLLEGE_ADMIN')
    expect(store.isCollegeAdmin).toBe(true)
    expect(store.isLoggedIn).toBe(true)
    expect(localStorage.getItem('token')).toBe('new-token')
  })

  it('logoutAction clears state and localStorage', async () => {
    localStorage.setItem('token', 'some-token')
    localStorage.setItem('userInfo', JSON.stringify({ userId: 1, role: 'RESEARCHER' }))
    const store = useUserStore()

    await store.logoutAction()

    expect(store.token).toBe('')
    expect(store.userInfo).toEqual({})
    expect(store.isLoggedIn).toBe(false)
    expect(localStorage.getItem('token')).toBeNull()
    expect(localStorage.getItem('userInfo')).toBeNull()
  })

  it('fetchUserInfo updates userInfo', async () => {
    getUserInfo.mockResolvedValue({
      userId: 1,
      username: 'researcher1',
      realName: '张三',
      role: 'RESEARCHER',
      department: '计算机学院',
    })

    const store = useUserStore()
    await store.fetchUserInfo()

    expect(store.userInfo.realName).toBe('张三')
    expect(store.role).toBe('RESEARCHER')
  })

  it('getters correctly identify roles', () => {
    const store = useUserStore()
    const roles = ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'FINANCE']
    const getters = ['isResearcher', 'isCollegeAdmin', 'isSchoolAdmin', 'isFinance']

    roles.forEach((role, i) => {
      store.userInfo = { role }
      getters.forEach((g, j) => {
        expect(store[g]).toBe(i === j)
      })
    })
  })
})
