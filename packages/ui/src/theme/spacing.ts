/**
 * React Native 스페이싱 토큰
 */
export const spacing = {
  /** 4px — 아이콘 내부 간격, 미세 조정 */
  xs: 4,
  /** 8px — 컴포넌트 내부 패딩 */
  sm: 8,
  /** 16px — 기본 간격 */
  md: 16,
  /** 24px — 섹션 간격 */
  lg: 24,
  /** 32px — 큰 섹션 간격 */
  xl: 32,
  /** 48px — 페이지 레벨 간격 */
  xxl: 48,
} as const

export type SpacingToken = typeof spacing
