import http from './request'
export const getReworkList = (params) => http.get('/rework/list', { params })
export const createRework = (data) => http.post('/rework', data)
export const finishRework = (data) => http.post('/rework/finish', data)
export const updateReworkStatus = (id, status) => http.put(`/rework/${id}/status/${status}`)
