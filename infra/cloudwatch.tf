########################################
# Database
########################################
resource "aws_cloudwatch_log_group" "database_logs" {
  # Automatic mapping on this name
  name              = "/aws/rds/instance/${var.database_identifier}/postgresql"
  retention_in_days = 7
}


########################################
# Backend
########################################
resource "aws_cloudwatch_log_group" "backend_logs" {
  name              = "/ecs/backend"
  retention_in_days = 7
}


########################################
# Frontend
########################################
resource "aws_cloudwatch_log_group" "frontend_logs" {
  name              = "/ecs/frontend"
  retention_in_days = 7
}