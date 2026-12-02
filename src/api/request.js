import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * axios 统一封装。
 * <p>
 * 两个拦截器解决了三件事：
 * 1) 请求拦截：自动带上 JWT，业务代码里不用每次手写请求头；
 * 2) 响应拦截：把 { code, message, data } 这层壳拆掉，业务代码直接拿 data；
 * 3) 401 统一跳登录，避免每个页面各写一遍。
 *
 * 注意：这里刻意不 import router 和 store，否则会形成
 * request -> router -> store -> request 的循环依赖。
 */
const service = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

service.interceptors.request.use((config) => {
  const token = localStorage.getItem('lab_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let redirecting = false

function handleUnauthorized(message) {
  localStorage.removeItem('lab_token')
  localStorage.removeItem('lab_user')
  if (redirecting) {
    return
  }
  redirecting = true
  ElMessage.warning(message || '登录已过期，请重新登录')
  const redirect = encodeURIComponent(window.location.pathname + window.location.search)
  window.location.href = `/login?redirect=${redirect}`
}

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res
    }
    if (res.code === 401) {
      handleUnauthorized(res.message)
      return Promise.reject(new Error(res.message))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    const message =
      error.response?.data?.message ||
      (error.code === 'ECONNABORTED' ? '请求超时，请检查后端是否启动' : error.message) ||
      '网络异常'
    ElMessage.error(message)
    return Promise.reject(error)
  },
)

export default service
