import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const storedUser = localStorage.getItem('userInfo')
  let parsedUser = null
  if (storedUser) {
    try {
      parsedUser = JSON.parse(storedUser)
    } catch (error) {
      console.warn('Failed to parse user info from storage', error)
      localStorage.removeItem('userInfo')
    }
  }
  const userInfo = ref(parsedUser)

  const isLoggedIn = ref(!!token.value)
  const isAdmin = ref(userInfo.value?.role === 'ADMIN')

  const login = async (usernameOrEmail, password, options = {}) => {
    try {
      const response = await api.post('/auth/login', {
        usernameOrEmail,
        password
      })
      
      if (response.data.code === 200) {
        token.value = response.data.data.token
        userInfo.value = response.data.data
        localStorage.setItem('token', token.value)
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
        isLoggedIn.value = true
        isAdmin.value = userInfo.value?.role === 'ADMIN'
        localStorage.setItem('isAdmin', isAdmin.value ? 'true' : 'false')

        if (options.requireAdmin && !isAdmin.value) {
          logout()
          return { success: false, message: '该账号不是管理员' }
        }

        return { success: true, data: response.data.data }
      } else {
        return { success: false, message: response.data.message }
      }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '登录失败' }
    }
  }

  const register = async (userData) => {
    try {
      const response = await api.post('/auth/register', userData)
      
      if (response.data.code === 200) {
        return { success: true, data: response.data.data }
      } else {
        return { success: false, message: response.data.message }
      }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '注册失败' }
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    isLoggedIn.value = false
    isAdmin.value = false
    localStorage.removeItem('isAdmin')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    login,
    register,
    logout
  }
})

