# Secrets Manager 모듈 변수

variable "project" {
  description = "프로젝트명"
  type        = string
}

variable "environment" {
  description = "환경 (staging, prod)"
  type        = string
}

# ---- DB ----

variable "db_url" {
  description = "DB JDBC URL"
  type        = string
  sensitive   = true
  default     = "jdbc:postgresql://localhost:5432/aicrafthub"
}

variable "db_username" {
  description = "DB 사용자명"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

variable "db_password" {
  description = "DB 비밀번호"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

# ---- Redis ----

variable "redis_host" {
  description = "Redis 호스트"
  type        = string
  default     = "localhost"
}

variable "redis_port" {
  description = "Redis 포트"
  type        = string
  default     = "6379"
}

# ---- JWT / Auth ----

variable "jwt_secret" {
  description = "JWT 서명 시크릿"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

variable "oauth2_google_client_id" {
  description = "Google OAuth2 Client ID"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

variable "oauth2_google_client_secret" {
  description = "Google OAuth2 Client Secret"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

variable "oauth2_github_client_id" {
  description = "GitHub OAuth2 Client ID"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

variable "oauth2_github_client_secret" {
  description = "GitHub OAuth2 Client Secret"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

variable "internal_api_key" {
  description = "내부 서비스 간 API 키"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

# ---- AI API Keys ----

variable "openai_api_key" {
  description = "OpenAI API 키"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

# ---- TossPayments ----

variable "toss_secret_key" {
  description = "TossPayments Secret Key"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

variable "toss_client_key" {
  description = "TossPayments Client Key"
  type        = string
  sensitive   = true
  default     = "CHANGE_ME"
}

# ---- Tags ----

variable "tags" {
  description = "공통 태그"
  type        = map(string)
  default     = {}
}
