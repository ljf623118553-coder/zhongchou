import http from './http'

export function createOrder(data) {
  return http.post('/orders', data)
}

export function getMyOrders(params) {
  return http.get('/orders/mine', { params })
}

export function getOrderDetail(id) {
  return http.get(`/orders/${id}`)
}

export function cancelOrder(id) {
  return http.post(`/orders/${id}/cancel`)
}
