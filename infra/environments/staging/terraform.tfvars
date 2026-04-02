# Staging 환경 변수 값
# 주의: 민감 정보는 terraform.tfvars에 넣지 않고 환경변수(TF_VAR_xxx) 또는 -var 플래그로 전달

project     = "ai-craft-hub"
environment = "staging"
aws_region  = "ap-northeast-2"
vpc_cidr    = "10.0.0.0/16"

# ACM 인증서 (수동 생성 후 ARN 입력)
acm_certificate_arn = "arn:aws:acm:ap-northeast-2:ACCOUNT_ID:certificate/CERTIFICATE_ID"

# DB
db_name = "aicrafthub"
# db_username, db_password → TF_VAR_db_username, TF_VAR_db_password로 전달

# jwt_secret → TF_VAR_jwt_secret으로 전달
# internal_api_key → TF_VAR_internal_api_key로 전달
# openai_api_key → TF_VAR_openai_api_key로 전달

alert_email = ""
