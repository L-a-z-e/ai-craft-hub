# S3 모듈 변수

variable "project" {
  description = "프로젝트명"
  type        = string
}

variable "environment" {
  description = "환경 (staging, prod)"
  type        = string
}

variable "cors_allowed_origins" {
  description = "CORS 허용 오리진 목록"
  type        = list(string)
  default     = ["*"]
}

variable "cloudfront_price_class" {
  description = "CloudFront 가격 등급 (PriceClass_100 = 가장 저렴, PriceClass_All = 전 세계)"
  type        = string
  default     = "PriceClass_200"
}

variable "cloudfront_acm_certificate_arn" {
  description = "CloudFront용 ACM 인증서 ARN (us-east-1 리전 필수, 빈 문자열이면 기본 인증서 사용)"
  type        = string
  default     = ""
}

variable "tags" {
  description = "공통 태그"
  type        = map(string)
  default     = {}
}
