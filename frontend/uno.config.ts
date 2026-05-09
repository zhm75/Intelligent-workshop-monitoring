import { defineConfig, presetUno, presetIcons } from 'unocss'

export default defineConfig({
  presets: [presetUno(), presetIcons()],
  theme: {
    colors: {
      primary: '#007aff',
      success: '#18a058',
      warning: '#f0a020',
      error: '#d03050',
      info: '#2080f0'
    }
  },
  shortcuts: {
    'flex-center': 'flex items-center justify-center',
    'flex-between': 'flex items-center justify-between',
    'card-shadow': 'shadow-md rounded-lg bg-white'
  }
})
