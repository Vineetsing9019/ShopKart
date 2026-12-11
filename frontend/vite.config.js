import react, { reactCompilerPreset } from '@vitejs/plugin-react'
import babel from '@rolldown/plugin-babel'
import { defineConfig } from 'vite'

// https://vite.dev/config/
// On GitHub Pages the site lives at /ShopKart/; on your PC it stays at /
export default defineConfig(({ command, isPreview }) => ({
  base: command === 'build' || isPreview ? '/ShopKart/' : '/',
  plugins: [
    react(),
    babel({ presets: [reactCompilerPreset()] })
  ],
}))
