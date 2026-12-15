import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import * as authApi from '../api/auth'
import type { RegisterData, User } from '../api/auth'

/**
 * Zentraler Anmeldezustand der Anwendung.
 */
export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const initialized = ref(false)

  const isLoggedIn = computed(() => user.value !== null)

  /** Einmal beim Start: Ist noch ein gültiges Login-Cookie vorhanden? */
  async function init() {
    if (initialized.value) {
      return
    }
    user.value = await authApi.fetchMe()
    initialized.value = true
  }

  async function login(username: string, password: string) {
    await authApi.login(username, password)
    user.value = await authApi.fetchMe()
  }

  /** Registrieren und direkt anmelden. */
  async function register(data: RegisterData) {
    await authApi.register(data)
    await login(data.username, data.password)
  }

  /** Nach Änderungen im Profil (Name, Bild) die Anzeige aktualisieren. */
  async function refresh() {
    user.value = await authApi.fetchMe()
  }

  async function logout() {
    await authApi.logout()
    user.value = null
  }

  return { user, initialized, isLoggedIn, init, login, register, refresh, logout }
})
