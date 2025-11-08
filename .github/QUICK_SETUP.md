# CI/CD Quick Setup Guide

## Prerequisites

- AWS CLI configured with admin credentials
- GitHub repository access
- Gmail account for notifications

## Setup Steps (5 minutes)

### Step 1: Create IAM User for GitHub Actions

```bash
cd .github
./setup-cicd-iam.sh
```

This will output:

- `AWS_ACCESS_KEY_ID`
- `AWS_SECRET_ACCESS_KEY`

**⚠️ Save these immediately! They're shown only once.**

### Step 2: Set Up Gmail for Notifications

1. Go to Gmail → Account Settings → Security
2. Enable 2-Factor Authentication
3. Generate App Password:
   - Visit: https://myaccount.google.com/apppasswords
   - App: "Mail"
   - Device: "Other (CS203 CI/CD)"
   - Copy the 16-character password

### Step 3: Add GitHub Secrets

1. Go to: https://github.com/Sprou-t/cs203/settings/secrets/actions
2. Click "New repository secret" for each:

| Secret Name                   | Value                  | From               |
| ----------------------------- | ---------------------- | ------------------ |
| `AWS_ACCESS_KEY_ID`           | `AKIA...`              | Step 1 output      |
| `AWS_SECRET_ACCESS_KEY`       | `xxxxx...`             | Step 1 output      |
| `NOTIFICATION_EMAIL`          | `your-email@gmail.com` | Your Gmail address |
| `NOTIFICATION_EMAIL_PASSWORD` | `xxxx xxxx xxxx xxxx`  | Step 2 (16 chars)  |

### Step 4: Test the Pipeline

```bash
# Make a small change
echo "# CI/CD enabled" >> README.md

# Commit and push to main
git add README.md
git commit -m "test: Enable CI/CD pipeline"
git push origin main
```

Check:

1. GitHub Actions tab for workflow run
2. Email inbox for notification
3. https://tariffease.org for deployment

## Quick Reference

### Deployment Behavior

- ✅ Push to `main` → Auto deploy
- ✅ Only changed service deploys (backend/frontend)
- ✅ Backend deploys first (if both changed)
- ✅ Email notification on every run

### Manual Secret Updates

```bash
# Update .env.prod
vim .env.prod

# Sync to AWS
./scripts/sync-secrets.sh prod
```

### Emergency Rollback

```bash
# List recent task definitions
aws ecs list-task-definitions --family-prefix cs203-backend --region ap-southeast-1

# Rollback to previous version
aws ecs update-service \
  --cluster cs203-cluster \
  --service cs203-backend-service \
  --task-definition cs203-backend:5 \
  --region ap-southeast-1
```

### Monitoring

- **GitHub Actions**: https://github.com/Sprou-t/cs203/actions
- **AWS Console**: ECS → cs203-cluster → Services
- **Email**: Check inbox for notifications
- **Application**: https://tariffease.org

## Troubleshooting

### "Access Denied" Error

```bash
# Verify IAM user
aws iam get-user --user-name github-actions-cs203

# Check policy attachment
aws iam list-attached-user-policies --user-name github-actions-cs203
```

### Email Not Received

- Check spam folder
- Verify App Password (no spaces, 16 characters)
- Ensure 2FA is enabled on Gmail

### Deployment Stuck

- Check ECS task logs in AWS Console
- Verify secrets synced: `./scripts/sync-secrets.sh prod`
- Check health endpoint: `curl https://tariffease.org/api/test/health`

## Cost Impact

- GitHub Actions: Free (within 2,000 min/month)
- AWS: No additional cost (uses existing ECS)
- Typical deployment: 5-10 minutes per run
- Estimate: 20-40 deployments/month within free tier

## Support

See `.github/CI_CD_SETUP.md` for detailed documentation.
