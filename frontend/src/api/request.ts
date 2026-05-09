// Axios请求封装
import axios from 'axios'
import type { ApiResponse } from '@/types'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器：添加JWT令牌
request.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理响应和错误
request.interceptors.response.use(
  (response) => {
    // blob类型响应（文件下载）直接返回，不做JSON解析
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data as ApiResponse<any>
    if (res.code !== 200) {
      window.$message?.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    }
    return res.data
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message

    // 401未授权，跳转登录
    if (status === 401) {
      const authStore = useAuthStore()
      authStore.logout()
      router.push('/login')
      window.$message?.error(message || '登录已过期，请重新登录')
    }
    // 403权限不足
    else if (status === 403) {
      window.$message?.error(message || '您没有权限执行此操作')
    }
    // 其他错误
    else {
      window.$message?.error(message || '网络错误')
    }
    return Promise.reject(error)
  }
)

export default request
