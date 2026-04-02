# AI Craft Hub — Staging 환경
# 소형 인스턴스, 단일 AZ, Fargate Spot 사용으로 비용 절감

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
    key            = "staging/terraform.tfstate"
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
  nat_gateway_count = 1 # staging은 NAT 1개로 비용 절감
  tags              = local.tags
}

# ============================================================
# ECR (리전당 하나이므로 staging에서 생성, prod도 동일 레지스트리 사용 가능)
# ============================================================
module "ecr" {
  source = "../../modules/ecr"

  project      = var.project
  force_delete = true # staging에서는 삭제 허용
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

  enable_deletion_protection = false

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

  # 이미지 URI (초기에는 placeholder, CI/CD에서 갱신)
  api_image_uri        = "${module.ecr.repository_urls["api"]}:latest"
  ai_service_image_uri = "${module.ecr.repository_urls["ai-service"]}:latest"
  web_image_uri        = "${module.ecr.repository_urls["web"]}:latest"

  # Staging: 소형 사양
  api_cpu        = 512
  api_memory     = 1024
  ai_service_cpu = 256
  ai_service_memory = 512
  web_cpu        = 256
  web_memory     = 512

  api_desired_count        = 1
  api_max_count            = 2
  ai_service_desired_count = 1
  ai_service_max_count     = 2
  web_desired_count        = 1
  web_max_count            = 2

  # Secrets
  secrets_arns          = module.secrets.all_secret_arns
  db_credentials_arn    = module.secrets.db_credentials_arn
  redis_credentials_arn = module.secrets.redis_credentials_arn
  app_secrets_arn       = module.secrets.app_secrets_arn
  ai_api_keys_arn       = module.secrets.ai_api_keys_arn

  # S3
  s3_bucket_arn = module.s3.bucket_arn

  # URL
  api_public_url          = "https://${module.alb.alb_dns_name}"
  ai_service_internal_url = "http://${module.alb.alb_dns_name}"

  use_fargate_spot   = true # staging은 Fargate Spot으로 비용 절감
  log_retention_days = 14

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

  instance_class        = "db.t4g.micro"
  allocated_storage     = 20
  max_allocated_storage = 50
  multi_az              = false

  db_name     = var.db_name
  db_username = var.db_username
  db_password = var.db_password

  backup_retention_period = 3
  deletion_protection     = false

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

  node_type          = "cache.t4g.micro"
  num_cache_clusters = 1

  snapshot_retention_limit    = 0 # staging은 스냅샷 불필요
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

  cors_allowed_origins       = ["https://staging.aicrafthub.com"]
  cloudfront_price_class     = "PriceClass_100"
  cloudfront_acm_certificate_arn = ""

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
