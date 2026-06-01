import http from './http'

export function getOverview() {
  return http.get('/admin/dashboard/overview')
}

export function getUsers(params) {
  return http.get('/admin/users', { params })
}

export function updateUserStatus(id, status) {
  return http.put(`/admin/users/${id}/status`, null, { params: { status } })
}

export function getPendingProjects(params) {
  return http.get('/admin/projects/pending', { params })
}

export function auditProject(id, data) {
  return http.post(`/admin/projects/${id}/audit`, data)
}

export function getAllOrders(params) {
  return http.get('/admin/orders', { params })
}

export function getAllProjects(params) {
  return http.get('/admin/projects', { params })
}

export function getAdminProjectDetail(id) {
  return http.get(`/admin/projects/${id}`)
}

export function updateProject(id, data) {
  return http.put(`/admin/projects/${id}`, data)
}

export function deleteProject(id) {
  return http.delete(`/admin/projects/${id}`)
}

export function updateUserInfo(id, data) {
  return http.put(`/admin/users/${id}`, data)
}

export function resetUserPassword(id) {
  return http.put(`/admin/users/${id}/reset-password`)
}
