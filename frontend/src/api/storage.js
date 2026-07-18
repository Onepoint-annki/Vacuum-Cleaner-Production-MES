import http from './request'
export const getStorageList = (params) => http.get('/storage/list', { params })
export const getStorageDetail = (id) => http.get('/storage/' + id)
export const updateStorage = (data) => http.put('/storage', data)
export const deleteStorage = (id) => http.delete('/storage/' + id)
export const storageIn = (data) => http.post('/storage/in', data)
export const getPendingStorageIn = (params) => http.get('/storage/pending-in/products', { params })
export const getStorageSummary = (params) => http.get('/storage/summary', { params })

export const storageOut = (data) => http.post('/storage/out', data)
export const getStorageOutList = (params) => http.get('/storage/out-list', { params })
export const getAvailableStorageOut = (params) => http.get('/storage/available-out', { params })
export const getInventoryMovements = (params) => http.get('/storage/movements', { params })
export const getStockBalance = (params) => http.get('/storage/balance', { params })
