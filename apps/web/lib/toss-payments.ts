import { loadTossPayments } from '@tosspayments/tosspayments-sdk'

const CLIENT_KEY = process.env.NEXT_PUBLIC_TOSS_CLIENT_KEY ?? ''

/**
 * TossPayments SDK 인스턴스 초기화.
 * 키 미설정 시 null 반환 (Mock PG 모드에서 사용 불필요).
 */
export async function initTossPayments() {
  if (!CLIENT_KEY) {
    console.warn('[TossPayments] NEXT_PUBLIC_TOSS_CLIENT_KEY 미설정 — Mock PG 모드')
    return null
  }
  return await loadTossPayments(CLIENT_KEY)
}
