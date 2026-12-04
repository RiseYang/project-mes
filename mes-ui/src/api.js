import axios from 'axios'
import { Message } from 'element-ui'

const http = axios.create({ baseURL: '/api', timeout: 30000 })

http.interceptors.request.use(config => {
  const raw = localStorage.getItem('mes-emp')
  if (raw) {
    const emp = JSON.parse(raw)
    if (emp && emp.id) config.headers['X-Emp-Id'] = emp.id
  }
  return config
})

http.interceptors.response.use(response => {
  if (response.config.responseType === 'blob') return response.data
  const body = response.data
  if (body && typeof body.code === 'number' && body.code !== 0) {
    Message.error(body.message || '请求失败')
    return Promise.reject(new Error(body.message || '请求失败'))
  }
  return body.data
}, error => {
  const message = error.response && error.response.data && error.response.data.message
  Message.error(message || error.message || '网络错误')
  return Promise.reject(error)
})

export default http
