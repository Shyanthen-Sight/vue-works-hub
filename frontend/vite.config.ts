import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    proxy: {
      // 联调时只需把 target 改成后端地址，业务代码不用动
      '/api': {
        target: 'http://10.209.164.151:8080',
        changeOrigin: true,
      },
    },
  },
})
