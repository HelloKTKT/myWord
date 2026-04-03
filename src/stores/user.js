import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    username: '',
    isAdmin: false,
    isLoggedIn: false,
    token: ''
  }),
  actions: {
    login(userData) {
      this.username = userData.username
      this.isAdmin = userData.isAdmin || userData.admin
      this.isLoggedIn = true
      this.token = userData.token || ''
      // 保存到本地存储，保持登录状态
      localStorage.setItem('user', JSON.stringify({
        username: this.username,
        isAdmin: this.isAdmin,
        isLoggedIn: this.isLoggedIn,
        token: this.token
      }))
    },
    logout() {
      this.username = ''
      this.isAdmin = false
      this.isLoggedIn = false
      this.token = ''
      // 清除本地存储
      localStorage.removeItem('user')
    },
    // 初始化时从本地存储加载用户状态
    init() {
      const userData = localStorage.getItem('user')
      if (userData) {
        try {
          const parsedData = JSON.parse(userData)
          this.login(parsedData)
        } catch (e) {
          console.error('Failed to parse user data:', e)
        }
      }
    }
  }
})
