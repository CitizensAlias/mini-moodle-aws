########################################
# ECS - Elastic Container Registry
# Store, share and deploy container images.
########################################
resource "aws_ecr_repository" "mini_moodle_aws_backend" {
  name                 = "mini-moodle-aws-backend"
  image_tag_mutability = "MUTABLE"
  force_delete         = true

  image_scanning_configuration {
    scan_on_push = true
  }

  encryption_configuration {
    encryption_type = "AES256"
  }
}

resource "aws_ecr_repository" "mini_moodle_aws_frontend" {
  name                 = "mini-moodle-aws-frontend"
  image_tag_mutability = "MUTABLE"
  force_delete         = true

  image_scanning_configuration {
    scan_on_push = true
  }

  encryption_configuration {
    encryption_type = "AES256"
  }
}

# Keeps only the last 10 pushed images
resource "aws_ecr_lifecycle_policy" "mini_moodle_aws" {
  for_each = {
    backend  = aws_ecr_repository.mini_moodle_aws_backend.name
    frontend = aws_ecr_repository.mini_moodle_aws_frontend.name
  }
  repository = each.value

  policy = jsonencode({
    rules = [
      {
        rulePriority = 1
        selection = {
          tagStatus   = "any"
          countType   = "imageCountMoreThan"
          countNumber = 10
        }
        action = {
          type = "expire"
        }
      }
    ]
  })
}


########################################
# ECS - Elastic Container Service
# Orchestrates and manages Docker containers.
########################################
resource "aws_ecs_cluster" "mini_moodle_aws" {
  name = "cluster-mini-moodle-aws"
}

resource "aws_ecs_service" "mini_moodle_aws" {
  name            = "mini-moodle-aws"
  cluster         = aws_ecs_cluster.mini_moodle_aws.id
  task_definition = aws_ecs_task_definition.mini_moodle_aws.arn
  desired_count   = var.desired_count
  launch_type     = "FARGATE"

  force_new_deployment = true

  # Prevents slow starting tasks from being killed.
  health_check_grace_period_seconds = 180

  # Spread tasks evenly across AZs
  availability_zone_rebalancing = "ENABLED"

  network_configuration {
    subnets          = [aws_subnet.mini_moodle_aws1.id, aws_subnet.mini_moodle_aws2.id]
    security_groups  = [aws_security_group.outbound_http.id, aws_security_group.backend_to_database.id, aws_security_group.ecs_task_from_and_to_load_balancer.id]
    assign_public_ip = true
  }

  load_balancer {
    target_group_arn = aws_lb_target_group.mini_moodle_aws.arn
    container_name   = "frontend-task"
    container_port   = var.frontend_port
  }

  depends_on = [
    aws_lb_listener.http,
    aws_route_table_association.mini_moodle_aws1,
    aws_route_table_association.mini_moodle_aws2,
    aws_cloudwatch_log_group.backend_logs,
    aws_db_instance.postgres
  ]

  tags = {
    Name = "mini-moodle-aws-service"
  }
}


########################################
# ECS Fargate
# Runs containers serverless without managing
# underlying EC2 containers.
########################################
resource "aws_ecs_task_definition" "mini_moodle_aws" {
  family                   = "mini-moodle-aws"
  requires_compatibilities = ["FARGATE"]
  network_mode             = "awsvpc"
  cpu                      = "1024"
  memory                   = "2048"

  # Pull images and write logs
  execution_role_arn = local.lab_role_arn

  # Used inside the container
  task_role_arn = local.lab_role_arn

  tags = {
    Name = "mini-moodle-aws-task"
  }

  container_definitions = jsonencode([
    {
      name      = "backend-task"
      image     = "${aws_ecr_repository.mini_moodle_aws_backend.repository_url}:latest"
      essential = true

      environment = [
        { name = "ADMIN_CREATION", value = var.admin_creation },
        { name = "ADMIN_USERNAME", value = var.admin_username },
        { name = "JWT_EXPIRATION", value = tostring(var.jwt_expiration) },
        { name = "HOST_DB", value = aws_db_instance.postgres.address },
        { name = "POSTGRES_DB", value = aws_db_instance.postgres.db_name },
        { name = "S3_BUCKET_NAME", value = var.bucket_name },
        { name = "S3_BUCKET_REGION", value = var.aws_region },
        { name = "S3_BUCKET_ACTIVE", value = var.bucket_active }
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
    },
    {
      name      = "frontend-task"
      image     = "${aws_ecr_repository.mini_moodle_aws_frontend.repository_url}:latest"
      essential = true

      environment = [
        { name = "ASPNETCORE_ENVIRONMENT", value = "Development" },
        { name = "BACKEND_API_URL", value = "http://localhost:${var.backend_port}" }
      ]

      portMappings = [{
        containerPort = var.frontend_port
        protocol      = "tcp"
      }]

      logConfiguration = {
        logDriver = "awslogs"

        options = {
          "awslogs-group"         = aws_cloudwatch_log_group.frontend_logs.name
          "awslogs-region"        = var.aws_region
          "awslogs-stream-prefix" = "frontend"
        }
      }
    }
  ])
}
