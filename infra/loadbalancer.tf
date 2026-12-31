########################################
# Loadbalancer
########################################
resource "aws_lb" "mini_moodle_aws" {
  name               = "mini-moodle-aws-alb"
  load_balancer_type = "application"
  internal           = false
  subnets            = [aws_subnet.load_balancer1.id, aws_subnet.load_balancer2.id]
  security_groups    = [aws_security_group.mini_moodle_aws_alb.id]
  depends_on         = [aws_internet_gateway.mini_moodle_aws]
}

resource "aws_lb_target_group" "mini_moodle_aws" {
  name        = "mini-moodle-aws-targets"
  port        = var.frontend_port
  protocol    = "HTTP"
  vpc_id      = aws_vpc.mini_moodle_aws.id
  target_type = "ip"

  health_check {
    path = "/"
  }

  stickiness {
    type            = "lb_cookie"
    enabled         = true
    cookie_duration = 3600 # 1 hour
  }
}

resource "aws_lb_listener" "http" {
  load_balancer_arn = aws_lb.mini_moodle_aws.arn
  port              = 80
  protocol          = "HTTP"

  default_action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.mini_moodle_aws.arn
  }
}