# Quick Reference: Secrets & Deployment

Quick commands for common tasks related to managing secrets and deploying to production.

---

## 🎯 What You Need

**To sync secrets:**

- ✅ AWS CLI installed
- ✅ AWS credentials configured (ask Wei Bin for IAM user)
- ✅ Access to `.env.prod` file (in repo, gitignored)

**To deploy:**

- ✅ Git access to repository
- ✅ Ability to create Pull Requests
- ✅ No special AWS access needed (CI/CD handles it!)

---

## 🔐 Update Secrets (5 minutes)

### Prerequisites (One-Time Setup)

Before you can sync secrets, you need AWS CLI configured with proper credentials:

**1. Install AWS CLI** (if not already installed):

```bash
# macOS
brew install awscli

# Windows (download installer)
https://aws.amazon.com/cli/

# Linux
curl "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o "awscliv2.zip"
unzip awscliv2.zip
sudo ./aws/install
```

**2. Configure AWS CLI with your credentials:**

```bash
aws configure
```

You'll be prompted for:

- **AWS Access Key ID**: Ask Wei Bin for personal IAM credentials
- **AWS Secret Access Key**: Ask Wei Bin for personal IAM credentials
- **Default region**: `ap-southeast-1`
- **Default output format**: `json`

**3. Verify access:**

```bash
# Test if you can list secrets
aws secretsmanager list-secrets --region ap-southeast-1

# If this works, you're good to go! ✅
```

⚠️ **Important:** Each team member needs their own IAM credentials with `secretsmanager:*` permissions. Ask Wei Bin to create an IAM user for you if you don't have one.

---

### Syncing Secrets

Once AWS CLI is configured, syncing is easy:

```bash
# 1. Edit local secrets file
vim .env.prod
# or
code .env.prod

# 2. Sync to AWS
./scripts/sync-secrets.sh prod

# 3. Restart services (if needed)
aws ecs update-service --cluster cs203-cluster --service cs203-backend-service --force-new-deployment --region ap-southeast-1
```

**When to restart:** Only if you added/changed secrets that the app uses at runtime.

---

## 🚀 Deploy to Production (10-15 minutes)

### Standard Flow (Recommended)

```bash
# 1. Create feature branch
git checkout -b feature/your-feature

# 2. Make changes and commit
git add .
git commit -m "feat: Your feature description"

# 3. Push to GitHub
git push origin feature/your-feature

# 4. Create PR and merge on GitHub
# https://github.com/Sprou-t/cs203/pulls

# 5. Deployment starts automatically after merge!
# Monitor: https://github.com/Sprou-t/cs203/actions
```

### Hotfix Flow (Urgent Only)

```bash
git checkout main
git pull origin main
# Make urgent fix
git add .
git commit -m "fix: Urgent bug fix"
git push origin main
# Deployment starts automatically!
```

---

## 📧 Email Notifications

**Everyone receives email on every deployment:**

- ✅ Success: `[CS203 Production] Deployment ✅ SUCCESS`
- ❌ Failure: `[CS203 Production] Deployment ❌ FAILED`
- ⏭️ Skipped: `[CS203 Production] Deployment ⚠️ SKIPPED` (no backend/frontend changes)

**Email includes:**

- Which services deployed (Backend, Frontend, or both)
- Commit details and author
- Link to GitHub Actions run

---

## 🔍 Check Deployment Status

```bash
# GitHub Actions
https://github.com/Sprou-t/cs203/actions

# Test application
curl https://tariffease.org
curl https://tariffease.org/api/test/health

# Check ECS services
aws ecs describe-services \
  --cluster cs203-cluster \
  --services cs203-backend-service cs203-frontend-service \
  --region ap-southeast-1
```

---

## 🔄 Rollback (Emergency)

```bash
# Rollback backend to previous version
aws ecs update-service \
  --cluster cs203-cluster \
  --service cs203-backend-service \
  --task-definition cs203-backend:5 \
  --region ap-southeast-1

# Rollback frontend to previous version
aws ecs update-service \
  --cluster cs203-cluster \
  --service cs203-frontend-service \
  --task-definition cs203-frontend:3 \
  --region ap-southeast-1
```

