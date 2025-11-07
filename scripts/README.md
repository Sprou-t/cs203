# AWS Secrets Manager Integration

This directory contains scripts for managing secrets in AWS Secrets Manager.

## Setup

### 1. Configure AWS CLI

```bash
aws configure
# Enter your AWS credentials when prompted
```

### 2. Verify Permissions

Ensure your IAM user/role has these permissions:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "secretsmanager:CreateSecret",
        "secretsmanager:DescribeSecret",
        "secretsmanager:GetSecretValue",
        "secretsmanager:PutSecretValue",
        "secretsmanager:ListSecrets"
      ],
      "Resource": "arn:aws:secretsmanager:ap-southeast-1:*:secret:cs203/*"
    }
  ]
}
```

## Syncing Secrets

### Production Environment

```bash
# Syncs root .env file to cs203/prod/* in AWS Secrets Manager
chmod +x scripts/sync-secrets.sh
./scripts/sync-secrets.sh prod
```

### Development Environment

```bash
# Create .env.dev first, then:
./scripts/sync-secrets.sh dev
```

### Staging Environment

```bash
# Create .env.staging first, then:
./scripts/sync-secrets.sh staging
```

## Secret Naming Convention

Secrets are stored with the pattern: `cs203/{environment}/{KEY}`

Examples:

- `cs203/prod/DB_HOST`
- `cs203/prod/JWT_SECRET`
- `cs203/prod/CLERK_SECRET_KEY`
- `cs203/dev/DB_HOST`

## Viewing Secrets

AWS Console:
https://console.aws.amazon.com/secretsmanager/home?region=ap-southeast-1

AWS CLI:

```bash
# List all cs203 secrets
aws secretsmanager list-secrets --region ap-southeast-1 --filters Key=name,Values=cs203/

# Get a specific secret value
aws secretsmanager get-secret-value --secret-id cs203/prod/DB_HOST --region ap-southeast-1
```

## Security Notes

1. **Never commit `.env` files to git** - they're in `.gitignore`
2. **Rotate secrets regularly** - especially for production
3. **Use least privilege** - grant only necessary permissions
4. **Audit access** - monitor who accesses secrets via CloudTrail
