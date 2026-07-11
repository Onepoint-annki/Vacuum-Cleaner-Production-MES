import http from './request'
export const getEquipmentList = (params) => http.get('/equipment/list', { params })
export const getEquipmentDetail = (id) => http.get('/equipment/' + id)
export const addEquipment = (data) => http.post('/equipment', data)
export const updateEquipment = (data) => http.put('/equipment', data)
export const deleteEquipment = (id) => http.delete('/equipment/' + id)
export const updateEquipmentStatus = (id, status) => http.put('/equipment/' + id + '/status/' + status)
