########################################
# Networking
########################################

data "aws_availability_zones" "available" {
  state = "available"
}

# Logically isolated network for the application
resource "aws_vpc" "mini-moodle-aws" {
  cidr_block = "10.0.0.0/16"

  enable_dns_support   = true
  enable_dns_hostnames = true
}

# Public subnet for the application
resource "aws_subnet" "mini-moodle-aws" {
  vpc_id     = aws_vpc.mini-moodle-aws.id
  cidr_block = "10.0.1.0/24"

  availability_zone = data.aws_availability_zones.available.names[0]

  map_public_ip_on_launch = true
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
}

# Associate the route table with the application subnect.
resource "aws_route_table_association" "mini-moodle-aws" {
  subnet_id      = aws_subnet.mini-moodle-aws.id
  route_table_id = aws_route_table.mini-moodle-aws.id
}