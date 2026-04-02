# ECS 모듈 변수

variable "project" {
  description = "프로젝트명"
  type        = string
}

variable "environment" {
  description = "환경 (staging, prod)"
  type        = string
}

variable "aws_region" {
  description = "AWS 리전"
  type        = string
  default     = "ap-northeast-2"
}

# ---- 네트워크 ----

variable "private_subnet_ids" {
  description = "ECS 서비스를 배치할 Private Subnet ID 목록"
  type        = list(string)
}

variable "ecs_security_group_id" {
  description = "ECS 태스크 보안 그룹 ID"
  type        = string
}

# ---- ALB Target Groups ----

variable "api_target_group_arn" {
  description = "API Target Group ARN"
  type        = string
}

variable "ai_service_target_group_arn" {
  description = "AI Service Target Group ARN"
  type        = string
}

variable "web_target_group_arn" {
  description = "Web Target Group ARN"
  type        = string
}

# ---- 이미지 URI ----

variable "api_image_uri" {
  description = "API 컨테이너 이미지 URI"
  type        = string
}

variable "ai_service_image_uri" {
  description = "AI Service 컨테이너 이미지 URI"
  type        = string
}

variable "web_image_uri" {
  description = "Web 컨테이너 이미지 URI"
  type        = string
}

# ---- CPU / Memory (Fargate 유효 조합만 허용) ----

variable "api_cpu" {
  description = "API 태스크 CPU (256, 512, 1024, 2048, 4096)"
  type        = number
  default     = 512
}

variable "api_memory" {
  description = "API 태스크 메모리 (MB)"
  type        = number
  default     = 1024
}

variable "ai_service_cpu" {
  description = "AI Service 태스크 CPU"
  type        = number
  default     = 512
}

variable "ai_service_memory" {
  description = "AI Service 태스크 메모리 (MB)"
  type        = number
  default     = 1024
}

variable "web_cpu" {
  description = "Web 태스크 CPU"
  type        = number
  default     = 256
}

variable "web_memory" {
  description = "Web 태스크 메모리 (MB)"
  type        = number
  default     = 512
}

# ---- Desired / Max Count ----

variable "api_desired_count" {
  description = "API 서비스 기본 태스크 수"
  type        = number
  default     = 1
}

variable "api_max_count" {
  description = "API 서비스 최대 태스크 수 (Auto Scaling)"
  type        = number
  default     = 3
}

variable "ai_service_desired_count" {
  description = "AI Service 기본 태스크 수"
  type        = number
  default     = 1
}

variable "ai_service_max_count" {
  description = "AI Service 최대 태스크 수"
  type        = number
  default     = 3
}

variable "web_desired_count" {
  description = "Web 서비스 기본 태스크 수"
  type        = number
  default     = 1
}

variable "web_max_count" {
  description = "Web 서비스 최대 태스크 수"
  type        = number
  default     = 3
}

# ---- Secrets ARNs ----

variable "secrets_arns" {
  description = "Secrets Manager ARN 목록 (Execution Role 권한용)"
  type        = list(string)
}

variable "db_credentials_arn" {
  description = "DB 자격증명 Secret ARN"
  type        = string
  sensitive   = true
}

variable "redis_credentials_arn" {
  description = "Redis 연결 정보 Secret ARN"
  type        = string
  sensitive   = true
}

variable "app_secrets_arn" {
  description = "애플리케이션 시크릿 (JWT, Internal API Key 등) Secret ARN"
  type        = string
  sensitive   = true
}

variable "ai_api_keys_arn" {
  description = "AI API 키 Secret ARN"
  type        = string
  sensitive   = true
}

# ---- S3 ----

variable "s3_bucket_arn" {
  description = "스킬 자산 S3 버킷 ARN (Task Role 권한용)"
  type        = string
}

# ---- 기타 ----

variable "api_public_url" {
  description = "API 퍼블릭 URL (Web에서 참조)"
  type        = string
}

variable "ai_service_internal_url" {
  description = "AI Service 내부 URL (API에서 호출)"
  type        = string
  default     = "http://localhost:8000"
}

variable "use_fargate_spot" {
  description = "Fargate Spot 사용 여부 (비용 절감, staging 권장)"
  type        = bool
  default     = false
}

variable "log_retention_days" {
  description = "CloudWatch 로그 보존 기간 (일)"
  type        = number
  default     = 30
}

variable "tags" {
  description = "공통 태그"
  type        = map(string)
  default     = {}
}
