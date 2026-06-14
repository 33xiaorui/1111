import request from './request'

export function getSettlementList(params) {
  return request.get('/settlements', { params })
}
export function settleProject(projectId) {
  return request.post(`/settlements/${projectId}`)
}
