########################################
# VPC
########################################
data "aws_availability_zones" "available" {
  state = "available"
}

# Logically isolated network for the application
resource "aws_vpc" "mini-moodle-aws" {
  cidr_block           = var.vpc_cidr_block
  enable_dns_support   = true
  enable_dns_hostnames = true

  tags = {
    Name = "mini-moodle-aws-vpc"
  }
}

########################################
# Public subnet for the application
########################################
resource "aws_subnet" "mini-moodle-aws" {
  vpc_id                  = aws_vpc.mini-moodle-aws.id
  cidr_block              = var.mini_moodle_aws_cidr_block
  availability_zone       = data.aws_availability_zones.available.names[0]
  map_public_ip_on_launch = true

  tags = {
    Name = "mini-moodle-aws-subnet"
  }
}

# Internet gateway for the vpc of the application.
resource "aws_internet_gateway" "mini-moodle-aws" {
  vpc_id = aws_vpc.mini-moodle-aws.id
}

# Rout table associated with the application vpc.
resource "aws_route_table" "mini-moodle-aws" {
  vpc_id = aws_vpc.mini-moodle-aws.id

  route {
    cidr_block = "0.0.0.0/0"
    gateway_id = aws_internet_gateway.mini-moodle-aws.id
  }

  tags = {
    Name = "mini-moodle-aws-route-table"
  }
}

# Associate the route table with the application subnect.
resource "aws_route_table_association" "mini-moodle-aws" {
  subnet_id      = aws_subnet.mini-moodle-aws.id
  route_table_id = aws_route_table.mini-moodle-aws.id

  tags = {
    Name = "mini-moodle-aws-route-table-association"
  }
}

########################################
# Private subnet for the database
########################################
resource "aws_subnet" "database1" {
  vpc_id                  = aws_vpc.mini-moodle-aws.id
  cidr_block              = var.database_cidr_block1
  availability_zone       = data.aws_availability_zones.available.names[0]
  map_public_ip_on_launch = false

  tags = {
    Name = "database1-subnet"
  }
}

resource "aws_subnet" "database2" {
  vpc_id                  = aws_vpc.mini-moodle-aws.id
  cidr_block              = var.database_cidr_block2
  availability_zone       = data.aws_availability_zones.available.names[1]
  map_public_ip_on_launch = false

  tags = {
    Name = "database2-subnet"
  }
}

resource "aws_db_subnet_group" "database" {
  subnet_ids = [
    aws_subnet.database1.id,
    aws_subnet.database2.id
  ]

  tags = {
    Name = "database-subnet-group"
  }
}