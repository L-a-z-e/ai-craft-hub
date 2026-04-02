# ElastiCache 모듈 변수

variable "project" {
  description = "프로젝트명"
  type        = string
}

variable "environment" {
  description = "환경 (staging, prod)"
  type        = string
}

variable "private_subnet_ids" {
  description = "Redis Subnet Group에 사용할 Private Subnet ID 목록"
  type        = list(string)
}

variable "elasticache_security_group_id" {
  description = "ElastiCache 보안 그룹 ID"
  type        = string
}

variable "node_type" {
  description = "ElastiCache 노드 타입"
  type        = string
  default     = "cache.t4g.micro"
}

variable "num_cache_clusters" {
  description = "캐시 클러스터 수 (1 = 단일, 2+ = 복제본 포함)"
  type        = number
  default     = 1
}

variable "transit_encryption_enabled" {
  description = "전송 중 암호화 (TLS) 활성화"
  type        = bool
  default     = true
}

variable "snapshot_retention_limit" {
  description = "스냅샷 보존 기간 (일, 0 = 비활성)"
  type        = number
  default     = 0
}

variable "tags" {
  description = "공통 태그"
  type        = map(string)
  default     = {}
}
