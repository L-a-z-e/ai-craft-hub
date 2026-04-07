import type { Config } from 'tailwindcss'
import { colors } from '@aicrafthub/ui'

const config: Config = {
  content: [
    './app/**/*.{ts,tsx}',
    './components/**/*.{ts,tsx}',
    './lib/**/*.{ts,tsx}',
    './hooks/**/*.{ts,tsx}',
    '../../packages/ui/src/**/*.{ts,tsx}',
  ],
  presets: [require('nativewind/preset')],
  theme: {
    extend: {
      colors: {
        surface: {
          DEFAULT: colors.surface.DEFAULT,
          dim: colors.surface.dim,
          bright: colors.surface.bright,
          'container-lowest': colors.surface.containerLowest,
          'container-low': colors.surface.containerLow,
          container: colors.surface.container,
          'container-high': colors.surface.containerHigh,
          'container-highest': colors.surface.containerHighest,
          variant: colors.surface.variant,
        },
        primary: {
          DEFAULT: colors.primary.DEFAULT,
          container: colors.primary.container,
          'on-primary': colors.primary.onPrimary,
          'on-container': colors.primary.onContainer,
          inverse: colors.primary.inverse,
        },
        secondary: {
          DEFAULT: colors.secondary.DEFAULT,
          container: colors.secondary.container,
          'on-secondary': colors.secondary.onSecondary,
          'on-container': colors.secondary.onContainer,
        },
        tertiary: {
          DEFAULT: colors.tertiary.DEFAULT,
          container: colors.tertiary.container,
        },
        error: {
          DEFAULT: colors.error.DEFAULT,
          container: colors.error.container,
          'on-error': colors.error.onError,
        },
        'on-surface': {
          DEFAULT: colors.onSurface.DEFAULT,
          variant: colors.onSurface.variant,
        },
        outline: {
          DEFAULT: colors.outline.DEFAULT,
          variant: colors.outline.variant,
        },
      },
    },
  },
  plugins: [],
}

export default config
