import { api } from './api'
import type {
  SubscriptionInfo,
  SubscriptionPaymentLog,
  SubscribeRequest,
} from '@aicrafthub/shared'

export const subscriptionApi = {
  subscribe: (data: SubscribeRequest) =>
    api.post<SubscriptionInfo>('/api/v1/subscriptions', data),

  getMySubscription: () =>
    api.get<SubscriptionInfo | null>('/api/v1/subscriptions/me'),

  cancel: () => api.delete<SubscriptionInfo>('/api/v1/subscriptions/me'),

  getPaymentLogs: () =>
    api.get<SubscriptionPaymentLog[]>('/api/v1/subscriptions/me/payment-logs'),
}
