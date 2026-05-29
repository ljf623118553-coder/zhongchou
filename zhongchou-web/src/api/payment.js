import http from './http'

export function createPayment(orderId) {
  return http.post(`/payments/create/${orderId}`)
}

export function mockPayConfirm(orderId) {
  return http.post(`/payments/mock/${orderId}/confirm`)
}
