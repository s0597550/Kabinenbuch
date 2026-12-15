import { api } from './client'

export interface User {
  id: number
  username: string
  displayName: string
  /** Adresse des Profilbilds oder null */
  avatarUrl?: string | null
  /** darf den Bereich „DFB-Wissen“ bearbeiten */
  admin?: boolean
}

export interface RegisterData {
  username: string
  password: string
  displayName: string
}

export async function register(data: RegisterData): Promise<User> {
  const response = await api.post<User>('/auth/register', data)
  return response.data
}

/** Login über die Formular-Authentifizierung von Quarkus (setzt ein Cookie). */
export async function login(username: string, password: string): Promise<void> {
  const form = new URLSearchParams()
  form.append('username', username)
  form.append('password', password)
  await api.post('/auth/login', form, {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  })
}

export async function logout(): Promise<void> {
  await api.post('/auth/logout')
}

/** Liefert den angemeldeten Nutzer oder null, wenn niemand angemeldet ist. */
export async function fetchMe(): Promise<User | null> {
  try {
    const response = await api.get<User>('/auth/me')
    return response.data
  } catch {
    return null
  }
}
