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
        host: '127.0.0.1',
        port: 8000,
    },
  resolve: {
      extensions: ['.ts', '.js', '.vue'], // 添加 .ts
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
        // '@': path.resolve(__dirname, 'src'), // 指向 src 根目录
        '@framework': path.resolve(__dirname, './src/live2d/Framework/src'),
        '@lapppal': path.resolve(
            __dirname,
            './src/live2d/lapppal.ts'
        )
    },
  },
})
