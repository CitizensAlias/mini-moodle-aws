# ECR repository URL
output "ecr_repository_url_backend" {
  value = aws_ecr_repository.backend.repository_url
}

output "ecr_repository_url_frontend" {
  value = aws_ecr_repository.frontend.repository_url
}