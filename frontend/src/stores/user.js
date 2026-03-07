import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../utils/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  
  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }
  
  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }
  
  async function login(phone, password) {
    const res = await api.post('/api/user/login', { phone, password })
    if (res.data.code === 200) {
      setToken(res.data.data.token)
      setUserInfo(res.data.data.user)
    }
    return res.data
  }
  
  async function register(data) {
    const res = await api.post('/api/user/register', data)
    if (res.data.code === 200) {
      setToken(res.data.data.token)
      setUserInfo(res.data.data.user)
    }
    return res.data
  }
  
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  async function fetchCurrentUser() {
    if (!token.value) return
    try {
      const res = await api.get('/api/user/current')
      if (res.data.code === 200) {
        setUserInfo(res.data.data)
      }
    } catch (e) {
      logout()
    }
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    setToken,
    setUserInfo,
    login,
    register,
    logout,
    fetchCurrentUser
  }
})
