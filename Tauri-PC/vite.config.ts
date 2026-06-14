import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'path'

const __filename = fileURLToPath(import.meta.url)
const __dirname = dirname(__filename)

import { defineConfig } from 'vite-plus'
import vue from '@vitejs/plugin-vue'
import VueDevTools from 'vite-plugin-vue-devtools'
import AutoImport from 'unplugin-auto-import/vite'
import { NaiveUiResolver } from 'unplugin-vue-components/resolvers'
import Components from 'unplugin-vue-components/vite'
import vueJsxPlugin from '@vitejs/plugin-vue-jsx'
import viteCompression from 'vite-plugin-compression'
import wasm from 'vite-plugin-wasm'

const host = process.env.TAURI_DEV_HOST

export default defineConfig({
  plugins: [
    vue(),
    vueJsxPlugin({
      ...(process.env.NODE_ENV === 'development' && {
        optimize: false,
        transformOn: true,
      }),
      ...(process.env.NODE_ENV === 'production' && {
        optimize: true,
        transformOn: true,
      }),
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
  clearScreen: false,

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
      ignored: ['**/src-tauri/**'],
    },
    proxy: {
      '/xmusic': {
        target: 'http://localhost:9001',
        changeOrigin: true,
      },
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

  fmt: {
    singleQuote: true,
    trailingComma: 'all',
    tabWidth: 2,
    semi: false,
    printWidth: 90,
    ignorePatterns: [
      'dist',
      'pnpm-lock.yaml',
      'pnpm-workspace.yaml',
      'auto-imports.d.ts',
      'components.d.ts',
      '**/src-tauri/**',
    ],
  },

  lint: {
    // rules: {
    //   'no-console': 'warn',
    //   'eqeqeq': 'error',
    // },
  },
})
