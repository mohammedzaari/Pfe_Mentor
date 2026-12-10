import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    // Redirige /api vers le backend Spring Boot (port 80) : pas de problème CORS
    proxy: {
      '/api': 'http://localhost:80'
    }
  }
})
