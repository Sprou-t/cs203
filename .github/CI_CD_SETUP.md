# CI/CD Pipeline Setup Guide

This document explains how to set up and use the GitHub Actions CI/CD pipeline for automated production deployments.

## Pipeline Overview

The pipeline automatically deploys to AWS ECS when code is merged to the `main` branch. It intelligently detects changes and only deploys the services that have been modified.

### Features

- ✅ **Smart Change Detection**: Only deploys backend or frontend if their code changed
- ✅ **Sequential Deployment**: Backend deploys first, then frontend (if both changed)
- ✅ **Docker Layer Caching**: Faster builds using ECR registry cache
- ✅ **Health Checks**: Waits for ECS services to stabilize before completing
- ✅ **Email Notifications**: Sends status updates to team on every deployment
- ✅ **No Blind Updates**: Skips deployment if no relevant code changes detected

## Required GitHub Secrets

You need to configure these secrets in your GitHub repository:

### AWS Credentials

1. Go to GitHub Repository → Settings → Secrets and variables → Actions
2. Click "New repository secret" and add:

| Secret Name                   | Description                             | How to Get                                 |
| ----------------------------- | --------------------------------------- | ------------------------------------------ |
| `AWS_ACCESS_KEY_ID`           | AWS IAM access key                      | Create IAM user with ECR + ECS permissions |
| `AWS_SECRET_ACCESS_KEY`       | AWS IAM secret key                      | Same IAM user credentials                  |
| `NOTIFICATION_EMAIL`          | Gmail address for sending notifications | Use a Gmail account                        |
| `NOTIFICATION_EMAIL_PASSWORD` | Gmail app password                      | Generate from Gmail account settings       |

### Setting Up Gmail for Notifications

1. Use a Gmail account (can be personal or team account)
2. Enable 2-Factor Authentication on the Gmail account
3. Generate an App Password:
   - Go to Google Account → Security → 2-Step Verification → App passwords
   - Select "Mail" and "Other (Custom name)"
   - Name it "CS203 CI/CD"
   - Copy the 16-character password
4. Add to GitHub Secrets:
   - `NOTIFICATION_EMAIL`: Your Gmail address (e.g., team@gmail.com)
   - `NOTIFICATION_EMAIL_PASSWORD`: The 16-character app password

### Creating IAM User for GitHub Actions

Run these commands to create an IAM user with minimal required permissions:

```bash
# Create IAM user
aws iam create-user --user-name github-actions-cs203

# Create policy document
cat > github-actions-policy.json << 'EOF'
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ecr:GetAuthorizationToken",
        "ecr:BatchCheckLayerAvailability",
        "ecr:GetDownloadUrlForLayer",
        "ecr:BatchGetImage",
        "ecr:PutImage",
        "ecr:InitiateLayerUpload",
        "ecr:UploadLayerPart",
        "ecr:CompleteLayerUpload"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "ecs:UpdateService",
        "ecs:DescribeServices"
      ],
      "Resource": [
        "arn:aws:ecs:ap-southeast-1:108782083795:service/cs203-cluster/*"
      ]
    }
  ]
}
EOF

# Create policy
aws iam create-policy \
  --policy-name GitHubActionsCS203Policy \
  --policy-document file://github-actions-policy.json

# Attach policy to user
aws iam attach-user-policy \
  --user-name github-actions-cs203 \
  --policy-arn arn:aws:iam::108782083795:policy/GitHubActionsCS203Policy

# Create access key
aws iam create-access-key --user-name github-actions-cs203
```

The last command will output `AccessKeyId` and `SecretAccessKey`. Add these to GitHub Secrets.

## How the Pipeline Works

### Workflow Triggers

- Triggers on every push/merge to `main` branch
- Does NOT trigger on pull requests (only after merge)

### Change Detection

The pipeline uses path filters to detect changes:

- **Backend changes**: Any file in `backend/**`
- **Frontend changes**: Any file in `frontend/**`

### Deployment Flow

```
1. Detect Changes
   ├─ Check if backend/ folder changed
   └─ Check if frontend/ folder changed

2. Deploy Backend (if backend changed)
   ├─ Build Docker image with layer caching
   ├─ Push to ECR
   ├─ Update ECS service (force new deployment)
   └─ Wait for service to stabilize

3. Deploy Frontend (if frontend changed AND backend succeeded/skipped)
   ├─ Build Docker image with layer caching
   ├─ Push to ECR
   ├─ Update ECS service (force new deployment)
   └─ Wait for service to stabilize

4. Send Email Notification (always)
   └─ Send status to all team members
```

### Email Notifications

You'll receive an email on **every deployment attempt** with:

- ✅ Success: Both services deployed successfully
- ❌ Failure: One or more services failed to deploy
- ⚠️ Skipped: No backend/frontend changes detected

Email includes:

- Deployment status (success/failure/skipped)
- Services deployed (Backend, Frontend, or both)
- Commit SHA and author
- Link to GitHub Actions run
- Individual job statuses

## Usage

### Normal Workflow

1. **Create feature branch**: `git checkout -b feature/my-feature`
2. **Make changes**: Edit code in `backend/` or `frontend/`
3. **Commit changes**: `git commit -m "Add new feature"`
4. **Push to GitHub**: `git push origin feature/my-feature`
5. **Create Pull Request**: Open PR on GitHub
6. **Review and merge**: After approval, merge to `main`
7. **Automatic deployment**: Pipeline triggers and deploys changed services
8. **Receive notification**: Check email for deployment status

### Manual Secrets Update

