# VPC 모듈 변수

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

variable "vpc_cidr" {
  description = "VPC CIDR 블록"
  type        = string
  default     = "10.0.0.0/16"
}

variable "nat_gateway_count" {
  description = "NAT Gateway 개수 (1 = 비용 절감, 2 = 고가용성)"
  type        = number
  default     = 1

  validation {
    condition     = var.nat_gateway_count >= 1 && var.nat_gateway_count <= 2
    error_message = "NAT Gateway 개수는 1 또는 2여야 합니다."
  }
}

variable "tags" {
  description = "공통 태그"
  type        = map(string)
  default     = {}
}
