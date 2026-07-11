import http from './request'
export const getWorkOrderList = (params) => http.get('/work-order/list', { params })
export const getWorkOrderDetail = (id) => http.get('/work-order/' + id)
export const addWorkOrder = (data) => http.post('/work-order', data)
export const updateWorkOrder = (data) => http.put('/work-order', data)
export const deleteWorkOrder = (id) => http.delete('/work-order/' + id)
export const updateWorkOrderStatus = (id, status) => http.put('/work-order/' + id + '/status/' + status)
