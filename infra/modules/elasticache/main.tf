# ElastiCache 모듈 — Redis 8

# ============================================================
# Subnet Group
# ============================================================
resource "aws_elasticache_subnet_group" "main" {
  name       = "${var.project}-${var.environment}-redis-subnet"
  subnet_ids = var.private_subnet_ids

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-redis-subnet-group"
  })
}

# ============================================================
# Parameter Group
# ============================================================
resource "aws_elasticache_parameter_group" "main" {
  name   = "${var.project}-${var.environment}-redis8"
  family = "redis8.0"

  # 메모리 정책: LRU (캐시 용도 최적화)
  parameter {
    name  = "maxmemory-policy"
    value = "allkeys-lru"
  }

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-redis8-params"
  })
}

# ============================================================
# ElastiCache Replication Group (Redis 8)
# ============================================================
resource "aws_elasticache_replication_group" "main" {
  replication_group_id = "${var.project}-${var.environment}-redis"
  description          = "${var.project} ${var.environment} Redis 클러스터"

  engine         = "redis"
  engine_version = "8.0"
  node_type      = var.node_type
  port           = 6379

  num_cache_clusters = var.num_cache_clusters

  subnet_group_name  = aws_elasticache_subnet_group.main.name
  security_group_ids = [var.elasticache_security_group_id]
  parameter_group_name = aws_elasticache_parameter_group.main.name

  automatic_failover_enabled = var.num_cache_clusters > 1
  multi_az_enabled           = var.num_cache_clusters > 1

  at_rest_encryption_enabled = true
  transit_encryption_enabled = var.transit_encryption_enabled

  snapshot_retention_limit = var.snapshot_retention_limit
  snapshot_window          = "03:00-05:00"
  maintenance_window       = "Mon:05:00-Mon:06:00"

  auto_minor_version_upgrade = true

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-redis"
  })
}
