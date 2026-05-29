import http from './http'

export function listProjects(params) {
  return http.get('/projects', { params })
}

export function getProject(id) {
  return http.get(`/projects/${id}`)
}

export function createProject(data) {
  return http.post('/projects', data)
}

export function getMyProjects(params) {
  return http.get('/projects/mine', { params })
}

export function getMyProjectDetail(id) {
  return http.get(`/projects/${id}/detail`)
}

export function updateMyProject(id, data) {
  return http.put(`/projects/${id}`, data)
}

export function copyProject(id) {
  return http.post(`/projects/${id}/copy`)
}

export function submitProject(id) {
  return http.post(`/projects/${id}/submit`)
}

export function withdrawProject(id) {
  return http.post(`/projects/${id}/withdraw`)
}

export function deleteProject(id) {
  return http.delete(`/projects/${id}`)
}
