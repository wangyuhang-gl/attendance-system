import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    open: false,
    proxy: {
      // 前端 /api/* 自动转发到后端 http://localhost:8080/api/*
      // 后端 context-path 已经是 /api，所以这里 /api -> http://localhost:8080 就行
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
