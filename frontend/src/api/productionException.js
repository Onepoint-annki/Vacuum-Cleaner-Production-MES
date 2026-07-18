import http from './request'
export const getProductionExceptionList = (params) => http.get('/production-exception/list', { params })
export const reportProductionException = (data) => http.post('/production-exception/report', data)
export const handleProductionException = (data) => http.put('/production-exception/handle', data)
export const getReportWorkOrders = () => http.get('/production-exception/report-work-orders')
export const getProductSnOptions = (workOrderId) => http.get('/production-exception/product-sn-options', { params: { workOrderId } })
export const getProductionExceptionDetail = (id) => http.get('/production-exception/' + id)
export const updateProductionException = (data) => http.put('/production-exception', data)
export const deleteProductionException = (id) => http.delete('/production-exception/' + id)
