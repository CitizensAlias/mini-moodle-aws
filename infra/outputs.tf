########################################
# Network
########################################
output "database_log_path" {
  description = "Path of the database logs."
  value       = aws_cloudwatch_log_group.database_logs.name
}

output "backend_log_path" {
  description = "Path of the backend logs."
  value       = aws_cloudwatch_log_group.backend_logs.name
}

output "frontend_log_path" {
  description = "Path of the frontend logs."
  value       = aws_cloudwatch_log_group.frontend_logs.name
}


########################################
# Database
########################################
output "database_address" {
  description = "Full database address - will be added in the environment of the application"
  value       = aws_db_instance.postgres.address
}

output "database_name" {
  description = "Database name - will be added in the environment of the application"
  value       = aws_db_instance.postgres.db_name
}


########################################
# ECS
########################################
output "ecs_cluster_name" {
  description = "Name of the ecs cluster"
  value       = aws_ecs_cluster.mini-moodle-aws.name
}

output "backend_id" {
  description = "ID of the backend service"
  value       = aws_ecs_service.backend.id
}

output "backend_task_id" {
  description = "ID of the backend task"
  value       = aws_ecs_task_definition.backend.id
}


########################################
# Network
########################################
output "vpc_id" {
  description = "ID of the application VPC"
  value       = aws_vpc.mini-moodle-aws.id
}

output "public_subnet_id" {
  description = "ID of the public subnet"
  value       = aws_subnet.mini-moodle-aws.id
}

output "subnet_availability_zone" {
  description = "Availability zone containing the subnet"
  value       = aws_subnet.mini-moodle-aws.availability_zone
}

output "internet_gateway_id" {
  description = "ID of the VPC internet gateway"
  value       = aws_internet_gateway.mini-moodle-aws.id
}

output "public_route_table_id" {
  description = "ID of the public route table"
  value       = aws_route_table.mini-moodle-aws.id
}


########################################
# Security
########################################
output "ghcr_security_id" {
  description = "ID of the ghcr security group"
  value       = aws_security_group.ghcr.id
}

output "database_from_backend_security_id" {
  description = "ID of the database-from-backend security group"
  value       = aws_security_group.database-from-backend.id
}

output "backend_to_database_security_id" {
  description = "ID of the backend-to-database security group"
  value       = aws_security_group.backend-to-database.id
}