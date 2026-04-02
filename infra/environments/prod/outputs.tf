# Production 환경 출력값

output "vpc_id" {
  description = "VPC ID"
  value       = module.vpc.vpc_id
}

output "alb_dns_name" {
  description = "ALB DNS 이름"
  value       = module.alb.alb_dns_name
}

output "alb_zone_id" {
  description = "ALB Zone ID (Route 53 alias용)"
  value       = module.alb.alb_zone_id
}

output "ecr_repository_urls" {
  description = "ECR 리포지토리 URL 맵"
  value       = module.ecr.repository_urls
}

output "rds_endpoint" {
  description = "RDS 엔드포인트"
  value       = module.rds.db_endpoint
}

output "redis_endpoint" {
  description = "Redis 엔드포인트"
  value       = module.elasticache.redis_endpoint
}

output "cloudfront_domain" {
  description = "CloudFront 도메인 (자산 CDN)"
  value       = module.s3.cloudfront_domain_name
}

output "ecs_cluster_name" {
  description = "ECS Cluster 이름"
  value       = module.ecs.cluster_name
}

output "sns_alerts_topic_arn" {
  description = "알림 SNS Topic ARN"
  value       = module.monitoring.sns_topic_arn
}
