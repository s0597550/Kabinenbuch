import axios from 'axios'

// Zentraler HTTP-Client: alle Backend-Aufrufe laufen über /api.
// withCredentials sorgt später dafür, dass das Login-Cookie mitgeschickt wird.
export const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 10000,
})
