import http from './request'
export const getQualityList = (params) => http.get('/quality/list', { params })
export const getQualityDetail = (id) => http.get('/quality/' + id)
export const updateQuality = (data) => http.put('/quality', data)
export const deleteQuality = (id) => http.delete('/quality/' + id)
export const checkQuality = (data) => http.post('/quality/check', data)
export const getQualityStatistics = (params) => http.get('/quality/statistics', { params })
export const getPendingRecheck = (params) => http.get('/quality/recheck/pending', { params })
export const recheckQuality = (data) => http.post('/quality/recheck', data)
