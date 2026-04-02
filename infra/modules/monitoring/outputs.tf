# Monitoring 모듈 출력값

output "sns_topic_arn" {
  description = "알림 SNS Topic ARN"
  value       = aws_sns_topic.alerts.arn
}

output "dashboard_name" {
  description = "CloudWatch Dashboard 이름"
  value       = aws_cloudwatch_dashboard.main.dashboard_name
}
