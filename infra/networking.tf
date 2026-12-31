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
# Public subnets for the load balancer
########################################
resource "aws_subnet" "load-balancer1" {
  vpc_id                  = aws_vpc.mini-moodle-aws.id
  cidr_block              = var.load_balancer_cidr_block1
  availability_zone       = data.aws_availability_zones.available.names[0]
  map_public_ip_on_launch = true

  tags = {
    Name = "load-balancer-subnet1"
  }
}

resource "aws_subnet" "load-balancer2" {
  vpc_id                  = aws_vpc.mini-moodle-aws.id
  cidr_block              = var.load_balancer_cidr_block2
  availability_zone       = data.aws_availability_zones.available.names[1]
  map_public_ip_on_launch = true

  tags = {
    Name = "load-balancer-subnet2"
  }
}


########################################
# Private subnet for the application (ECS)
########################################
resource "aws_subnet" "mini-moodle-aws1" {
  vpc_id                  = aws_vpc.mini-moodle-aws.id
  cidr_block              = var.mini_moodle_aws_cidr_block1
  availability_zone       = data.aws_availability_zones.available.names[0]
  map_public_ip_on_launch = false

  tags = {
    Name = "mini-moodle-aws1-subnet"
  }
}

resource "aws_subnet" "mini-moodle-aws2" {
  vpc_id                  = aws_vpc.mini-moodle-aws.id
  cidr_block              = var.mini_moodle_aws_cidr_block2
  availability_zone       = data.aws_availability_zones.available.names[1]
  map_public_ip_on_launch = false

  tags = {
    Name = "mini-moodle-aws2-subnet"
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
  name = "database-subnet-group"
  subnet_ids = [
    aws_subnet.database1.id,
    aws_subnet.database2.id
  ]
}


########################################
# Internet gateway
########################################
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

# Associate the route table with the load-balancer subnects.
resource "aws_route_table_association" "load-balancer1" {
  subnet_id      = aws_subnet.load-balancer1.id
  route_table_id = aws_route_table.mini-moodle-aws.id
}

resource "aws_route_table_association" "load-balancer2" {
  subnet_id      = aws_subnet.load-balancer2.id
  route_table_id = aws_route_table.mini-moodle-aws.id
}

# Associate the route table with the application subnects.
resource "aws_route_table_association" "mini-moodle-aws1" {
  subnet_id      = aws_subnet.mini-moodle-aws1.id
  route_table_id = aws_route_table.mini-moodle-aws.id
}

resource "aws_route_table_association" "mini-moodle-aws2" {
  subnet_id      = aws_subnet.mini-moodle-aws2.id
  route_table_id = aws_route_table.mini-moodle-aws.id
}