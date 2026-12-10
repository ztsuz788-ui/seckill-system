import axios from 'axios'

// 创建 Axios 实例
const request = axios.create({
  // 本地开发使用 Vite 代理，生产环境使用 Nginx 代理
  baseURL: import.meta.env.DEV ? '/api' : '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 自动携带 JWT
    const token = localStorage.getItem('token')

    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    // 如果是 FormData，删除默认 Content-Type
    // 让浏览器自动生成 multipart/form-data 和 boundary
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type']
      delete config.headers['content-type']
    }

    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('请求失败：', error)
    return Promise.reject(error)
  }
)

export default request