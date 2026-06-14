import request from './request'

export function getExpenseList(params) {
  return request.get('/expenses', { params })
}
export function getPendingCollegeExpenses(params) {
  return request.get('/expenses/pending-college', { params })
}
export function getPendingFinanceExpenses(params) {
  return request.get('/expenses/pending-finance', { params })
}
export function submitExpenseClaim(data) {
  return request.post('/expenses', data)
}
export function collegeAuditExpense(id, data) {
  return request.post(`/expenses/${id}/college-audit`, data)
}
export function financeAuditExpense(id, data) {
  return request.post(`/expenses/${id}/finance-audit`, data)
}
export function withdrawExpense(id) {
  return request.post(`/expenses/${id}/withdraw`)
}
export function updateExpense(id, data) {
  return request.put(`/expenses/${id}`, data)
}
export function resubmitExpense(id) {
  return request.post(`/expenses/${id}/resubmit`)
}
export function payExpense(id) {
  return request.post(`/expenses/${id}/pay`)
}
export function getExpenseHistory(params) {
  return request.get('/expenses/history', { params })
}
export function getExpenseDetail(id) {
  return request.get(`/expenses/${id}`)
}
export function uploadFile(formData) {
  return request.post('/files/upload', formData)
}
