# Secrets Manager 모듈 — 애플리케이션 시크릿 관리

# ============================================================
# DB 자격증명
# ============================================================
resource "aws_secretsmanager_secret" "db_credentials" {
  name        = "${var.project}/${var.environment}/db-credentials"
  description = "RDS PostgreSQL 접속 정보"

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-db-credentials"
  })
}

resource "aws_secretsmanager_secret_version" "db_credentials" {
  secret_id = aws_secretsmanager_secret.db_credentials.id

  secret_string = jsonencode({
    url      = var.db_url
    username = var.db_username
    password = var.db_password
  })
}

# ============================================================
# Redis 연결 정보
# ============================================================
resource "aws_secretsmanager_secret" "redis_credentials" {
  name        = "${var.project}/${var.environment}/redis-credentials"
  description = "ElastiCache Redis 연결 정보"

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-redis-credentials"
  })
}

resource "aws_secretsmanager_secret_version" "redis_credentials" {
  secret_id = aws_secretsmanager_secret.redis_credentials.id

  secret_string = jsonencode({
    host = var.redis_host
    port = var.redis_port
  })
}

# ============================================================
# 앱 시크릿 (JWT, OAuth2, Internal API Key)
# ============================================================
resource "aws_secretsmanager_secret" "app_secrets" {
  name        = "${var.project}/${var.environment}/app-secrets"
  description = "JWT 시크릿, OAuth2 클라이언트, 내부 서비스 키"

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-app-secrets"
  })
}

resource "aws_secretsmanager_secret_version" "app_secrets" {
  secret_id = aws_secretsmanager_secret.app_secrets.id

  secret_string = jsonencode({
    jwt-secret           = var.jwt_secret
    oauth2-google-id     = var.oauth2_google_client_id
    oauth2-google-secret = var.oauth2_google_client_secret
    oauth2-github-id     = var.oauth2_github_client_id
    oauth2-github-secret = var.oauth2_github_client_secret
    internal-api-key     = var.internal_api_key
  })
}

# ============================================================
# AI API 키
# ============================================================
resource "aws_secretsmanager_secret" "ai_api_keys" {
  name        = "${var.project}/${var.environment}/ai-api-keys"
  description = "AI 서비스 API 키 (OpenAI 등)"

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-ai-api-keys"
  })
}

resource "aws_secretsmanager_secret_version" "ai_api_keys" {
  secret_id = aws_secretsmanager_secret.ai_api_keys.id

  secret_string = jsonencode({
    openai-api-key = var.openai_api_key
  })
}

# ============================================================
# TossPayments API 키
# ============================================================
resource "aws_secretsmanager_secret" "payment_keys" {
  name        = "${var.project}/${var.environment}/payment-keys"
  description = "TossPayments API 키"

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-payment-keys"
  })
}

resource "aws_secretsmanager_secret_version" "payment_keys" {
  secret_id = aws_secretsmanager_secret.payment_keys.id

  secret_string = jsonencode({
    toss-secret-key = var.toss_secret_key
    toss-client-key = var.toss_client_key
  })
}
