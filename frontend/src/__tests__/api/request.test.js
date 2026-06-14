import { vi, describe, it, expect, beforeEach } from 'vitest'

const mockRouterPush = vi.fn()
vi.mock('@/router', () => ({
  default: { push: mockRouterPush },
}))

const mockElMessage = vi.fn()
vi.mock('element-plus', () => ({
  ElMessage: { error: mockElMessage },
}))

describe('Axios request interceptor', () => {
  let request

  beforeEach(async () => {
    localStorage.clear()
    mockRouterPush.mockClear()
    mockElMessage.mockClear()
    const mod = await import('@/api/request')
    request = mod.default
  })

  it('injects Bearer token from localStorage', async () => {
    localStorage.setItem('token', 'test-token')
    const config = { headers: {} }
    const result = await request.interceptors.request.handlers[0].fulfilled(config)
    expect(result.headers.Authorization).toBe('Bearer test-token')
  })

  it('does not inject token when localStorage is empty', async () => {
    const config = { headers: {} }
    const result = await request.interceptors.request.handlers[0].fulfilled(config)
    expect(result.headers.Authorization).toBeUndefined()
  })
})
