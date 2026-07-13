const AUTH_KEY = 'mes_auth_info'
const REMEMBER_EMP_NO_KEY = 'mes_remember_emp_no'

function safeParse(value, fallback = {}) {
  try { return JSON.parse(value || '') || fallback } catch { return fallback }
}

function getStorage(remember = false) {
  return remember ? localStorage : sessionStorage
}

function isAuthExpired(auth) {
  return auth?.tokenExpiresAt && Date.now() >= Number(auth.tokenExpiresAt)
}

function getStoredAuth() {
  const auth = safeParse(sessionStorage.getItem(AUTH_KEY), null) || safeParse(localStorage.getItem(AUTH_KEY), {})
  if (isAuthExpired(auth)) {
    clearAuth()
    return {}
  }
  return auth
}

export function setAuth(data, remember = false) {
  const storage = getStorage(remember)
  const otherStorage = remember ? sessionStorage : localStorage
  const auth = { ...(data || {}), remember: Boolean(remember), loginAt: Date.now() }
  storage.setItem(AUTH_KEY, JSON.stringify(auth))
  otherStorage.removeItem(AUTH_KEY)
}

export function getAuth() { return getStoredAuth() }
export function clearAuth() { sessionStorage.removeItem(AUTH_KEY); localStorage.removeItem(AUTH_KEY) }
export function getToken() { return getAuth().token || '' }
export function isLogin() { return Boolean(getToken()) }
export function getRole() { const role = Number(getAuth().role); return Number.isNaN(role) ? 0 : role }
export function getDisplayName() { const info = getAuth(); return info.empName || info.empNo || '?' }

export function saveRememberedEmpNo(empNo) {
  localStorage.setItem(REMEMBER_EMP_NO_KEY, String(empNo || '').trim())
}
export function getRememberedEmpNo() { return localStorage.getItem(REMEMBER_EMP_NO_KEY) || '' }
export function clearRememberedEmpNo() { localStorage.removeItem(REMEMBER_EMP_NO_KEY) }

export function getDefaultPath(role = getRole()) {
  const map = { 1: '/my-work-orders', 2: '/pending-quality', 3: '/dashboard', 4: '/storage-in' }
  return map[Number(role)] || '/login'
}
