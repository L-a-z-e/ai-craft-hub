# ECR 모듈 — Container Registry + Lifecycle Policy

locals {
  repositories = ["api", "ai-service", "web"]
}

resource "aws_ecr_repository" "main" {
  for_each = toset(local.repositories)

  name                 = "${var.project}/${each.value}"
  image_tag_mutability = "MUTABLE"
  force_delete         = var.force_delete

  image_scanning_configuration {
    scan_on_push = true
  }

  encryption_configuration {
    encryption_type = "AES256"
  }

  tags = merge(var.tags, {
    Name    = "${var.project}-${each.value}"
    Service = each.value
  })
}

# 최근 20개 이미지만 유지하는 Lifecycle Policy
resource "aws_ecr_lifecycle_policy" "main" {
  for_each = toset(local.repositories)

  repository = aws_ecr_repository.main[each.key].name

  policy = jsonencode({
    rules = [
      {
        rulePriority = 1
        description  = "최근 20개 태그된 이미지만 유지"
        selection = {
          tagStatus   = "tagged"
          tagPrefixList = ["v", "latest", "staging", "prod"]
          countType   = "imageCountMoreThan"
          countNumber = 20
        }
        action = {
          type = "expire"
        }
      },
      {
        rulePriority = 2
        description  = "태그 없는 이미지 7일 후 삭제"
        selection = {
          tagStatus   = "untagged"
          countType   = "sinceImagePushed"
          countUnit   = "days"
          countNumber = 7
        }
        action = {
          type = "expire"
        }
      }
    ]
  })
}
