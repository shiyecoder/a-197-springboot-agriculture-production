/**
 * Axios 请求封装
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 请求拦截：附加 token
request.interceptors.request.use(config => {
  const us = useUserStore()
  if (us.token) config.headers.Authorization = `Bearer ${us.token}`
  return config
})

// 响应拦截
request.interceptors.response.use(
  resp => {
    const data = resp.data
    if (data && typeof data === 'object' && 'code' in data) {
      if (data.code === 200) return data
      if (data.code === 401) {
        ElMessage.error(data.msg || '登录已过期')
        const us = useUserStore()
        us.clear()
        router.push('/login')
        return Promise.reject(data)
      }
      ElMessage.error(data.msg || '请求失败')
      return Promise.reject(data)
    }
    return data
  },
  err => {
    if (err.response?.status === 401) {
      ElMessage.error('登录已过期')
      const us = useUserStore()
      us.clear()
      router.push('/login')
    } else {
      ElMessage.error(err.response?.data?.msg || err.message || '网络异常')
    }
    return Promise.reject(err)
  }
)

export default request