**To find version number:** Check GitHub Actions history or ECS Console.

---

## ⚡ Smart Deployment

The pipeline only deploys what changed:

| Changes          | What Deploys       | Time    |
| ---------------- | ------------------ | ------- |
| Only `backend/`  | Backend only       | ~5 min  |
| Only `frontend/` | Frontend only      | ~5 min  |
| Both             | Backend → Frontend | ~10 min |
| Only docs/config | Nothing            | ~30 sec |

**Example:** If you only changed a React component, only frontend deploys!

---

## ⚠️ Common Issues

### AWS CLI Not Configured

**Error:** `Unable to locate credentials`

**Fix:**

```bash
# Configure AWS CLI
aws configure

# Enter your IAM credentials when prompted
# If you don't have credentials, ask Wei Bin to create an IAM user for you
```

### Access Denied When Syncing Secrets

**Error:** `An error occurred (AccessDeniedException)`

**Fix:** Your IAM user needs `secretsmanager:*` permissions. Ask Wei Bin to attach the correct policy to your IAM user.

```bash
# Wei Bin can run this to give you permissions:
aws iam attach-user-policy \
  --user-name YOUR_USERNAME \
  --policy-arn arn:aws:iam::aws:policy/SecretsManagerReadWrite
```

### Deployment Failed

1. Check GitHub Actions logs: https://github.com/Sprou-t/cs203/actions
2. Look for red ❌ step
3. Read error message
4. Fix and push again

### Secrets Not Working

```bash
# Verify secret exists
aws secretsmanager get-secret-value \
  --secret-id cs203/prod/YOUR_KEY \
  --region ap-southeast-1

# Force restart to pick up new secrets
aws ecs update-service \
  --cluster cs203-cluster \
  --service cs203-backend-service \
  --force-new-deployment \
  --region ap-southeast-1
```

### No Email Received

- Check spam folder
- Verify Gmail App Password in GitHub Secrets
- Deployment may have succeeded anyway - check GitHub Actions

---

## 📝 Cheat Sheet

```bash
# SECRETS
vim .env.prod                                  # Edit secrets
./scripts/sync-secrets.sh prod                 # Sync to AWS
aws secretsmanager list-secrets --region ap-southeast-1  # List all

# DEPLOYMENT
git checkout -b feature/my-feature             # New branch
git add . && git commit -m "feat: Description" # Commit
git push origin feature/my-feature             # Push
# Merge PR on GitHub → Auto deploys

# MONITORING
# GitHub Actions: https://github.com/Sprou-t/cs203/actions
curl https://tariffease.org/api/test/health   # Health check

# ROLLBACK
aws ecs update-service --cluster cs203-cluster --service cs203-backend-service --task-definition cs203-backend:5 --region ap-southeast-1
```

---

## ✅ Pre-Deployment Checklist

- [ ] Tested changes locally
- [ ] Code reviewed by teammate
- [ ] Updated documentation (if needed)
- [ ] Secrets synced (if added new ones)
- [ ] Health endpoint still works

---

## 🆘 Need Help?

**Documentation:**

- CI/CD Setup: [`.github/CI_CD_SETUP.md`](../.github/CI_CD_SETUP.md)
- Backend Docs: [`docs/backend/README.md`](backend/README.md)
- Frontend Docs: [`docs/frontend/README.md`](frontend/README.md)

**Team:**

- Wei Bin: lauweibin77@gmail.com
- Yi Khuen: chai.yi.khuen@gmail.com
- Wei Sheng: wstai1214@gmail.com
- Htet Shwe: htetshwewinthan@gmail.com
- Thaw Dar: wl.thawdar.2024@computing.smu.edu.sg

**Resources:**

- GitHub Actions: https://github.com/Sprou-t/cs203/actions
- AWS ECS Console: https://console.aws.amazon.com/ecs
- AWS Secrets: https://console.aws.amazon.com/secretsmanager

---

**Remember:**

- ❌ Never commit `.env.prod`
- ✅ Always use Pull Requests for features
- ✅ Check email after every deployment
- ✅ Test at https://tariffease.org after deploy
