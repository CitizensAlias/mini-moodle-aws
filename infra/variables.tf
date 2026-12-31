########################################
# General configuration
########################################
variable "aws_region" {
  description = "All instances, etc. will be hosted inside the us (student account restrictions)."
  type        = string
  default     = "us-east-1"
}

variable "instance_class" {
  description = "Type of computing ressource - reduced to a minimum since this is just an example project."
  type        = string
  default     = "db.t3.micro"
}

data "aws_caller_identity" "current" {}

locals {
  lab_role_arn = "arn:aws:iam::${data.aws_caller_identity.current.account_id}:role/LabRole"
}

########################################
# Networking variables
########################################
variable "vpc_cidr_block" {
  description = "VPC CIDR block"
  type        = string
  default     = "10.0.0.0/16"
}

variable "load_balancer_cidr_block1" {
  description = "Load balancer CIDR block public subnet 1"
  type        = string
  default     = "10.0.1.0/24"
}

variable "load_balancer_cidr_block2" {
  description = "Load balancer CIDR block public subnet 2"
  type        = string
  default     = "10.0.2.0/24"
}

variable "mini_moodle_aws_cidr_block1" {
  description = "Application CIDR block private subnet 1"
  type        = string
  default     = "10.0.3.0/24"
}

variable "mini_moodle_aws_cidr_block2" {
  description = "Application CIDR block private subnet 2"
  type        = string
  default     = "10.0.4.0/24"
}

variable "database_cidr_block1" {
  description = "Database CIDR block private subnet 1"
  type        = string
  default     = "10.0.5.0/24"
}

variable "database_cidr_block2" {
  description = "Database CIDR block private subnet 2"
  type        = string
  default     = "10.0.6.0/24"
}


########################################
# Database variables
########################################
variable "database_identifier" {
  description = "Unique identifier for the database."
  type        = string
  default     = "postgres"
}

variable "postgres_version" {
  description = "PostgresSQL version"
  type        = string
  default     = "18"
}

variable "database_allocated_storage" {
  description = "Storage size for the database instance in GB (20GB is required minimum)"
  type        = number
  default     = 20
}

variable "database_name" {
  description = "Name of the database"
  type        = string
  default     = "postgres"
}

variable "database_username" {
  description = "Username of the database"
  type        = string
  default     = "postgres"
}

variable "database_port" {
  description = "Database access port"
  type        = number
  default     = 5432
}


########################################
# S3 variables
########################################
variable "bucket_name" {
  description = "Name of the S3-Bucket"
  type        = string
  default     = "bucket"
}

variable "bucket_active" {
  description = "If active the files will be saved in the s3-bucket otherwise in the db."
  type        = string
  default     = "true"
}


########################################
# Backend configuration
########################################
variable "backend_image" {
  description = "Full GHCR image, including tag"
  type        = string
  default     = "ghcr.io/citizensalias/mini-moodle-aws-backend:latest"
}

variable "backend_port" {
  description = "Backend access port"
  type        = number
  default     = 8080
}

variable "admin_creation" {
  description = "Should an admin account be created on startup?"
  type        = string
  default     = true
}

variable "admin_username" {
  description = "Application admin username"
  type        = string
  default     = "admin"
}

variable "admin_password" {
  description = "Application admin password"
  type        = string
  sensitive   = true
}

variable "jwt_secret" {
  description = "Application jwt secret"
  type        = string
  sensitive   = true
}

variable "jwt_expiration" {
  description = "Application jwt secret"
  type        = number
  default     = 9000
}


########################################
# Frontend configuration
########################################
variable "frontend_image" {
  description = "Full GHCR image, including tag"
  type        = string
  default     = "ghcr.io/citizensalias/mini-moodle-aws-frontend:latest"
}

variable "frontend_port" {
  description = "Frontend access port"
  type        = number
  default     = 5000
}