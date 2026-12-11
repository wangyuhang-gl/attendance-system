import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/stores/user'

// axios 实例：baseURL 相对路径，由 vite.config.js 的 proxy 转发到后端
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截：自动加 Authorization
request.interceptors.request.use(config => {
  const token = useUserStore().token
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截：统一处理错误
request.interceptors.response.use(
  resp => {
    const data = resp.data
    // 后端统一返回 { code, message, data }
    if (data.code === 200) {
      return data.data
    }
    // 业务错误
    ElMessage.error(data.message || '请求失败')
    if (data.code === 401) {
      useUserStore().logout()
      router.push('/login')
    }
    return Promise.reject(data)
  },
  err => {
    if (err.response?.status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      useUserStore().logout()
      router.push('/login')
    } else {
      ElMessage.error(err.message || '网络错误')
    }
    return Promise.reject(err)
  }
)

export default request
