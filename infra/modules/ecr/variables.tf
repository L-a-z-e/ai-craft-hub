# ECR 모듈 변수

variable "project" {
  description = "프로젝트명"
  type        = string
}

variable "force_delete" {
  description = "이미지가 있어도 리포지토리 삭제 허용 (staging에서만 true 권장)"
  type        = bool
  default     = false
}

variable "tags" {
  description = "공통 태그"
  type        = map(string)
  default     = {}
}
