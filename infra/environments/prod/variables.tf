# Production 환경 변수

variable "project" {
  description = "프로젝트명"
  type        = string
  default     = "ai-craft-hub"
}

variable "environment" {
  description = "환경"
  type        = string
  default     = "prod"
}

variable "aws_region" {
  description = "AWS 리전"
  type        = string
  default     = "ap-northeast-2"
}

variable "vpc_cidr" {
  description = "VPC CIDR 블록"
  type        = string
  default     = "10.1.0.0/16"
}

variable "domain_name" {
  description = "서비스 도메인 이름"
  type        = string
}

# ---- ACM ----

variable "acm_certificate_arn" {
  description = "ALB HTTPS용 ACM 인증서 ARN"
  type        = string
}

variable "cloudfront_acm_certificate_arn" {
  description = "CloudFront용 ACM 인증서 ARN (us-east-1 리전)"
  type        = string
  default     = ""
}

# ---- DB ----

variable "db_name" {
  description = "데이터베이스 이름"
  type        = string
  default     = "aicrafthub"
}

variable "db_username" {
  description = "DB 마스터 사용자명"
  type        = string
  sensitive   = true
}

variable "db_password" {
  description = "DB 마스터 비밀번호"
  type        = string
  sensitive   = true
}

# ---- Secrets ----

variable "jwt_secret" {
  description = "JWT 서명 시크릿"
  type        = string
  sensitive   = true
}

variable "oauth2_google_client_id" {
  description = "Google OAuth2 Client ID"
  type        = string
  sensitive   = true
}

variable "oauth2_google_client_secret" {
  description = "Google OAuth2 Client Secret"
  type        = string
  sensitive   = true
}

variable "oauth2_github_client_id" {
  description = "GitHub OAuth2 Client ID"
  type        = string
  sensitive   = true
}

variable "oauth2_github_client_secret" {
  description = "GitHub OAuth2 Client Secret"
  type        = string
  sensitive   = true
}

variable "internal_api_key" {
  description = "내부 서비스 간 API 키"
  type        = string
  sensitive   = true
}

variable "openai_api_key" {
  description = "OpenAI API 키"
  type        = string
  sensitive   = true
}

# ---- Monitoring ----

variable "alert_email" {
  description = "알림 수신 이메일"
  type        = string
}
