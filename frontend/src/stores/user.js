import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const token = ref(localStorage.getItem('token') || '')
  
  const login = async (username, password) => {
    const res = await request.post('/auth/login', { username, password })
    token.value = res.data.token
    user.value = res.data.user
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify(res.data.user))
    return res
  }
  
  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
  
  const fetchUserInfo = async () => {
    const res = await request.get('/users/me')
    user.value = res.data
    localStorage.setItem('user', JSON.stringify(res.data))
    return res.data
  }
  
  const updateProfile = async (data) => {
    const res = await request.put('/users/me', data)
    user.value = res.data
    localStorage.setItem('user', JSON.stringify(res.data))
    return res.data
  }
  
  const changePassword = async (oldPassword, newPassword) => {
    await request.put('/users/me/password', { oldPassword, newPassword })
  }
  
  return {
    user,
    token,
    login,
    logout,
    fetchUserInfo,
    updateProfile,
    changePassword
  }
})
