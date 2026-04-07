export type SubscriptionStatus = 'ACTIVE' | 'CANCELLED' | 'EXPIRED' | 'PAST_DUE'

export interface SubscriptionInfo {
  id: string
  userId: string
  status: SubscriptionStatus
  plan: string
  currentPeriodStart: string
  currentPeriodEnd: string
  cancelledAt: string | null
  createdAt: string
}

export interface SubscriptionPaymentLog {
  id: string
  orderId: string
  amount: number
  status: 'SUCCESS' | 'FAILED'
  paymentKey: string | null
  failureReason: string | null
  createdAt: string
}

export interface SubscribeRequest {
  authKey: string
  customerKey: string
}
