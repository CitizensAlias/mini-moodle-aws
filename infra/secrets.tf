########################################
# General
########################################
resource "aws_kms_key" "secrets" {
  description         = "KMS key for secrets"
  enable_key_rotation = true
}


########################################
# Backend
########################################
resource "aws_secretsmanager_secret" "admin_password" {
  name                    = "admin-password"
  recovery_window_in_days = 0
  kms_key_id              = aws_kms_key.secrets.arn
}

resource "aws_secretsmanager_secret_version" "admin_password" {
  secret_id     = aws_secretsmanager_secret.admin_password.id
  secret_string = var.admin_password
}

resource "aws_secretsmanager_secret" "jwt_secret" {
  name                    = "jwt-secret"
  recovery_window_in_days = 0
  kms_key_id              = aws_kms_key.secrets.arn
}

resource "aws_secretsmanager_secret_version" "jwt_secret" {
  secret_id     = aws_secretsmanager_secret.jwt_secret.id
  secret_string = var.jwt_secret
}