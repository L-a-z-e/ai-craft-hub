/**
 * AI Craft Hub 색상 팔레트
 * apps/web/app/globals.css 디자인 토큰과 일관성 유지
 */
export const colors = {
  /** Surface (배경 계층) */
  surface: {
    DEFAULT: '#0b1326',
    dim: '#0b1326',
    bright: '#31394d',
    containerLowest: '#060e20',
    containerLow: '#131b2e',
    container: '#171f33',
    containerHigh: '#222a3d',
    containerHighest: '#2d3449',
    variant: '#2d3449',
  },

  /** Primary (주요 액센트 — 블루) */
  primary: {
    DEFAULT: '#adc6ff',
    container: '#4d8eff',
    onPrimary: '#002e6a',
    onContainer: '#00285d',
    inverse: '#005ac2',
  },

  /** Secondary (에메랄드) */
  secondary: {
    DEFAULT: '#4edea3',
    container: '#00a572',
    onSecondary: '#003824',
    onContainer: '#00311f',
  },

  /** Tertiary (오렌지) */
  tertiary: {
    DEFAULT: '#ffb786',
    container: '#df7412',
  },

  /** Error */
  error: {
    DEFAULT: '#ffb4ab',
    container: '#93000a',
    onError: '#690005',
  },

  /** Success */
  success: {
    DEFAULT: '#4edea3',
    light: '#7aebc1',
    dark: '#00a572',
  },

  /** Warning */
  warning: {
    DEFAULT: '#ffb786',
    light: '#ffd0a8',
    dark: '#df7412',
  },

  /** Info */
  info: {
    DEFAULT: '#adc6ff',
    light: '#cddcff',
    dark: '#4d8eff',
  },

  /** Text */
  onSurface: {
    DEFAULT: '#dae2fd',
    variant: '#c2c6d6',
  },

  /** Outline */
  outline: {
    DEFAULT: '#8c909f',
    variant: '#424754',
  },

  /** Inverse */
  inverse: {
    surface: '#dae2fd',
    onSurface: '#283044',
    primary: '#005ac2',
  },

  /** Neutral (범용 회색) */
  neutral: {
    50: '#f5f7ff',
    100: '#dae2fd',
    200: '#c2c6d6',
    300: '#8c909f',
    400: '#424754',
    500: '#2d3449',
    600: '#222a3d',
    700: '#171f33',
    800: '#131b2e',
    900: '#0b1326',
    950: '#060e20',
  },
} as const

export type ColorToken = typeof colors
