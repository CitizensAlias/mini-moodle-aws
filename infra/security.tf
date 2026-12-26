########################################
# GHCR
########################################
resource "aws_security_group" "ghcr" {
  name        = "ghcr-image-pull"
  description = "Allows outbound docker image pulls"
  vpc_id      = aws_vpc.mini-moodle-aws.id

  egress {
    description = "Outbound https traffic for ghcr"
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }
}