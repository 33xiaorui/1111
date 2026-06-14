import request from './request'

export function getBudgetItems(projectId) {
  return request.get(`/budget/${projectId}`)
}
export function addBudgetItem(projectId, data) {
  return request.post(`/budget/${projectId}/items`, data)
}
export function updateBudgetItem(id, data) {
  return request.put(`/budget/items/${id}`, data)
}
export function deleteBudgetItem(id, projectId) {
  return request.delete(`/budget/items/${id}`, { params: { projectId } })
}
export function getBudgetSummary(projectId) {
  return request.get(`/budget/${projectId}/summary`)
}
