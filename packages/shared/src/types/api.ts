export interface ApiResponse<T> {
  success: boolean
  data?: T
  error?: ErrorResponse
}

export interface ErrorResponse {
  code: string
  message: string
  timestamp: string
  path?: string
  details?: FieldError[]
}

export interface FieldError {
  field: string
  message: string
  rejectedValue?: unknown
}

export interface PageResponse<T> {
  items: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}
