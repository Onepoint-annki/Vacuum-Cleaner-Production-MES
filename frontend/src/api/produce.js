import http from './request'
export const getProduceRecords = (params) => http.get('/produce/records', { params })
export const getProduceRecordDetail = (id) => http.get('/produce/records/' + id)
export const updateProduceRecord = (data) => http.put('/produce/records', data)
export const deleteProduceRecord = (id) => http.delete('/produce/records/' + id)
export const getPendingQuality = (params) => http.get('/produce/pending-quality', { params })
export const startProduce = (data) => http.post('/produce/start', data)
export const finishProduce = (data) => http.post('/produce/finish', data)
