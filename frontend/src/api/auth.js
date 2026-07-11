import http from './request'

export function login(data) {
  return http.post('/auth/login', data)
}

export function profileMe() {
  return http.get('/profile/me')
}
