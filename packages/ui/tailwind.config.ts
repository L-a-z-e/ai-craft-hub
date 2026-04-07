import type { Config } from 'tailwindcss'

const config: Config = {
  content: ['./src/**/*.{ts,tsx}'],
  presets: [require('nativewind/preset')],
  theme: {
    extend: {
      colors: {
        surface: {
          DEFAULT: '#0b1326',
          dim: '#0b1326',
          bright: '#31394d',
          'container-lowest': '#060e20',
          'container-low': '#131b2e',
          container: '#171f33',
          'container-high': '#222a3d',
          'container-highest': '#2d3449',
          variant: '#2d3449',
        },
        primary: {
          DEFAULT: '#adc6ff',
          container: '#4d8eff',
          'on-primary': '#002e6a',
          'on-container': '#00285d',
          inverse: '#005ac2',
        },
        secondary: {
          DEFAULT: '#4edea3',
          container: '#00a572',
          'on-secondary': '#003824',
          'on-container': '#00311f',
        },
        tertiary: {
          DEFAULT: '#ffb786',
          container: '#df7412',
        },
        error: {
          DEFAULT: '#ffb4ab',
          container: '#93000a',
          'on-error': '#690005',
        },
        'on-surface': {
          DEFAULT: '#dae2fd',
          variant: '#c2c6d6',
        },
        outline: {
          DEFAULT: '#8c909f',
          variant: '#424754',
        },
      },
    },
  },
  plugins: [],
}

export default config
