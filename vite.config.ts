import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import VueDevTools from 'vite-plugin-vue-devtools'
import AutoImport from 'unplugin-auto-import/vite'
import { NaiveUiResolver } from 'unplugin-vue-components/resolvers'
import Components from 'unplugin-vue-components/vite'
import { resolve } from 'path'
import vueJsxPlugin from '@vitejs/plugin-vue-jsx'
import viteCompression from 'vite-plugin-compression'
import wasm from 'vite-plugin-wasm'

// process is a nodejs global
const host = process.env.TAURI_DEV_HOST

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueJsxPlugin({
      // 开发环境
      ...(process.env.NODE_ENV === 'development' && {
        optimize: false, // 开发环境关闭优化，加快编译
        transformOn: true,
      }),

      // 生产环境
      ...(process.env.NODE_ENV === 'production' && {
        optimize: true, // 生产环境开启优化
        transformOn: true,
      }),

      // 通用配置
      mergeProps: true,
      enableObjectSlots: true,
    }),
    VueDevTools(),
    AutoImport({
      imports: [
        'vue',
        'vue-router',
        '@vueuse/core',
        {
          'naive-ui': ['useDialog', 'useMessage', 'useNotification', 'useLoadingBar'],
        },
      ],
    }),
    Components({
      resolvers: [NaiveUiResolver()],
    }),
    viteCompression(),
    wasm(),
  ],
  resolve: {
    alias: {
      '@': resolve(__dirname, './src'),
      '@shared': resolve(__dirname, './src/typings/shared'),
      '@windows': resolve(__dirname, './windows'),
    },
  },

  publicDir: resolve(__dirname, 'public'),

  // Vite options tailored for Tauri development and only applied in `tauri dev` or `tauri build`
  //
  // 1. prevent Vite from obscuring rust errors
  clearScreen: false,
  // 2. tauri expects a fixed port, fail if that port is not available
  server: {
    port: 1420,
    strictPort: true,
    host: host || false,
    hmr: host
      ? {
          protocol: 'ws',
          host,
          port: 1421,
        }
      : undefined,
    watch: {
      // 3. tell Vite to ignore watching `src-tauri`
      ignored: ['**/src-tauri/**'],
    },
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => {
          const newPath = path.replace(/^\/api/, '')
          console.log(`[Proxy] ${path} -> ${newPath}`)
          return newPath
        },
      },
    },
  },
  build: {
    minify: 'terser',
    rolldownOptions: {
      input: {
        index: resolve(__dirname, 'index.html'),
        desktop_lyric: resolve(__dirname, 'windows/desktop_lyric/index.html'),
        sync_player_state_test: resolve(
          __dirname,
          'windows/sync_player_state_test/index.html',
        ),
      },
    },
  },
  css: {
    preprocessorOptions: {
      scss: {
        silenceDeprecations: ['legacy-js-api'],
      },
    },
  },
})
