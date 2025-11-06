# AWS Secrets Manager Sync Guide

This guide explains how to sync environment variables from `.env` files to AWS Secrets Manager for the CS203 project.

## Table of Contents

- [Overview](#overview)
- [Prerequisites](#prerequisites)
- [IAM User Setup](#iam-user-setup)
- [AWS CLI Installation](#aws-cli-installation)
- [Running the Sync Script](#running-the-sync-script)
- [Troubleshooting](#troubleshooting)
- [FAQ](#faq)

---

## Overview

The `sync-secrets.sh` script automates syncing environment variables to AWS Secrets Manager. This allows:

- ✅ Secure storage of production credentials
- ✅ ECS tasks to retrieve secrets at runtime
- ✅ Team members to update secrets without AWS Console access
- ✅ Version history of secret changes

**Secret Naming Convention:** `cs203/{environment}/{KEY}`

- Example: `cs203/prod/DB_HOST`, `cs203/dev/JWT_SECRET`

---

## Prerequisites

### 1. AWS Account Access

You need an **IAM user** with appropriate permissions. Ask the AWS account administrator to:

1. Create an IAM user for you (or use existing)
2. Attach the required IAM policy (see [IAM User Setup](#iam-user-setup))
3. Generate **Access Keys** (Access Key ID + Secret Access Key)

### 2. Required Tools

- **Bash shell** (Git Bash on Windows, Terminal on Mac/Linux)
- **AWS CLI v2** (see [Installation](#aws-cli-installation))
- **Git** (to clone the repository)

---

## IAM User Setup

### Required IAM Permissions

Your IAM user needs the following permissions. Ask your AWS administrator to attach this policy:

#### Option 1: Attach Existing AWS Managed Policy

Attach the AWS managed policy: **`SecretsManagerReadWrite`**

This provides full access to Secrets Manager.

#### Option 2: Custom Minimal Policy (Recommended)

Create a custom IAM policy with minimal permissions for CS203 secrets only:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "CS203SecretsSync",
      "Effect": "Allow",
      "Action": [
        "secretsmanager:CreateSecret",
        "secretsmanager:DescribeSecret",
        "secretsmanager:PutSecretValue",
        "secretsmanager:GetSecretValue",
        "secretsmanager:ListSecrets"
      ],
      "Resource": ["arn:aws:secretsmanager:ap-southeast-1:*:secret:cs203/*"]
    },
    {
      "Sid": "ListAllSecrets",
      "Effect": "Allow",
      "Action": "secretsmanager:ListSecrets",
      "Resource": "*"
    }
  ]
}
```

### Getting Your Access Keys

1. Your AWS administrator will provide:

   - **AWS Access Key ID** (e.g., `AKIAIOSFODNN7EXAMPLE`)
   - **AWS Secret Access Key** (e.g., `wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY`)

2. **⚠️ SECURITY WARNING:**
   - Never commit these keys to Git
   - Never share them in Slack/email
   - Store them securely (password manager)
   - If compromised, rotate immediately

---

## AWS CLI Installation

### Windows (Git Bash)

1. **Download AWS CLI v2 installer:**

   - Visit: https://aws.amazon.com/cli/
   - Download: `AWSCLIV2.msi`

2. **Run the installer:**

   - Double-click `AWSCLIV2.msi`
   - Follow installation wizard
   - Use default installation path

3. **Verify installation:**
   ```bash
   aws --version
   # Expected output: aws-cli/2.x.x ...
   ```

### macOS

```bash
# Install using Homebrew
brew install awscli

# Verify installation
aws --version
```

### Linux (Ubuntu/Debian)

```bash
# Download and install
curl "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o "awscliv2.zip"
unzip awscliv2.zip
sudo ./aws/install

# Verify installation
aws --version
```

---

## Running the Sync Script

### Step 1: Configure AWS CLI

Run this **one-time** setup command:

```bash
aws configure
```

You'll be prompted for:

```
AWS Access Key ID [None]: AKIAIOSFODNN7EXAMPLE          # Paste your Access Key ID
AWS Secret Access Key [None]: wJalrXUtnFEMI/K7MDENG/... # Paste your Secret Key
Default region name [None]: ap-southeast-1              # Use ap-southeast-1
Default output format [None]: json                      # Press Enter (or type json)
```

**✅ Configuration saved to:**

- Windows: `C:\Users\YourName\.aws\credentials`
- Mac/Linux: `~/.aws/credentials`

### Step 2: Verify AWS Access

Test your credentials:

```bash
aws sts get-caller-identity
```

**Expected output:**

```json
{
  "UserId": "AIDAI...",
  "Account": "123456789012",
  "Arn": "arn:aws:iam::123456789012:user/your-username"
}
```

If you see an error, check your credentials in `~/.aws/credentials`

### Step 3: Prepare Environment File

The script syncs from `.env` files:

- **Production:** Uses root `.env` file
- **Dev/Staging:** Uses `.env.dev` or `.env.staging`

**Example .env structure:**

```bash
# Database Configuration
DB_HOST=host.docker.internal
DB_PORT=5432
DB_NAME=cs203db_dev
DB_USERNAME=postgres
DB_PASSWORD=your_password_here

# JWT Configuration
JWT_SECRET=your_jwt_secret

# ... other variables ...
```

**⚠️ Important:**

- Empty values are skipped (e.g., `AWS_ACCESS_KEY_ID=`)
- Comments are ignored (lines starting with `#`)
- Blank lines are ignored

### Step 4: Run the Sync Script

Navigate to project root:

```bash
cd /path/to/cs203
```

**Sync to production:**

```bash
./scripts/sync-secrets.sh prod
```

**Expected output:**

```
🔍 Starting secrets sync for cs203 environment: prod
📍 AWS Region: ap-southeast-1

🔐 Testing AWS credentials...
✅ AWS credentials valid

🔑 Testing AWS Secrets Manager permissions...
✅ Secrets Manager permissions OK

🔄 Importing .env to AWS Secrets Manager...
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

📝 Processing: DB_HOST
   ✨ Created new secret: cs203/prod/DB_HOST

📝 Processing: DB_PORT
   🔄 Updated existing secret: cs203/prod/DB_PORT

...

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
📊 Summary:
   ✅ Success: 21 secrets
   ⏭️  Skipped: 3 lines
   ❌ Errors:  0 failures

🎉 Successfully synced .env to AWS Secrets Manager!
🔗 View secrets at: https://console.aws.amazon.com/secretsmanager/home?region=ap-southeast-1
```

### Step 5: Verify Secrets in AWS

**Option A: Using AWS CLI**

```bash
aws secretsmanager list-secrets --region ap-southeast-1 --filters Key=name,Values=cs203/prod/ --query 'SecretList[].Name' --output table
```

**Option B: Using AWS Console**

1. Visit: https://console.aws.amazon.com/secretsmanager/home?region=ap-southeast-1
2. Filter by: `cs203/prod/`
3. Verify all expected secrets are listed

---

## Troubleshooting

### Error: "AWS credentials not configured or invalid"

**Solution:**

```bash
# Re-run AWS configure
aws configure

# Or manually check credentials file
# Windows: C:\Users\YourName\.aws\credentials
# Mac/Linux: ~/.aws/credentials
```

### Error: "No permission to access AWS Secrets Manager"

**Cause:** Your IAM user lacks required permissions.

**Solution:**

1. Contact AWS administrator
2. Request `SecretsManagerReadWrite` policy or custom policy (see [IAM User Setup](#iam-user-setup))
3. Wait for policy attachment (may take 1-2 minutes)
4. Re-run the script

### Error: "aws: command not found"

**Cause:** AWS CLI not installed or not in PATH.

**Solution:**

```bash
# Verify installation
which aws

# If not found, reinstall AWS CLI (see Installation section)
```

### Script shows "Updated existing secret" instead of "Created new"

**This is normal!** The script is idempotent:

- First run: Creates new secrets
- Subsequent runs: Updates existing secrets with latest values
- No duplicates are created

AWS Secrets Manager maintains version history, so you can retrieve old values if needed.

### How to check secret value in AWS

**Using AWS CLI:**

```bash
aws secretsmanager get-secret-value --secret-id cs203/prod/DB_HOST --region ap-southeast-1 --query 'SecretString' --output text
```

**Using AWS Console:**

1. Go to Secrets Manager
2. Click on secret (e.g., `cs203/prod/DB_HOST`)
3. Click "Retrieve secret value"

---

## FAQ

### Q: Can multiple team members run this script?

**A:** Yes! Each team member with proper IAM permissions can run the script. The script updates existing secrets, so the last person to run it will have their values synced.

### Q: What happens if I run the script multiple times?

**A:** The script is **idempotent** - running it multiple times is safe:

- Existing secrets are updated (not duplicated)
- AWS maintains version history
- You'll see "🔄 Updated existing secret" messages

### Q: How do I sync different environments?

**A:** Use environment-specific .env files:

```bash
# Sync production (uses .env)
./scripts/sync-secrets.sh prod

# Sync development (uses .env.dev)
./scripts/sync-secrets.sh dev

# Sync staging (uses .env.staging)
./scripts/sync-secrets.sh staging
```

### Q: Can I delete secrets using this script?

**A:** No, the script only creates/updates secrets. To delete:

```bash
# Using AWS CLI
aws secretsmanager delete-secret --secret-id cs203/prod/OLD_SECRET --region ap-southeast-1

# Or use AWS Console
```

### Q: What if I accidentally commit my .env file to Git?

**⚠️ CRITICAL - Follow these steps immediately:**

1. **Rotate all secrets:**

   - Change database passwords
   - Regenerate JWT secrets
   - Regenerate API keys

2. **Remove from Git history:**

   ```bash
   git filter-branch --force --index-filter \
     "git rm --cached --ignore-unmatch .env" \
     --prune-empty --tag-name-filter cat -- --all

   git push origin --force --all
   ```

3. **Update AWS Secrets Manager:**
   ```bash
   # Update .env with new values
   ./scripts/sync-secrets.sh prod
   ```

### Q: How do I know which secrets are in AWS?

**A:** List all CS203 secrets:

```bash
# Production
aws secretsmanager list-secrets --region ap-southeast-1 --filters Key=name,Values=cs203/prod/

# Development
aws secretsmanager list-secrets --region ap-southeast-1 --filters Key=name,Values=cs203/dev/
```

### Q: Can I see who last updated a secret?

**A:** AWS Secrets Manager doesn't track this by default, but you can:

1. Enable AWS CloudTrail to log API calls
2. Check CloudTrail logs for `PutSecretValue` events

---

## Best Practices

### ✅ DO:

- Run the script after updating `.env` files
- Keep your AWS credentials secure
- Use environment-specific `.env` files for dev/staging/prod
- Verify secrets after syncing
- Coordinate with team before syncing production secrets

### ❌ DON'T:

- Commit `.env` files to Git (already in `.gitignore`)
- Share AWS credentials in Slack/email
- Run the script in production without testing in dev first
- Delete secrets without team coordination
- Use the same credentials across environments

---

## Related Documentation

- [AWS Deployment Guide](./AWS_DEPLOYMENT_GUIDE.md) - Full deployment workflow
- [Docker Environment Variables Guide](./DOCKER_ENVIRONMENT_VARIABLES_GUIDE.md) - Local dev setup
- [Backend Environment Variables](./backend/reference/environment-variables.md) - Backend-specific vars

---

## Support

**Issues with IAM permissions?**

- Contact: AWS account administrator

**Issues with the script?**

- Check: [Troubleshooting](#troubleshooting) section
- Ask: Team lead or DevOps engineer

**Issues with AWS CLI?**

- Docs: https://docs.aws.amazon.com/cli/
- Support: https://aws.amazon.com/cli/

---

**Last Updated:** November 6, 2025  
**Maintainer:** DevOps Team  
**AWS Region:** ap-southeast-1
