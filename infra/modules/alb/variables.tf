# ALB 모듈 변수

variable "project" {
  description = "프로젝트명"
  type        = string
}

variable "environment" {
  description = "환경 (staging, prod)"
  type        = string
}

variable "vpc_id" {
  description = "VPC ID"
  type        = string
}

variable "public_subnet_ids" {
  description = "ALB를 배치할 Public Subnet ID 목록"
  type        = list(string)
}

variable "alb_security_group_id" {
  description = "ALB 보안 그룹 ID"
  type        = string
}

variable "acm_certificate_arn" {
  description = "HTTPS에 사용할 ACM 인증서 ARN"
  type        = string
}

variable "enable_deletion_protection" {
  description = "ALB 삭제 방지 활성화 (prod에서 true 권장)"
  type        = bool
  default     = false
}

variable "tags" {
  description = "공통 태그"
  type        = map(string)
  default     = {}
}
