import { defineStore } from 'pinia'
import { login as loginApi, getCurrentUser } from '@/api/auth'

const TOKEN_KEY = 'attendance_token'
const USER_KEY = 'attendance_user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  }),
  getters: {
    isLoggedIn: (s) => !!s.token,
    isAdmin: (s) => s.user?.role === 'ADMIN',
    isManager: (s) => s.user?.role === 'MANAGER' || s.user?.role === 'ADMIN'
  },
  actions: {
    async login(username, password) {
      const data = await loginApi(username, password)
      this.token = data.token
      this.user = {
        id: data.userId,
        username: data.username,
        realName: data.realName,
        role: data.role,
        department: data.department
      }
      localStorage.setItem(TOKEN_KEY, this.token)
      localStorage.setItem(USER_KEY, JSON.stringify(this.user))
      return this.user
    },
    async refreshUser() {
      const u = await getCurrentUser()
      this.user = u
      localStorage.setItem(USER_KEY, JSON.stringify(u))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})
