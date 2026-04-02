# Secrets Manager 모듈 출력값

output "db_credentials_arn" {
  description = "DB 자격증명 Secret ARN"
  value       = aws_secretsmanager_secret.db_credentials.arn
}

output "redis_credentials_arn" {
  description = "Redis 연결 정보 Secret ARN"
  value       = aws_secretsmanager_secret.redis_credentials.arn
}

output "app_secrets_arn" {
  description = "앱 시크릿 (JWT, OAuth2, Internal Key) Secret ARN"
  value       = aws_secretsmanager_secret.app_secrets.arn
}

output "ai_api_keys_arn" {
  description = "AI API 키 Secret ARN"
  value       = aws_secretsmanager_secret.ai_api_keys.arn
}

output "all_secret_arns" {
  description = "모든 Secret ARN 목록 (IAM 정책용)"
  value = [
    aws_secretsmanager_secret.db_credentials.arn,
    aws_secretsmanager_secret.redis_credentials.arn,
    aws_secretsmanager_secret.app_secrets.arn,
    aws_secretsmanager_secret.ai_api_keys.arn,
  ]
}
