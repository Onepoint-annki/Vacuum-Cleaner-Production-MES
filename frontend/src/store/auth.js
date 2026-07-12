import { roleMap } from '../utils/format'
const AUTH_KEY = 'mes_auth_info'
export function setAuth(data) { localStorage.setItem(AUTH_KEY, JSON.stringify(data || {})) }
export function getAuth() { try { return JSON.parse(localStorage.getItem(AUTH_KEY) || '{}') } catch { return {} } }
export function clearAuth() { localStorage.removeItem(AUTH_KEY) }
export function getToken() { return getAuth().token || '' }
export function isLogin() { return Boolean(getToken()) }
export function getRole() { const role = Number(getAuth().role); return Number.isNaN(role) ? 0 : role }
export function getDefaultPath(role = getRole()) { return ({ 1:'/my-work-orders', 2:'/pending-quality', 3:'/dashboard', 4:'/storage-in' })[Number(role)] || '/login' }
