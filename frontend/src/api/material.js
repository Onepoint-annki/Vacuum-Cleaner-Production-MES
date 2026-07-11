import http from './request'
export const getMaterialList = (params) => http.get('/material/list', { params })
export const getMaterialDetail = (id) => http.get('/material/' + id)
export const addMaterial = (data) => http.post('/material', data)
export const updateMaterial = (data) => http.put('/material', data)
export const deleteMaterial = (id) => http.delete('/material/' + id)
