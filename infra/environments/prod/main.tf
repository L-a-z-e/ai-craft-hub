# AI Craft Hub — Production 환경
# Multi-AZ, 운영 규모 인스턴스, 삭제 방지, 고가용성

terraform {
  required_version = ">= 1.12"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }

  backend "s3" {
    bucket         = "ai-craft-hub-terraform-state"
    key            = "prod/terraform.tfstate"
    region         = "ap-northeast-2"
    dynamodb_table = "ai-craft-hub-terraform-lock"
    encrypt        = true
  }
}

provider "aws" {
  region = var.aws_region

  default_tags {
    tags = {
      Project     = var.project
      Environment = var.environment
      ManagedBy   = "terraform"
    }
  }
}

locals {
  tags = {
    Project     = var.project
    Environment = var.environment
  }
}

# ============================================================
# VPC
# ============================================================
module "vpc" {
  source = "../../modules/vpc"

  project           = var.project
  environment       = var.environment
  aws_region        = var.aws_region
  vpc_cidr          = var.vpc_cidr
  nat_gateway_count = 2 # prod는 NAT 2개 (고가용성)
  tags              = local.tags
}

# ============================================================
# ECR
# ============================================================
module "ecr" {
  source = "../../modules/ecr"

  project      = var.project
  force_delete = false # prod에서는 삭제 방지
  tags         = local.tags
}

# ============================================================
# Secrets Manager
# ============================================================
module "secrets" {
  source = "../../modules/secrets"

  project     = var.project
  environment = var.environment

  db_url      = "jdbc:postgresql://${module.rds.db_host}:${module.rds.db_port}/${var.db_name}"
  db_username = var.db_username
  db_password = var.db_password

  redis_host = module.elasticache.redis_endpoint
  redis_port = "6379"

  jwt_secret                  = var.jwt_secret
  oauth2_google_client_id     = var.oauth2_google_client_id
  oauth2_google_client_secret = var.oauth2_google_client_secret
  oauth2_github_client_id     = var.oauth2_github_client_id
  oauth2_github_client_secret = var.oauth2_github_client_secret
  internal_api_key            = var.internal_api_key
  openai_api_key              = var.openai_api_key

  tags = local.tags
}

# ============================================================
# ALB
# ============================================================
module "alb" {
  source = "../../modules/alb"

  project               = var.project
  environment           = var.environment
  vpc_id                = module.vpc.vpc_id
  public_subnet_ids     = module.vpc.public_subnet_ids
  alb_security_group_id = module.vpc.alb_security_group_id
  acm_certificate_arn   = var.acm_certificate_arn

  enable_deletion_protection = true # prod는 삭제 방지

  tags = local.tags
}

# ============================================================
# ECS
# ============================================================
module "ecs" {
  source = "../../modules/ecs"

  project     = var.project
  environment = var.environment
  aws_region  = var.aws_region

  private_subnet_ids    = module.vpc.private_subnet_ids
  ecs_security_group_id = module.vpc.ecs_tasks_security_group_id

  api_target_group_arn        = module.alb.api_target_group_arn
  ai_service_target_group_arn = module.alb.ai_service_target_group_arn
  web_target_group_arn        = module.alb.web_target_group_arn

  # 이미지 URI (CI/CD에서 특정 태그로 배포)
  api_image_uri        = "${module.ecr.repository_urls["api"]}:prod"
  ai_service_image_uri = "${module.ecr.repository_urls["ai-service"]}:prod"
  web_image_uri        = "${module.ecr.repository_urls["web"]}:prod"

  # Production: 운영 규모
  api_cpu           = 1024
  api_memory        = 2048
  ai_service_cpu    = 1024
  ai_service_memory = 2048
  web_cpu           = 512
  web_memory        = 1024

  api_desired_count        = 2
  api_max_count            = 6
  ai_service_desired_count = 2
  ai_service_max_count     = 4
  web_desired_count        = 2
  web_max_count            = 6

  # Secrets
  secrets_arns          = module.secrets.all_secret_arns
  db_credentials_arn    = module.secrets.db_credentials_arn
  redis_credentials_arn = module.secrets.redis_credentials_arn
  app_secrets_arn       = module.secrets.app_secrets_arn
  ai_api_keys_arn       = module.secrets.ai_api_keys_arn

  # S3
  s3_bucket_arn = module.s3.bucket_arn

  # URL
  api_public_url          = "https://${var.domain_name}"
  ai_service_internal_url = "http://${module.alb.alb_dns_name}"

  use_fargate_spot   = false # prod는 안정적인 Fargate 사용
  log_retention_days = 90

  tags = local.tags
}

# ============================================================
# RDS
# ============================================================
module "rds" {
  source = "../../modules/rds"

  project     = var.project
  environment = var.environment

  private_subnet_ids    = module.vpc.private_subnet_ids
  rds_security_group_id = module.vpc.rds_security_group_id

  instance_class        = "db.t4g.small"
  allocated_storage     = 50
  max_allocated_storage = 200
  multi_az              = true # prod는 Multi-AZ

  db_name     = var.db_name
  db_username = var.db_username
  db_password = var.db_password

  backup_retention_period = 14
  deletion_protection     = true # prod는 삭제 방지

  tags = local.tags
}

# ============================================================
# ElastiCache
# ============================================================
module "elasticache" {
  source = "../../modules/elasticache"

  project     = var.project
  environment = var.environment

  private_subnet_ids            = module.vpc.private_subnet_ids
  elasticache_security_group_id = module.vpc.elasticache_security_group_id

  node_type          = "cache.t4g.small"
  num_cache_clusters = 2 # prod는 복제본 포함

  snapshot_retention_limit    = 7
  transit_encryption_enabled = true

  tags = local.tags
}

# ============================================================
# S3 + CloudFront
# ============================================================
module "s3" {
  source = "../../modules/s3"

  project     = var.project
  environment = var.environment

  cors_allowed_origins           = ["https://${var.domain_name}"]
  cloudfront_price_class         = "PriceClass_200"
  cloudfront_acm_certificate_arn = var.cloudfront_acm_certificate_arn

  tags = local.tags
}

# ============================================================
# Monitoring
# ============================================================
module "monitoring" {
  source = "../../modules/monitoring"

  project     = var.project
  environment = var.environment
  aws_region  = var.aws_region

  ecs_cluster_name = module.ecs.cluster_name
  api_service_name = module.ecs.api_service_name
  ai_service_name  = module.ecs.ai_service_service_name
  web_service_name = module.ecs.web_service_name

  alb_arn_suffix                 = module.alb.alb_arn
  api_target_group_arn_suffix    = module.alb.api_target_group_arn
  rds_instance_id                = module.rds.db_instance_id

  alert_email = var.alert_email

  tags = local.tags
}
