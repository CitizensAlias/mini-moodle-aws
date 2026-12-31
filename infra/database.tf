########################################
# Database - RDS - Postgres
########################################
resource "aws_db_instance" "postgres" {
  identifier = var.database_identifier

  engine         = "postgres"
  engine_version = var.postgres_version
  instance_class = var.instance_class

  allocated_storage = var.database_allocated_storage
  storage_type      = "gp3"

  db_name                     = var.database_name
  username                    = var.database_username
  manage_master_user_password = true

  publicly_accessible = false
  skip_final_snapshot = true

  db_subnet_group_name   = aws_db_subnet_group.database.name
  vpc_security_group_ids = [aws_security_group.database_from_backend.id]
  multi_az               = true

  backup_retention_period = 7
  backup_window           = "00:00-00:30"

  iam_database_authentication_enabled = true
  apply_immediately                   = true

  enabled_cloudwatch_logs_exports = [
    "postgresql"
  ]

  depends_on = [
    aws_cloudwatch_log_group.database_logs
  ]

  tags = {
    Name = "postgres"
  }
}