########################################
# Database - RDS - Postgres
########################################
resource "database_instance" "postgres" {
  identifier = var.database_identifier

  engine         = "postgres"
  engine_version = var.postgres_version
  instance_class = var.instance_class

  allocated_storage = var.database_allocated_storage
  storage_type      = "gp3"

  db_name  = var.database_name
  username = var.database_username
  password = var.database_password

  publicly_accessible = false
  skip_final_snapshot = true
}