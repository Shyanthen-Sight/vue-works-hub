/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_API_BASE?: string
  readonly VITE_USE_MOCK?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

// Vanta.js 自带库没有类型声明，这里手动补充 waves 效果所需的最小类型
declare module 'vanta/dist/vanta.waves.min' {
  interface WavesOptions {
    el: HTMLElement | string
    THREE: unknown
    mouseControls?: boolean
    touchControls?: boolean
    gyroControls?: boolean
    minHeight?: number
    minWidth?: number
    scale?: number
    scaleMobile?: number
    color?: number
    shininess?: number
    waveHeight?: number
    waveSpeed?: number
    zoom?: number
    backgroundColor?: number
  }
  interface WavesEffect {
    destroy(): void
    setOptions(options: Partial<WavesOptions>): void
    resize(): void
  }
  export default function WAVES(options: WavesOptions): WavesEffect
}
