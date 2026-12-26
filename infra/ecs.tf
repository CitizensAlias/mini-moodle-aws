########################################
# ECS - Elastic Container Service
# Orchestrates and manages Docker containers.
########################################
resource "aws_ecs_cluster" "mini-moodle-aws" {
  name = "cluster-mini-moodle-aws"
}

resource "aws_ecs_service" "backend" {
  name            = "backend-service"
  cluster         = aws_ecs_cluster.mini-moodle-aws.id
  task_definition = aws_ecs_task_definition.backend.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = [aws_subnet.mini-moodle-aws.id]
    security_groups  = [aws_security_group.ghcr.id, aws_security_group.backend.id]
    assign_public_ip = true
  }

  depends_on = [
    aws_route_table_association.mini-moodle-aws,
    aws_cloudwatch_log_group.backend_logs,
    aws_db_instance.postgres
  ]
}

resource "aws_ecs_service" "frontend" {
  name            = "frontend-service"
  cluster         = aws_ecs_cluster.mini-moodle-aws.id
  task_definition = aws_ecs_task_definition.backend.arn
  desired_count   = 1
  launch_type     = "FARGATE"

  network_configuration {
    subnets          = [aws_subnet.mini-moodle-aws.id]
    security_groups  = [aws_security_group.ghcr.id]
    assign_public_ip = true
  }

  depends_on = [
    aws_route_table_association.mini-moodle-aws,
    aws_cloudwatch_log_group.frontend_logs
  ]
}

########################################
# ECS Fargate
# Runs containers serverless without managing
# underlying EC2 containers.
########################################
resource "aws_ecs_task_definition" "backend" {
  family                   = "mini-moodle-aws"
  requires_compatibilities = ["FARGATE"]
  network_mode             = "awsvpc"
  cpu                      = "256"
  memory                   = "512"
  execution_role_arn       = "arn:aws:iam::${data.aws_caller_identity.current.account_id}:role/LabRole"

  container_definitions = jsonencode([{
    name      = "backend"
    image     = var.backend_image
    essential = true

    environment = [
      { name = "ADMIN_CREATION", value = var.admin_creation },
      { name = "ADMIN_USERNAME", value = var.admin_username },
      { name = "JWT_EXPIRATION", value = tostring(var.jwt_expiration) },
      { name = "HOST_DB", value = aws_db_instance.postgres.address },
      { name = "POSTGRES_DB", value = aws_db_instance.postgres.db_name }
    ]

    secrets = [
      {
        name      = "ADMIN_PASSWORD"
        valueFrom = aws_secretsmanager_secret.admin_password.arn
      },
      {
        name      = "JWT_SECRET"
        valueFrom = aws_secretsmanager_secret.jwt_secret.arn
      },
      {
        name      = "POSTGRES_PASSWORD",
        valueFrom = "${aws_db_instance.postgres.master_user_secret[0].secret_arn}:password::"
      }
    ]

    portMappings = [{
      containerPort = var.backend_port
      protocol      = "tcp"
    }]

    logConfiguration = {
      logDriver = "awslogs"

      options = {
        "awslogs-group"         = aws_cloudwatch_log_group.backend_logs.name
        "awslogs-region"        = var.aws_region
        "awslogs-stream-prefix" = "backend"
      }
    }
  }])
}
