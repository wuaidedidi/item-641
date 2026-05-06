import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 消息去重 Set（2秒内相同消息只显示一次）
const recentMessages = new Set()

/**
 * 显示错误消息（带去重）
 */
const showError = (message) => {
  if (!message || recentMessages.has(message)) return
  recentMessages.add(message)
  setTimeout(() => recentMessages.delete(message), 2000)
  ElMessage.error({ message, grouping: true })
}

/**
 * 显示成功消息（带去重）
 */
const showSuccess = (message) => {
  if (!message || recentMessages.has(message)) return
  recentMessages.add(message)
  setTimeout(() => recentMessages.delete(message), 2000)
  ElMessage.success({ message, grouping: true })
}

const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    // 业务错误处理（HTTP 200 但 code !== 200）
    if (res.code !== 200) {
      showError(res.message || '请求失败')
      // 标记为业务错误，防止错误拦截器再次显示
      const error = new Error(res.message || '请求失败')
      error._isBusinessError = true
      return Promise.reject(error)
    }
    return res
  },
  error => {
    console.error('响应错误:', error)
    
    // 如果是业务错误，已经显示过消息，直接返回
    if (error._isBusinessError) {
      return Promise.reject(error)
    }
    
    if (error.response) {
      const { status, data } = error.response
      
      if (status === 401) {
        showError('登录已过期，请重新登录')
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        router.push('/login')
      } else if (status === 403) {
        showError('权限不足')
      } else if (data && data.message) {
        // 后端返回了具体错误消息
        showError(data.message)
      } else {
        // 根据状态码显示默认消息
        const statusMessages = {
          400: '请求参数错误',
          404: '请求的资源不存在',
          500: '服务器错误，请稍后重试',
          502: '网关错误',
          503: '服务暂时不可用'
        }
        showError(statusMessages[status] || '请求失败，请稍后重试')
      }
    } else if (error.code === 'ECONNABORTED') {
      showError('请求超时，请稍后重试')
    } else if (!navigator.onLine) {
      showError('网络错误，请检查网络连接')
    } else {
      showError('网络连接失败')
    }
    
    // 标记错误已处理
    error._isBusinessError = true
    return Promise.reject(error)
  }
)

export default request
export { showError, showSuccess }
