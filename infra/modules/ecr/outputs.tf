# ECR 모듈 출력값

output "repository_urls" {
  description = "ECR 리포지토리 URL 맵 (service_name => url)"
  value = {
    for name, repo in aws_ecr_repository.main : name => repo.repository_url
  }
}

output "repository_arns" {
  description = "ECR 리포지토리 ARN 맵"
  value = {
    for name, repo in aws_ecr_repository.main : name => repo.arn
  }
}
