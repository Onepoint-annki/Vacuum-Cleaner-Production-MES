import http from './request'
export const getProcessList = (params) => http.get('/process/list', { params })
export const getProcessDetail = (id) => http.get('/process/' + id)
export const addProcess = (data) => http.post('/process', data)
export const updateProcess = (data) => http.put('/process', data)
export const deleteProcess = (id) => http.delete('/process/' + id)

export const updateProcessStatus = (id, status) => http.put('/process/' + id + '/status/' + status)
