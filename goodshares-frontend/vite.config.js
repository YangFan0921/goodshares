import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const port = Number(env.VITE_PORT || 5181)

  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': path.resolve(__dirname, 'src')
      }
    },
    server: {
      port,
      proxy: {
        '/api': {
          target: 'http://localhost:8899',
          changeOrigin: true
        },
        '/ws': {
          target: 'ws://localhost:8899',
          ws: true,
          changeOrigin: true
        },
        '/upload': {
          target: 'http://localhost:8899',
          changeOrigin: true
        }
      }
    },
    preview: {
      port
    }
  }
})
