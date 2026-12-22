########################################
# General configuration
########################################
variable "aws_region" {
  description = "All instances, etc. will be hosted inside the us (student account restrictions)."
  type = string
  default = "us-east-1"
}

variable "instance_class" {
  description = "Type of computing ressource - reduced to a minimum since this is just an example project."
  type = string
  default = "db.t3.micro"
}