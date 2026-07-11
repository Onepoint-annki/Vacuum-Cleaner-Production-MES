import http from './request'
export const getDashboardSummary = () => http.get('/dashboard/summary')
