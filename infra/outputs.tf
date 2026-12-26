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
# Database
########################################
output "database_address" {
  value = aws_db_instance.postgres.address
}

output "database_name" {
  value = aws_db_instance.postgres.db_name
}