# RDS 모듈 변수

variable "project" {
  description = "프로젝트명"
  type        = string
}

variable "environment" {
  description = "환경 (staging, prod)"
  type        = string
}

variable "private_subnet_ids" {
  description = "DB Subnet Group에 사용할 Private Subnet ID 목록"
  type        = list(string)
}

variable "rds_security_group_id" {
  description = "RDS 보안 그룹 ID"
  type        = string
}

variable "instance_class" {
  description = "RDS 인스턴스 타입"
  type        = string
  default     = "db.t4g.micro"
}

variable "allocated_storage" {
  description = "초기 스토리지 크기 (GB)"
  type        = number
  default     = 20
}

variable "max_allocated_storage" {
  description = "자동 확장 최대 스토리지 (GB)"
  type        = number
  default     = 100
}

variable "db_name" {
  description = "데이터베이스 이름"
  type        = string
  default     = "aicrafthub"
}

variable "db_username" {
  description = "마스터 사용자명"
  type        = string
  sensitive   = true
}

variable "db_password" {
  description = "마스터 비밀번호"
  type        = string
  sensitive   = true
}

variable "multi_az" {
  description = "Multi-AZ 배포 여부"
  type        = bool
  default     = false
}

variable "backup_retention_period" {
  description = "백업 보존 기간 (일)"
  type        = number
  default     = 7
}

variable "deletion_protection" {
  description = "삭제 방지 활성화"
  type        = bool
  default     = false
}

variable "tags" {
  description = "공통 태그"
  type        = map(string)
  default     = {}
}
