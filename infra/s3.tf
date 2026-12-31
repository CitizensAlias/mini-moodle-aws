########################################
# S3 - Bucket
########################################
# Create bucket via CLI since a normal ressource causes error 
# on repeated plan. 
resource "terraform_data" "mini_moodle_aws_bucket" {
  input            = var.bucket_name
  triggers_replace = [var.bucket_name, var.aws_region]
  provisioner "local-exec" {
    command = "aws s3api create-bucket --bucket ${var.bucket_name} --region ${var.aws_region}"
  }
}

locals {
  bucket_name = terraform_data.mini_moodle_aws_bucket.output
  bucket_arn  = "arn:aws:s3:::${terraform_data.mini_moodle_aws_bucket.output}"
}

# Block public access to the bucket.
resource "aws_s3_bucket_public_access_block" "mini_moodle_aws" {
  bucket = local.bucket_name

  # Blocks new public access control list.
  block_public_acls = true
  # Ignores existing public access control list.
  ignore_public_acls = true
  # Blocks public bucket policies.
  block_public_policy = true
  # Restricts access when a bucket makes it public.
  restrict_public_buckets = true
}

# Enables versioning - overwriting or deleting can be restored.
resource "aws_s3_bucket_versioning" "mini_moodle_aws" {
  bucket = local.bucket_name

  versioning_configuration {
    status = "Enabled"
  }
}

# Encrypts the saved files.
resource "aws_s3_bucket_server_side_encryption_configuration" "mini_moodle_aws" {
  bucket = local.bucket_name

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

resource "aws_s3_bucket_lifecycle_configuration" "mini_moodle_aws" {
  bucket = local.bucket_name

  rule {
    id     = "mini-moodle-aws-files"
    status = "Enabled"

    filter {
      prefix = "files/"
    }

    transition {
      days          = 90
      storage_class = "GLACIER_IR"
    }

    expiration {
      days = 365
    }
  }
}

resource "aws_s3_bucket_policy" "mini_moodle_aws" {
  bucket = local.bucket_name

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      # Allow listing of buckets.
      {
        Sid    = "AllowBackendList"
        Effect = "Allow"
        Principal = {
          AWS = local.lab_role_arn
        }
        Action = [
          "s3:ListBucket"
        ]
        Resource = local.bucket_arn
      },
      # Allow necessary backend-service actions.
      {
        Sid    = "AllowBackendObjectAccess"
        Effect = "Allow"
        Principal = {
          AWS = local.lab_role_arn
        }
        Action = [
          "s3:GetObject",
          "s3:PutObject",
          "s3:DeleteObject"
        ]
        Resource = "${local.bucket_arn}/*"
      },
      # Deny all request not using https.
      {
        Sid       = "DenyInsecureTransport"
        Effect    = "Deny"
        Principal = "*"
        Action    = "s3:*"
        Resource = [
          local.bucket_arn,
          "${local.bucket_arn}/*"
        ]
        Condition = {
          Bool = {
            "aws:SecureTransport" = "false"
          }
        }
      }
    ]
  })
}