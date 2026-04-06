/** 결제 상태 */
export type PaymentStatus = 'PENDING' | 'CONFIRMED' | 'FAILED' | 'CANCELLED' | 'REFUNDED'

/** 결제 트랜잭션 */
export interface Transaction {
  id: string
  buyerId: string
  skillId: string
  orderId: string
  amount: number
  status: PaymentStatus
  createdAt: string
}

/** 구매 기록 */
export interface PurchaseRecord {
  id: string
  buyerId: string
  skillId: string
  skillTitle: string | null
  purchasedAt: string
}

/** 정산 내역 */
export interface Settlement {
  id: string
  sellerId: string
  grossAmount: number
  feeAmount: number
  netAmount: number
  status: string
  settledAt: string | null
  createdAt: string
}

/** 결제 생성 요청 */
export interface CreatePaymentRequest {
  skillId: string
  amount: number
}

/** 결제 승인 요청 */
export interface ConfirmPaymentRequest {
  orderId: string
  paymentKey: string
  amount: number
}

/** 접근 권한 확인 응답 */
export interface AccessCheckResponse {
  hasAccess: boolean
}
