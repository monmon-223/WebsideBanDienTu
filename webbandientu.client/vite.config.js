// vite.config.js
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  base: './', // quan trọng khi mở dist bằng Live Server
  resolve: { alias: { '@': path.resolve(__dirname, './src') } },
  server: {
    proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true, secure: false } }
  },
  build: {
    outDir: path.resolve(__dirname, './dist'),
    emptyOutDir: true
  }
})
