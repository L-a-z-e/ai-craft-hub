/** 결제 상태 */
export type PaymentStatus = 'PENDING' | 'CONFIRMED' | 'FAILED' | 'CANCELLED' | 'REFUNDED'

/** 환불 상태 */
export type RefundStatus = 'PENDING' | 'COMPLETED' | 'FAILED'

/** 구매 상태 */
export type PurchaseStatus = 'ACTIVE' | 'REFUNDED'

/** 주문 (구 Transaction) */
export interface Order {
  id: string
  buyerId: string
  skillId: string
  orderId: string
  amount: number
  status: PaymentStatus
  createdAt: string
}

/** @deprecated Transaction → Order로 리네이밍됨. Order를 사용하세요. */
export type Transaction = Order

/** 구매 기록 */
export interface PurchaseRecord {
  id: string
  buyerId: string
  skillId: string
  skillTitle: string | null
  purchasedAt: string
  status: PurchaseStatus
}

/** 환불 내역 */
export interface Refund {
  id: string
  orderId: string
  amount: number
  currency: string
  reason: string | null
  status: RefundStatus
  refundedAt: string | null
  createdAt: string
  updatedAt: string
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
