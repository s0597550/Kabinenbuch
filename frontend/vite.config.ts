/// <reference types="vitest/config" />
import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

// Im Entwicklungsmodus (npm run dev) leitet Vite alle /api- und /q-Anfragen
// an das Quarkus-Backend auf Port 8080 weiter.
export default defineConfig({
  plugins: [vue()],
  server: {
    host: true, // auch im WLAN erreichbar (Handy-Test)
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/q': 'http://localhost:8080',
    },
  },
  test: {
    environment: 'jsdom',
  },
})
