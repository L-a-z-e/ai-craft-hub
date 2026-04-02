# ECS 모듈 출력값

output "cluster_id" {
  description = "ECS Cluster ID"
  value       = aws_ecs_cluster.main.id
}

output "cluster_name" {
  description = "ECS Cluster 이름"
  value       = aws_ecs_cluster.main.name
}

output "api_service_name" {
  description = "API ECS Service 이름"
  value       = aws_ecs_service.api.name
}

output "ai_service_service_name" {
  description = "AI Service ECS Service 이름"
  value       = aws_ecs_service.ai_service.name
}

output "web_service_name" {
  description = "Web ECS Service 이름"
  value       = aws_ecs_service.web.name
}

output "task_execution_role_arn" {
  description = "ECS Task Execution Role ARN"
  value       = aws_iam_role.ecs_task_execution.arn
}

output "task_role_arn" {
  description = "ECS Task Role ARN"
  value       = aws_iam_role.ecs_task.arn
}

output "log_group_names" {
  description = "CloudWatch Log Group 이름 맵"
  value = {
    for name, lg in aws_cloudwatch_log_group.services : name => lg.name
  }
}
