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