# Sets the required version and provider to aws to run this project.
terraform {
  required_version = ">= 1.3.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }
}

# Connect to aws and use the specified region.
provider "aws" {
  region = var.aws_region
}