// Bridge: resolve vite/client types when vite is overridden by vite-plus-core.
// The override "vite": "@voidzero-dev/vite-plus-core" prevents TypeScript
// from finding vite/client.d.ts via the standard node_modules/vite path.

interface ImportMetaEnv {
  [key: string]: any
  BASE_URL: string
  MODE: string
  DEV: boolean
  PROD: boolean
  SSR: boolean
  VITE_API_BASE_URL?: string
  VITE_TAURI_API_BASE?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv

  glob<T = string>(
    pattern: string,
    options?: { eager?: false; query?: string; import?: string },
  ): Record<string, () => Promise<T>>

  glob<T = string>(
    pattern: string,
    options: { eager: true; query?: string; import?: string },
  ): Record<string, T>
}

declare module '*.css'
declare module '*.scss'
declare module '*.sass'
