import type {
  Order,
  CreatePaymentRequest,
  ConfirmPaymentRequest,
  PurchaseRecord,
  Settlement,
  AccessCheckResponse,
  PageResponse,
} from '@aicrafthub/shared'
import { api } from './api'

export const paymentApi = {
  /** 결제 생성 (orderId 발급) */
  create: (data: CreatePaymentRequest) =>
    api.post<Order>('/api/v1/orders', data),

  /** 결제 승인 (TossPayments 콜백 후) */
  confirm: (data: ConfirmPaymentRequest) =>
    api.post<Order>('/api/v1/orders/confirm', data),

  /** 내 구매 내역 조회 */
  getMyPurchases: (page = 0, size = 20) =>
    api.get<PageResponse<PurchaseRecord>>(
      `/api/v1/orders/purchases?page=${page}&size=${size}`,
    ),

  /** 스킬 접근 권한 확인 */
  checkAccess: (skillId: string) =>
    api.get<AccessCheckResponse>(
      `/api/v1/orders/purchases/${skillId}/access`,
    ),
}

export const settlementApi = {
  /** 내 정산 내역 조회 */
  getMine: (page = 0, size = 20) =>
    api.get<PageResponse<Settlement>>(
      `/api/v1/settlements?page=${page}&size=${size}`,
    ),
}
