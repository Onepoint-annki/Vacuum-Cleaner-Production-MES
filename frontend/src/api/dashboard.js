import http from './request'
export const getDashboardSummary = () => http.get('/dashboard/summary')

export const getDashboardDetail = (params) => http.get('/dashboard/detail', { params })