The pipeline does NOT manage secrets. Update them manually:

```bash
# Update .env.prod with new secrets
vim .env.prod

# Sync to AWS Secrets Manager
./scripts/sync-secrets.sh prod
```

### Monitoring Deployments

1. **GitHub Actions**: Go to repository → Actions tab
2. **Email**: Check inbox for deployment notifications
3. **AWS Console**: Monitor ECS services in AWS Console
4. **Application**: Test at https://tariffease.org

## Scenarios

### Scenario 1: Only Backend Changed

```
✅ Backend deployed
⏭️ Frontend skipped
📧 Email: "Services Deployed: Backend"
```

### Scenario 2: Only Frontend Changed

```
⏭️ Backend skipped
✅ Frontend deployed
📧 Email: "Services Deployed: Frontend"
```

### Scenario 3: Both Changed

```
✅ Backend deployed first
✅ Frontend deployed second
📧 Email: "Services Deployed: Backend, Frontend"
```

### Scenario 4: No Changes (e.g., README update)

```
⏭️ Backend skipped
⏭️ Frontend skipped
📧 Email: "Services Deployed: None"
```

### Scenario 5: Backend Fails

```
❌ Backend deployment failed
⏭️ Frontend skipped (won't deploy if backend fails)
📧 Email: "Deployment FAILED - Backend deployment failed"
```

## Troubleshooting

### Pipeline Fails with "Access Denied"

- Check IAM user permissions
- Verify `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY` in GitHub Secrets
- Ensure IAM policy includes ECR and ECS permissions

### Email Notifications Not Received

- Verify Gmail App Password is correct (16 characters, no spaces)
- Check spam folder
- Verify `NOTIFICATION_EMAIL` and `NOTIFICATION_EMAIL_PASSWORD` secrets
- Ensure Gmail account has 2FA enabled

### Docker Build Fails

- Check Dockerfile syntax in `backend/` or `frontend/`
- Verify build context is correct
- Check GitHub Actions logs for specific error

### ECS Service Won't Stabilize

- Check ECS task logs in AWS Console
- Verify health check endpoint works: `/api/test/health`
- Check task definition has correct environment variables
- Ensure secrets are synced to AWS Secrets Manager

### Cache Not Working

- First build after setup won't have cache (takes longer)
- Subsequent builds will use cached layers
- If cache issues persist, check ECR repository permissions

## Best Practices

### Before Merging to Main

1. ✅ Test changes locally
2. ✅ Ensure all tests pass (if you add them later)
3. ✅ Update documentation if needed
4. ✅ Get code review approval
5. ✅ Verify secrets are up-to-date if changed

### After Deployment

1. ✅ Check email notification
2. ✅ Test deployed application at https://tariffease.org
3. ✅ Monitor AWS CloudWatch for errors
4. ✅ Check ECS service health in AWS Console

### Emergency Rollback

If deployment causes issues:

```bash
# Find previous stable task definition
aws ecs describe-services \
  --cluster cs203-cluster \
  --services cs203-backend-service cs203-frontend-service \
  --region ap-southeast-1

# Rollback to previous version (e.g., backend:5)
aws ecs update-service \
  --cluster cs203-cluster \
  --service cs203-backend-service \
  --task-definition cs203-backend:5 \
  --region ap-southeast-1
```

## Pipeline Configuration

The pipeline is configured in `.github/workflows/deploy-production.yml`.

### Key Configuration Values

- **AWS Region**: `ap-southeast-1`
- **ECR Registry**: `108782083795.dkr.ecr.ap-southeast-1.amazonaws.com`
- **ECS Cluster**: `cs203-cluster`
- **Backend Service**: `cs203-backend-service`
- **Frontend Service**: `cs203-frontend-service`

### Modifying the Pipeline

To change behavior, edit `.github/workflows/deploy-production.yml`:

```yaml
# Change trigger (e.g., add PR testing)
on:
  push:
    branches:
      - main
  pull_request:
    branches:
      - main

# Change email recipients
to: new-email@example.com,another@example.com

# Adjust cache strategy
cache-from: type=registry,ref=...
```

## Cost Implications

### GitHub Actions

- 2,000 minutes/month free for public repos
- 2,000 minutes/month free for private repos (Free tier)
- Typical deployment: 5-10 minutes per run
- Estimate: 20-40 deployments/month within free tier

### AWS Costs (No Change)

- Pipeline uses existing ECS/ECR infrastructure
- No additional AWS costs for CI/CD
- Docker layer caching stored in ECR (minimal cost)

## Security Notes

- ✅ AWS credentials stored securely in GitHub Secrets
- ✅ IAM user has minimal required permissions (ECR + ECS only)
- ✅ Gmail uses App Password (not account password)
- ✅ Secrets not exposed in logs or workflow files
- ❌ Do NOT commit `.env.prod` or AWS credentials to git
- ❌ Do NOT share GitHub Secrets or IAM credentials

## Support

If you encounter issues:

1. Check GitHub Actions logs in the Actions tab
2. Review email notification for error details
3. Check AWS ECS task logs in CloudWatch
4. Verify all GitHub Secrets are configured correctly
5. Consult this README for troubleshooting steps

## Future Enhancements

Possible improvements (not implemented yet):

- [ ] Add automated testing before deployment
- [ ] Add linting checks
- [ ] Implement blue-green deployment
- [ ] Add deployment approval step
- [ ] Create staging environment
- [ ] Add automatic rollback on failure
- [ ] Use commit SHA as Docker tags (for easier rollback)
- [ ] Add Slack notifications
