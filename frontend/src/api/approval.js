import request from './request'

export function getPendingApprovals(params) {
  return request.get('/approvals/pending', { params })
}
export function approve(data) {
  return request.post('/approvals', data)
}
export function getApprovalHistory(params) {
  return request.get('/approvals/history', { params })
}
export function batchApprove(data) {
  return request.post('/approvals/batch', data)
}
