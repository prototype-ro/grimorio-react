import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  // Em desenvolvimento, /api vai para o Spring Boot (sem precisar de CORS).
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
