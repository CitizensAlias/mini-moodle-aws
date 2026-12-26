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

########################################
# Frontend configuration
########################################
variable "frontend_image" {
  description = "Full GHCR image, including tag"
  type        = string
  default     = "ghcr.io/citizensalias/mini-moodle-aws-frontend:latest"
}