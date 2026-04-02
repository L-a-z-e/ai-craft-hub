# ALB 모듈 — Application Load Balancer + Target Groups + Listener Rules

# ============================================================
# ALB
# ============================================================
resource "aws_lb" "main" {
  name               = "${var.project}-${var.environment}-alb"
  internal           = false
  load_balancer_type = "application"
  security_groups    = [var.alb_security_group_id]
  subnets            = var.public_subnet_ids

  enable_deletion_protection = var.enable_deletion_protection

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-alb"
  })
}

# ============================================================
# Target Groups
# ============================================================

# API 서비스 (Spring Boot, 8080)
resource "aws_lb_target_group" "api" {
  name        = "${var.project}-${var.environment}-api"
  port        = 8080
  protocol    = "HTTP"
  vpc_id      = var.vpc_id
  target_type = "ip"

  health_check {
    enabled             = true
    path                = "/actuator/health"
    port                = "traffic-port"
    protocol            = "HTTP"
    healthy_threshold   = 3
    unhealthy_threshold = 3
    timeout             = 10
    interval            = 30
    matcher             = "200"
  }

  deregistration_delay = 30

  tags = merge(var.tags, {
    Name    = "${var.project}-${var.environment}-api-tg"
    Service = "api"
  })
}

# AI Service (FastAPI, 8000)
resource "aws_lb_target_group" "ai_service" {
  name        = "${var.project}-${var.environment}-ai"
  port        = 8000
  protocol    = "HTTP"
  vpc_id      = var.vpc_id
  target_type = "ip"

  health_check {
    enabled             = true
    path                = "/api/v1/health"
    port                = "traffic-port"
    protocol            = "HTTP"
    healthy_threshold   = 3
    unhealthy_threshold = 3
    timeout             = 10
    interval            = 30
    matcher             = "200"
  }

  deregistration_delay = 30

  tags = merge(var.tags, {
    Name    = "${var.project}-${var.environment}-ai-tg"
    Service = "ai-service"
  })
}

# Web (Next.js, 3000)
resource "aws_lb_target_group" "web" {
  name        = "${var.project}-${var.environment}-web"
  port        = 3000
  protocol    = "HTTP"
  vpc_id      = var.vpc_id
  target_type = "ip"

  health_check {
    enabled             = true
    path                = "/"
    port                = "traffic-port"
    protocol            = "HTTP"
    healthy_threshold   = 3
    unhealthy_threshold = 3
    timeout             = 10
    interval            = 30
    matcher             = "200"
  }

  deregistration_delay = 30

  tags = merge(var.tags, {
    Name    = "${var.project}-${var.environment}-web-tg"
    Service = "web"
  })
}

# ============================================================
# HTTPS Listener (메인)
# ============================================================
resource "aws_lb_listener" "https" {
  load_balancer_arn = aws_lb.main.arn
  port              = 443
  protocol          = "HTTPS"
  ssl_policy        = "ELBSecurityPolicy-TLS13-1-2-2021-06"
  certificate_arn   = var.acm_certificate_arn

  # 기본 액션: web으로 라우팅
  default_action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.web.arn
  }

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-https-listener"
  })
}

# HTTP → HTTPS 리다이렉트
resource "aws_lb_listener" "http_redirect" {
  load_balancer_arn = aws_lb.main.arn
  port              = 80
  protocol          = "HTTP"

  default_action {
    type = "redirect"

    redirect {
      port        = "443"
      protocol    = "HTTPS"
      status_code = "HTTP_301"
    }
  }

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-http-redirect"
  })
}

# ============================================================
# Listener Rules — Path-based Routing
# ============================================================

# /api/v1/* → API 서비스
resource "aws_lb_listener_rule" "api" {
  listener_arn = aws_lb_listener.https.arn
  priority     = 100

  action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.api.arn
  }

  condition {
    path_pattern {
      values = ["/api/v1/*"]
    }
  }

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-api-rule"
  })
}

# actuator는 외부 노출하지 않음 — ECS 내부 헬스체크만 사용

# /ai/api/* → AI Service
resource "aws_lb_listener_rule" "ai_service" {
  listener_arn = aws_lb_listener.https.arn
  priority     = 200

  action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.ai_service.arn
  }

  condition {
    path_pattern {
      values = ["/ai/api/*"]
    }
  }

  tags = merge(var.tags, {
    Name = "${var.project}-${var.environment}-ai-rule"
  })
}

# /* → Web (기본, HTTPS listener의 default_action으로 처리됨)
