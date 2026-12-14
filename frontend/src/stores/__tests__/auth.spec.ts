import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useAuthStore } from '../auth'
import * as authApi from '../../api/auth'

const coach = { id: 1, username: 'batu', displayName: 'Coach Batu' }

describe('Auth-Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.restoreAllMocks()
  })

  it('ist nach init ohne Cookie nicht angemeldet', async () => {
    vi.spyOn(authApi, 'fetchMe').mockResolvedValue(null)
    const store = useAuthStore()
    await store.init()
    expect(store.initialized).toBe(true)
    expect(store.isLoggedIn).toBe(false)
  })

  it('übernimmt nach dem Login den Nutzer', async () => {
    vi.spyOn(authApi, 'login').mockResolvedValue()
    vi.spyOn(authApi, 'fetchMe').mockResolvedValue(coach)
    const store = useAuthStore()
    await store.login('batu', 'geheim1234')
    expect(store.isLoggedIn).toBe(true)
    expect(store.user?.displayName).toBe('Coach Batu')
  })

  it('meldet nach dem Registrieren direkt an', async () => {
    const register = vi.spyOn(authApi, 'register').mockResolvedValue(coach)
    const login = vi.spyOn(authApi, 'login').mockResolvedValue()
    vi.spyOn(authApi, 'fetchMe').mockResolvedValue(coach)
    const store = useAuthStore()
    await store.register({ username: 'batu', password: 'geheim1234', displayName: 'Coach Batu' })
    expect(register).toHaveBeenCalledOnce()
    expect(login).toHaveBeenCalledWith('batu', 'geheim1234')
    expect(store.isLoggedIn).toBe(true)
  })

  it('entfernt den Nutzer beim Abmelden', async () => {
    vi.spyOn(authApi, 'login').mockResolvedValue()
    vi.spyOn(authApi, 'fetchMe').mockResolvedValue(coach)
    vi.spyOn(authApi, 'logout').mockResolvedValue()
    const store = useAuthStore()
    await store.login('batu', 'geheim1234')
    await store.logout()
    expect(store.isLoggedIn).toBe(false)
  })
})
