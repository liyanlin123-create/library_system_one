import { defineStore } from 'pinia'
import * as authApi from '../api/modules/auth'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    role: null as authApi.Role | null,
    me: null as authApi.MeResponse['user'] | null,
    loaded: false,
  }),
  getters: {
    loggedIn: (s) => !!s.role && !!s.me,
  },
  actions: {
    async fetchMe() {
      try {
        const res = await authApi.me()
        this.role = res.role
        this.me = res.user
      } catch {
        this.role = null
        this.me = null
      } finally {
        this.loaded = true
      }
    },
    async login(payload: { username: string; password: string; role: authApi.Role }) {
      await authApi.login(payload)
      await this.fetchMe()
    },
    async logout() {
      await authApi.logout()
      this.role = null
      this.me = null
      this.loaded = true
    },
  },
})

