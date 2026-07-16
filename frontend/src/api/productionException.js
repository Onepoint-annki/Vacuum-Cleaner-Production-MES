import http from './request'
export const getProductionExceptionList = (params) => http.get('/production-exception/list', { params })
export const reportProductionException = (data) => http.post('/production-exception/report', data)
export const handleProductionException = (data) => http.put('/production-exception/handle', data)
