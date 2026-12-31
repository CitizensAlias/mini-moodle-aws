########################################
# Load balancer
########################################
output "load_balancer" {
  description = "Id of the application load balancer"
  value       = aws_lb.mini_moodle_aws.id
}

output "frontend_url" {
  description = "URL to call in the browser to open the frontend"
  value       = "http://${aws_lb.mini_moodle_aws.dns_name}"
}


########################################
# Cloudwatch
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
# S3 Bucket
########################################
output "s3_bucket" {
  description = "Id of the S3 bucket"
  value       = terraform_data.mini_moodle_aws_bucket.id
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
  value       = aws_ecs_cluster.mini_moodle_aws.name
}

output "mini_moodle_aws_id" {
  description = "ID of the mini-moodle-aws service"
  value       = aws_ecs_service.mini_moodle_aws.id
}

output "mini_moodle_aws_task_id" {
  description = "ID of the mini-moodle-aws task"
  value       = aws_ecs_task_definition.mini_moodle_aws.id
}


########################################
# Network
########################################
output "vpc_id" {
  description = "ID of the application VPC"
  value       = aws_vpc.mini_moodle_aws.id
}

output "load_balancer_subnet_id1" {
  description = "ID of the first load balancer subnet"
  value       = aws_subnet.load_balancer1.id
}

output "load_balancer_subnet_availability_zone1" {
  description = "Availability zone containing the first load balancer subnet"
  value       = aws_subnet.load_balancer1.availability_zone
}

output "load_balancer_subnet_id2" {
  description = "ID of the second load balancer subnet"
  value       = aws_subnet.load_balancer2.id
}

output "load_balancer_subnet_availability_zone2" {
  description = "Availability zone containing the second load balancer subnet"
  value       = aws_subnet.load_balancer2.availability_zone
}

output "mini_moodle_aws_subnet_id1" {
  description = "ID of the first application subnet"
  value       = aws_subnet.mini_moodle_aws1.id
}

output "mini_moodle_aws_subnet_availability_zone1" {
  description = "Availability zone containing the first application subnet"
  value       = aws_subnet.mini_moodle_aws1.availability_zone
}

output "mini_moodle_aws_subnet_id2" {
  description = "ID of the second application subnet"
  value       = aws_subnet.mini_moodle_aws2.id
}

output "mini_moodle_aws_subnet_availability_zone2" {
  description = "Availability zone containing the second application subnet"
  value       = aws_subnet.mini_moodle_aws2.availability_zone
}

output "database_subnet_id1" {
  description = "ID of the first database subnet"
  value       = aws_subnet.database1.id
}

output "database_subnet_availability_zone1" {
  description = "Availability zone containing the first database subnet"
  value       = aws_subnet.database1.availability_zone
}

output "database_subnet_id2" {
  description = "ID of the second database subnet"
  value       = aws_subnet.database2.id
}

output "database_subnet_availability_zone2" {
  description = "Availability zone containing the second database subnet"
  value       = aws_subnet.database2.availability_zone
}

output "internet_gateway_id" {
  description = "ID of the VPC internet gateway"
  value       = aws_internet_gateway.mini_moodle_aws.id
}

output "route_table_id" {
  description = "ID of the route table with the internet gateway route"
  value       = aws_route_table.mini_moodle_aws.id
}


########################################
# Security
########################################
output "load_balancer_security_id" {
  description = "ID of the application load balancer security group"
  value       = aws_security_group.mini_moodle_aws_alb.id
}

output "outbound_http" {
  description = "ID of the outbound-http security group"
  value       = aws_security_group.outbound_http.id
}

output "database_from_backend_security_id" {
  description = "ID of the database-from-backend security group"
  value       = aws_security_group.database_from_backend.id
}

output "backend_to_database_security_id" {
  description = "ID of the backend-to-database security group"
  value       = aws_security_group.backend_to_database.id
}