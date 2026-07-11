const AUTH_KEY = 'mes_auth_info'

export function setAuth(data) {
  localStorage.setItem(AUTH_KEY, JSON.stringify(data || {}))
}

export function getAuth() {
  try {
    return JSON.parse(localStorage.getItem(AUTH_KEY) || '{}')
  } catch (e) {
    return {}
  }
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

export function getUserName() {
  const info = getAuth()
  return info.empName || info.username || '-'
}

export function getDefaultPath(role = getRole()) {
  const map = {
    1: '/my-work-orders',
    2: '/pending-quality',
    3: '/dashboard',
    4: '/storage-in'
  }
  return map[Number(role)] || '/login'
}
