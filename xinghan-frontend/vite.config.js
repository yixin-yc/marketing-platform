import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8086',
        changeOrigin: true
      },
      '/user-service': {
        target: 'http://localhost:8086',
        changeOrigin: true
      },
      '/activity-service': {
        target: 'http://localhost:8086',
        changeOrigin: true
      },
      '/coupon-service': {
        target: 'http://localhost:8086',
        changeOrigin: true
      },
      '/point-service': {
        target: 'http://localhost:8086',
        changeOrigin: true
      }
    }
  }
})
