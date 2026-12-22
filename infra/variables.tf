########################################
# General configuration
########################################
variable "aws_region" {
  description = "All instances, etc. will be hosted inside europe."
  type = string
  default = "eu-central-1"
}

variable "instance_class" {
  description = "Type of computing ressource - reduced to a minimum since this is just an example project."
  type = string
  default = "db.t3.micro"
}

########################################
# Database variables
########################################
variable "database_identifier" {
  description = "Unique identifier for the database."
  type = string
  default = "postgres"
}

variable "postgres_version" {
  description = "PostgresSQL version"
  type = string
  default = "19"
}

variable "database_allocated_storage" {
  description = "Storage size for the database instance in GB"
  type = number
  default = 5
}

variable "database_name" {
  description = "Name of the database"
  type = number
  default = 5
}
