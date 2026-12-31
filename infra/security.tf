########################################
# Loadbalancer
########################################
resource "aws_security_group" "mini-moodle-aws-alb" {
  name   = "mini-moodle-aws-alb"
  vpc_id = aws_vpc.mini-moodle-aws.id

  ingress {
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}


########################################
# GHCR
########################################
resource "aws_security_group" "ghcr" {
  name        = "ghcr-image-security-group"
  description = "Allows outbound docker image pulls from ghcr"
  vpc_id      = aws_vpc.mini-moodle-aws.id

  egress {
    description = "Outbound https traffic to ghcr"
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"
    # No static IP available - therefor we need to allow everything for now.
    cidr_blocks = ["0.0.0.0/0"]
  }
}


########################################
# Database
########################################
resource "aws_security_group" "database-from-backend" {
  name        = "database-from-backend--security-group"
  description = "Allows inbound database access"
  vpc_id      = aws_vpc.mini-moodle-aws.id

  ingress {
    description     = "Inbound network traffic for database from the backend"
    from_port       = var.database_port
    to_port         = var.database_port
    protocol        = "tcp"
    security_groups = [aws_security_group.backend-to-database.id]
  }
}


########################################
# Backend
########################################
resource "aws_security_group" "backend-to-database" {
  name        = "backend-to-database-security-group"
  description = "Allows outbound database access from the backend"
  vpc_id      = aws_vpc.mini-moodle-aws.id

  egress {
    description = "Outbound network traffic to the database"
    from_port   = var.database_port
    to_port     = var.database_port
    protocol    = "tcp"
    cidr_blocks = [var.vpc_cidr_block]
  }
}

########################################
# Frontend
########################################
resource "aws_security_group" "ecs-task-from-and-to-load-balancer" {
  name        = "ecs-task-from-and-to-load-balancer"
  description = "Allows inbound and outbound access to the frontend in the ecs task."
  vpc_id      = aws_vpc.mini-moodle-aws.id

  ingress {
    description = "Inbound network traffic from the load balancer"
    from_port   = var.frontend_port
    to_port     = var.frontend_port
    protocol    = "tcp"
    cidr_blocks = [var.vpc_cidr_block]
  }

  egress {
    description = "Outbound network traffic to the load balancer"
    from_port   = var.frontend_port
    to_port     = var.frontend_port
    protocol    = "tcp"
    cidr_blocks = [var.vpc_cidr_block]
  }
}