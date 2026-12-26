########################################
# GHCR
########################################
resource "aws_security_group" "ghcr" {
  name        = "ghcr-image-pull"
  description = "Allows outbound docker image pulls"
  vpc_id      = aws_vpc.mini-moodle-aws.id

  egress {
    description = "Outbound https traffic for ghcr"
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

########################################
# Database
########################################
resource "aws_security_group" "database" {
  name        = "database"
  description = "Allows inbound database access"
  vpc_id      = aws_vpc.mini-moodle-aws.id

  ingress {
    description = "Inbound network traffic for database"
    from_port   = 5432
    to_port     = 5432
    protocol    = "tcp"
    security_groups = [aws_security_group.backend.id]
  }
}

########################################
# Backend
########################################
resource "aws_security_group" "backend" {
  name        = "backend"
  description = "Allows outbound database access"
  vpc_id      = aws_vpc.mini-moodle-aws.id

  egress {
    description = "Outbound network traffic for database"
    from_port   = 5432
    to_port     = 5432
    protocol    = "tcp"
    cidr_blocks = [var.vpc_cidr_block]
  }
}