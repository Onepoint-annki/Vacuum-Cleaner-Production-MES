import http from './request'
export const getEmployeeList = (params) => http.get('/employee/list', { params })
export const getEmployeeDetail = (id) => http.get('/employee/' + id)
export const addEmployee = (data) => http.post('/employee', data)
export const updateEmployee = (data) => http.put('/employee', data)
export const deleteEmployee = (id) => http.delete('/employee/' + id)
export const updateEmployeeStatus = (id, status) => http.put('/employee/' + id + '/status/' + status)
