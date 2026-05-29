import http from './http'

export function getComments(projectId, params) {
  return http.get(`/comments/project/${projectId}`, { params })
}

export function createComment(data) {
  return http.post('/comments', data)
}

export function toggleLike(commentId) {
  return http.post(`/comments/${commentId}/like`)
}

export function deleteComment(commentId) {
  return http.delete(`/comments/${commentId}`)
}
