import http from './request'
export const getStorageList = (params) => http.get('/storage/list', { params })
export const getStorageDetail = (id) => http.get('/storage/' + id)
export const updateStorage = (data) => http.put('/storage', data)
export const deleteStorage = (id) => http.delete('/storage/' + id)
export const storageIn = (data) => http.post('/storage/in', data)
export const getStorageSummary = (params) => http.get('/storage/summary', { params })
