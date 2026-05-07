import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const userId = ref(localStorage.getItem('userId') || '')

  function setAuth(t, u, id) {
    token.value = t
    username.value = u
    userId.value = id
    localStorage.setItem('token', t)
    localStorage.setItem('username', u)
    localStorage.setItem('userId', id)
  }

  function logout() {
    token.value = ''
    username.value = ''
    userId.value = ''
    localStorage.clear()
  }

  return { token, username, userId, setAuth, logout }
})
