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
    from_port       = 5432
    to_port         = 5432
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
    description = "Outbound network traffic for database"
    from_port   = 5432
    to_port     = 5432
    protocol    = "tcp"
    cidr_blocks = [var.vpc_cidr_block]
  }
}