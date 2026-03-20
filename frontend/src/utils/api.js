import axios from 'axios'
import { useUserStore } from '../stores/user'
import { showToast } from 'vant'
import router from '../router'
import { showLoginRequiredToast } from './auth'

const api = axios.create({
  baseURL: '',
  timeout: 10000
})

api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  response => {
    return response
  },
  error => {
    if (error.response) {
      if (error.response.status === 401) {
        const userStore = useUserStore()
        userStore.logout()
        showLoginRequiredToast()
        router.push('/login')
      } else if (error.response.data && error.response.data.message) {
        showToast(error.response.data.message)
      } else {
        showToast('网络错误，请稍后重试')
      }
    } else {
      showToast('网络错误，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default api
