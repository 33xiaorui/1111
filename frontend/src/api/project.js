import request from './request'

export function getProjectList(params) {
  return request.get('/projects', { params })
}
export function getMyProjects(params) {
  return request.get('/projects/my', { params })
}
export function createProject(data) {
  return request.post('/projects', data)
}
export function updateProject(id, data) {
  return request.put(`/projects/${id}`, data)
}
export function submitProject(id) {
  return request.put(`/projects/${id}/submit`)
}
export function getProjectDetail(id) {
  return request.get(`/projects/${id}`)
}
