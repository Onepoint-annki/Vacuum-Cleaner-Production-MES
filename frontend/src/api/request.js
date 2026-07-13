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

function extractMessage(payload, fallback) {
  if (!payload) return fallback
  if (typeof payload.data === 'string') return payload.data
  if (typeof payload.msg === 'string' && payload.msg) return payload.msg
  if (typeof payload.message === 'string' && payload.message) return payload.message
  return fallback
}

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && Object.prototype.hasOwnProperty.call(body, 'code')) {
      if (body.code === 200) return body.data
      const msg = extractMessage(body, '操作失败，请检查输入内容')
      ElMessage.error(msg)
      return Promise.reject({ ...body, message: msg })
    }
    return body
  },
  (error) => {
    const status = error?.response?.status
    const body = error?.response?.data
    if (status === 401) {
      clearAuth(); ElMessage.error(extractMessage(body, '登录已失效，请重新登录')); router.replace('/login')
    } else if (status === 403) {
      ElMessage.error(extractMessage(body, '当前账号无权限访问该功能'))
    } else {
      ElMessage.error(extractMessage(body, '后端服务未启动或网络错误'))
    }
    return Promise.reject(error)
  }
)
export default http
