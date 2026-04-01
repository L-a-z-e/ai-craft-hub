export const ErrorPrefix = {
  COMMON: 'CM',
  AUTH: 'AU',
  CRAFT: 'CR',
  MARKET: 'MK',
  REVIEW: 'RV',
  AI: 'AI',
} as const

export type ErrorPrefix = (typeof ErrorPrefix)[keyof typeof ErrorPrefix]
