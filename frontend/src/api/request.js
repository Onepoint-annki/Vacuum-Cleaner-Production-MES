import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { clearAuth, getToken } from '../store/auth'

export const BASE_URL = 'http://localhost:8088'

const http = axios.create({
  baseURL: BASE_URL,
  timeout: 10000
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && Object.prototype.hasOwnProperty.call(body, 'code')) {
      if (body.code === 200) return body.data
      ElMessage.error(body.msg || '操作失败')
      return Promise.reject(body)
    }
    return body
  },
  (error) => {
    const status = error?.response?.status
    if (status === 401) {
      clearAuth()
      ElMessage.error('登录已失效，请重新登录')
      router.replace('/login')
    } else if (status === 403) {
      ElMessage.error('当前账号无权限访问该功能')
    } else {
      ElMessage.error('后端服务未启动或网络错误')
    }
    return Promise.reject(error)
  }
)

export default http
