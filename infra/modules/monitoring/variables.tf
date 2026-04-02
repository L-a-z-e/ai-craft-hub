# Monitoring 모듈 변수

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

# ---- ECS ----

variable "ecs_cluster_name" {
  description = "ECS Cluster 이름"
  type        = string
}

variable "api_service_name" {
  description = "API ECS Service 이름"
  type        = string
}

variable "ai_service_name" {
  description = "AI Service ECS Service 이름"
  type        = string
}

variable "web_service_name" {
  description = "Web ECS Service 이름"
  type        = string
}

# ---- ALB ----

variable "alb_arn_suffix" {
  description = "ALB ARN suffix (CloudWatch 메트릭용)"
  type        = string
}

variable "api_target_group_arn_suffix" {
  description = "API Target Group ARN suffix (Unhealthy Host 알람용)"
  type        = string
}

# ---- RDS ----

variable "rds_instance_id" {
  description = "RDS 인스턴스 식별자"
  type        = string
}

# ---- 알림 ----

variable "alert_email" {
  description = "알림 수신 이메일 (빈 문자열이면 이메일 구독 생략)"
  type        = string
  default     = ""
}

# ---- Tags ----

variable "tags" {
  description = "공통 태그"
  type        = map(string)
  default     = {}
}
