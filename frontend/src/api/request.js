import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { clearAuth, getToken } from '../store/auth'

export const BASE_URL = 'http://localhost:8088'

const http = axios.create({ baseURL: BASE_URL, timeout: 10000 })

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) config.headers.Authorization = 'Bearer ' + token
  return config
})

function pickMessage(body, fallback = '????') {
  if (!body) return fallback
  if (typeof body.data === 'string' && body.data) return body.data
  if (typeof body.msg === 'string' && body.msg) return body.msg
  if (typeof body.message === 'string' && body.message) return body.message
  return fallback
}

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && Object.prototype.hasOwnProperty.call(body, 'code')) {
      if (body.code === 200) return body.data
      const msg = pickMessage(body)
      ElMessage.error(msg)
      return Promise.reject(new Error(msg))
    }
    return body
  },
  (error) => {
    const status = error?.response?.status
    const body = error?.response?.data
    if (status === 401) {
      clearAuth(); ElMessage.error(pickMessage(body, '???????????')); router.replace('/login')
    } else if (status === 403) {
      ElMessage.error(pickMessage(body, '????????????'))
    } else {
      ElMessage.error(pickMessage(body, '????????????'))
    }
    return Promise.reject(error)
  }
)
export default http
