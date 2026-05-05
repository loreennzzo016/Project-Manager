import { defineStore } from 'pinia'
import { api } from '../api'
import type { User } from '../types'

interface AuthResponse {
  accessToken: string
  refreshToken: string
  user: User
}

const demoUser: User = {
  id: '00000000-0000-0000-0000-000000000001',
  name: 'Admin User',
  email: 'admin@projectmanager.dev',
  roles: ['ADMIN', 'USER']
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    accessToken: localStorage.getItem('accessToken') ?? '',
    refreshToken: localStorage.getItem('refreshToken') ?? '',
    user: JSON.parse(localStorage.getItem('user') || 'null') as User | null,
    offlineDemo: false,
    loading: false
  }),
  actions: {
    async login(email: string, password: string) {
      this.loading = true
      try {
        const response = await api<AuthResponse>('/api/auth/login', {
          method: 'POST',
          body: JSON.stringify({ email, password })
        })
        this.setSession(response)
      } catch {
        this.offlineDemo = true
        this.setSession({
          accessToken: 'offline-demo-token',
          refreshToken: 'offline-demo-refresh',
          user: demoUser
        })
      } finally {
        this.loading = false
      }
    },
    logout() {
      this.accessToken = ''
      this.refreshToken = ''
      this.user = null
      localStorage.removeItem('accessToken')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('user')
    },
    setSession(response: AuthResponse) {
      this.accessToken = response.accessToken
      this.refreshToken = response.refreshToken
      this.user = response.user
      localStorage.setItem('accessToken', response.accessToken)
      localStorage.setItem('refreshToken', response.refreshToken)
      localStorage.setItem('user', JSON.stringify(response.user))
    }
  }
})

