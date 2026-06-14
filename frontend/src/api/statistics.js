import request from './request'

export function getProjectStatistics() {
  return request.get('/statistics/project')
}
export function getExpenseStatistics() {
  return request.get('/statistics/expense')
}
export function getFinanceSummary() {
  return request.get('/statistics/finance')
}
export function getMonthlyTrend() {
  return request.get('/statistics/monthly')
}
export function getRecentActivities() {
  return request.get('/statistics/recent')
}
export function getProjectBudgetUsage(projectId) {
  return request.get(`/statistics/project/${projectId}/budget-usage`)
}
export function getDashboardSummary() {
  return request.get('/dashboard/summary')
}
