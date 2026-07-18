const AUTH_KEY = 'mes_auth_info'

function safeParse(value, fallback = {}) {
  try {
    return JSON.parse(value || '') || fallback
  } catch {
    return fallback
  }
}

function isAuthExpired(auth) {
  return auth?.tokenExpiresAt && Date.now() >= Number(auth.tokenExpiresAt)
}

function getStoredAuth() {
  const auth = safeParse(localStorage.getItem(AUTH_KEY), {})
  if (isAuthExpired(auth)) {
    clearAuth()
    return {}
  }
  return auth
}

export function setAuth(data) {
  localStorage.setItem(AUTH_KEY, JSON.stringify({ ...(data || {}), loginAt: Date.now() }))
}

export function getAuth() {
  return getStoredAuth()
}

export function clearAuth() {
  localStorage.removeItem(AUTH_KEY)
}

export function getToken() {
  return getAuth().token || ''
}

export function isLogin() {
  return Boolean(getToken())
}

export function getRole() {
  const role = Number(getAuth().role)
  return Number.isNaN(role) ? 0 : role
}

export function getDisplayName() {
  const info = getAuth()
  return info.empName || info.empNo || '空'
}

export function getDefaultPath(role = getRole()) {
  const map = { 1: '/my-work-orders', 2: '/pending-quality', 3: '/dashboard', 4: '/storage/pending-in' }
  return map[Number(role)] || '/login'
}
