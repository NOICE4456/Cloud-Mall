import axios from "axios";
import router from "@/router/index.js";
import { ElMessage } from 'element-plus'
import { clearAuth, getAccessToken, refreshAccessToken } from '@/utils/auth.js'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  withCredentials: true
})

request.interceptors.request.use((config) => {
    const token = getAccessToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
})

/**
 * 401 统一处理：刷新 token 后重放原请求。
 *
 * 注意：后端认证失败时返回的是 HTTP 200 + body.code = 401，
 * 而不是 HTTP 401。因此 axios 会走「成功分支」，
 * 所以两处都必须调用本函数，否则 token 过期后永远不会触发刷新。
 */
const handleUnauthorized = async (config) => {
  const originalRequest = config

  // 刷新接口自身 401、登录接口 401，或已经重试过 —— 直接登出，避免死循环
  if (!originalRequest
    || originalRequest.__isRetryRequest
    || originalRequest.url?.includes('/customer/auth/refresh')
    || originalRequest.url?.includes('/customer/auth/login/username')) {
    clearAuth()
    router.push('/login')
    ElMessage.error('登录已过期，请重新登录')
    return Promise.reject(new Error('登录已过期，请重新登录'))
  }

  try {
    originalRequest.__isRetryRequest = true
    const token = await refreshAccessToken()
    originalRequest.headers = originalRequest.headers || {}
    originalRequest.headers.Authorization = `Bearer ${token}`
    return request(originalRequest)
  } catch (refreshError) {
    clearAuth()
    router.push('/login')
    ElMessage.error('登录已过期，请重新登录')
    return Promise.reject(refreshError)
  }
}

request.interceptors.response.use((response) => {
    const { data, code, message } = response.data

    // HTTP 200 但业务码为 401：刷新 token 并重试
    if (code === 401) {
      return handleUnauthorized(response.config)
    }

    // 返回统一格式的响应数据
    return {
      success: code === 200,
      data: data,
      code: code,
      message: message
    }
}, async (error) => {
    const responseCode = error.response?.data?.code
    const responseStatus = error.response?.status

    // HTTP 401 或响应体 code 401：同样走刷新重试
    if (responseCode === 401 || responseStatus === 401) {
      return handleUnauthorized(error.config)
    }

    return Promise.reject(error)
})

export default request
