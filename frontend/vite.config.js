import { fileURLToPath, URL } from 'node:url'

import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import { defineConfig } from 'vite'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import path from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    Components({
      resolvers: [ElementPlusResolver()],
    }),
  ],
    server: {
        host: '0.0.0.0',
        port: 5173,
    },
  resolve: {
      extensions: ['.ts', '.js', '.vue'], // 添加 .ts
    alias: {
      // '@': fileURLToPath(new URL('./src', import.meta.url)),
        '@': path.resolve(__dirname, 'src'), // 指向 src 根目录
        '@framework': path.resolve(__dirname, 'src/live2d/Framework'),
        '@lapppal': path.resolve(__dirname, 'src/live2d/Samples/TypeScript/Demo/src/'),
        '@math': path.resolve(__dirname, 'src/live2d/Framework/math'),
        '@rendering': path.resolve(__dirname, 'src/live2d/Framework/rendering'),
        '@framework/math': path.resolve(__dirname, 'src/live2d/Framework/math'),
        '@src': path.resolve(__dirname, "src/live2d/Samples/TypeScript/Demo/src")
    },
  },
})
