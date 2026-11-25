import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// Vite 配置
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: { '@': path.resolve(__dirname, 'src') }
  },
  server: {
    port: 5180,
    host: '0.0.0.0',
    open: true,
    proxy: {
      // 后端 9090 代理
      '/api': {
        target: 'http://localhost:9090',
        changeOrigin: true
      }
    }
  }
})
