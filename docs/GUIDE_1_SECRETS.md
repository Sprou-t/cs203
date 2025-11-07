# Guide 1: Managing Secrets

This guide explains how to add or update application secrets (API keys, passwords, etc.).

---

## 🎯 What You Need (One-Time Setup)

Before you can manage secrets, you need:

### 1. Install AWS CLI

**macOS:**

```bash
brew install awscli
```

**Windows:**
Download installer from: https://aws.amazon.com/cli/

**Linux:**

```bash
curl "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o "awscliv2.zip"
unzip awscliv2.zip
sudo ./aws/install
```

### 2. Get Your AWS Credentials

Ask **Wei Bin** to create an IAM user for you with `SecretsManagerReadWrite` permissions.

You'll receive:

- AWS Access Key ID (starts with `AKIA...`)
- AWS Secret Access Key (long random string)

### 3. Configure AWS CLI

```bash
aws configure
```

Enter when prompted:

- **AWS Access Key ID**: Your access key from Wei Bin
- **AWS Secret Access Key**: Your secret key from Wei Bin
- **Default region name**: `ap-southeast-1`
- **Default output format**: `json`

### 4. Verify It Works

```bash
# This should list all secrets (not fail with access denied)
aws secretsmanager list-secrets --region ap-southeast-1
```

If you see a list of secrets starting with `cs203/prod/`, you're all set! ✅

---

## 🔐 Adding or Updating Secrets

### When to Update Secrets

Update secrets when you:

- Add a new API key (e.g., new third-party service)
- Change database password
- Rotate JWT secrets for security
- Update Clerk authentication keys
- Add any new environment variable the app needs

### Decision Tree: Do I Need to Update Dockerfiles?

```
Adding/changing a secret?
│
├─ Is it a NEXT_PUBLIC_* value?
│  ├─ YES → Update .github/workflows/deploy-production.yml (build-args section)
│  └─ NO → Continue below
│
└─ Is it a backend/runtime secret?
   └─ YES → Just edit .env.prod + sync script (NO Dockerfile changes needed!)
```

**Examples:**

| Secret                              | Update Dockerfile? | Where to Update                           |
| ----------------------------------- | ------------------ | ----------------------------------------- |
| `DB_PASSWORD`                       | ❌ No              | `.env.prod` + sync script only            |
| `JWT_SECRET`                        | ❌ No              | `.env.prod` + sync script only            |
| `GOOGLE_MAPS_API_KEY`               | ❌ No              | `.env.prod` + sync script only            |
| `CLERK_SECRET_KEY`                  | ❌ No              | `.env.prod` + sync script only            |
| `NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY` | ✅ Yes             | `.github/workflows/deploy-production.yml` |
| `NEXT_PUBLIC_APP_URL`               | ✅ Yes             | `.github/workflows/deploy-production.yml` |

### Step-by-Step Process

**Step 1: Edit the local `.env.prod` file**

```bash
# Navigate to project root
cd ~/side_projects/cs203

# Edit the file (choose your preferred editor)
vim .env.prod
# or
code .env.prod
```

**Step 2: Add or update the secret**

```bash
# Example: Adding a new API key
NEW_THIRD_PARTY_API_KEY=your_api_key_here

# Example: Updating existing secret
DB_PASSWORD=new_secure_password_123

# Example: Adding multiple secrets
STRIPE_SECRET_KEY=sk_test_xxxxxxxxxxxx
STRIPE_PUBLISHABLE_KEY=pk_test_xxxxxxxxxxxx
```

**Format rules:**

- ✅ One secret per line
- ✅ Format: `KEY=value`
- ✅ No spaces around `=`
- ✅ No quotes needed (unless value has spaces)

**Step 3: Sync to AWS Secrets Manager**

```bash
# Run the sync script
./scripts/sync-secrets.sh prod
```

**Expected output:**

```
Syncing secrets to AWS Secrets Manager (cs203/prod)...
✅ Updated: DB_HOST
✅ Updated: DB_PASSWORD
✅ Updated: NEW_THIRD_PARTY_API_KEY
...
✅ Successfully synced 23 secrets
```

**Step 4: Restart services to apply changes**

⚠️ **Only needed if you changed secrets the app uses at runtime!**

```bash
# Restart backend (if you changed backend secrets)
aws ecs update-service \
  --cluster cs203-cluster \
  --service cs203-backend-service \
  --force-new-deployment \
  --region ap-southeast-1

# Restart frontend (if you changed frontend secrets)
aws ecs update-service \
  --cluster cs203-cluster \
  --service cs203-frontend-service \
  --force-new-deployment \
  --region ap-southeast-1
```

**When to restart:**

- ✅ Changed `DB_PASSWORD`, `JWT_SECRET`, `GOOGLE_MAPS_API_KEY`, etc. → Restart backend
- ✅ Changed `CLERK_SECRET_KEY` → Restart both
- ❌ Only changed comments or formatting → No restart needed

---

## 🚫 What You DON'T Need to Do

### ❌ Don't Touch Dockerfiles (Mostly)

When adding **most** secrets, you do **NOT** need to modify Dockerfiles. Secrets are:

1. Stored in AWS Secrets Manager (via sync script)
2. Automatically injected by ECS at runtime
3. Never baked into Docker images

**HOWEVER, there's ONE exception:**

### ⚠️ Exception: Frontend Build-Time Secrets

**Frontend needs certain secrets DURING the Docker build** (not at runtime). These are public values that get baked into the JavaScript bundle.

**Which secrets need to be in the Frontend Dockerfile?**

Only secrets starting with `NEXT_PUBLIC_`:

- ✅ `NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY` (Clerk public key)
- ✅ `NEXT_PUBLIC_CLERK_SIGN_IN_URL`
- ✅ `NEXT_PUBLIC_CLERK_SIGN_UP_URL`
- ✅ `NEXT_PUBLIC_CLERK_AFTER_SIGN_IN_URL`
- ✅ `NEXT_PUBLIC_CLERK_AFTER_SIGN_UP_URL`
- ✅ `NEXT_PUBLIC_APP_URL`
- ✅ `NEXT_PUBLIC_BASE_URL`

**Why?** Next.js bakes these into the frontend JavaScript during `npm run build`. They must be available at build time.

**Where to update them?**

If you change any `NEXT_PUBLIC_*` values:

**Option 1: Update CI/CD workflow (Recommended)**
Edit `.github/workflows/deploy-production.yml`:

```yaml
build-args: |
  NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY=pk_test_YOUR_NEW_KEY
  NEXT_PUBLIC_CLERK_SIGN_IN_URL=https://tariffease.org/sign-in
  # ... other NEXT_PUBLIC_ values
```

**Option 2: Update local Dockerfile (for local development)**
Edit `frontend/Dockerfile`:

```dockerfile
ARG NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY=pk_test_YOUR_NEW_KEY
```

⚠️ **Important:** These are PUBLIC keys (safe to commit). Only the `pk_test_` or `pk_live_` keys go here, never `sk_` (secret keys).

### ❌ Backend Secrets - Never in Dockerfile

Backend secrets (database passwords, API keys, JWT secrets) are **NEVER** in the Dockerfile. They're always injected at runtime from AWS Secrets Manager.

### ❌ Don't Modify GitHub Secrets

The secrets in GitHub (for CI/CD) are different from application secrets:

- **GitHub Secrets**: AWS credentials for deployment, email password for notifications
- **Application Secrets**: Database passwords, API keys, JWT secrets (in AWS Secrets Manager)

You only edit `.env.prod` → sync → done!

---

## 📋 Quick Reference Commands

```bash
# Edit secrets
vim .env.prod

# Sync to AWS
./scripts/sync-secrets.sh prod

# List all secrets in AWS
aws secretsmanager list-secrets --region ap-southeast-1

# View specific secret value
aws secretsmanager get-secret-value \
  --secret-id cs203/prod/DB_PASSWORD \
  --region ap-southeast-1 \
  --query SecretString \
  --output text

# Restart backend
aws ecs update-service --cluster cs203-cluster --service cs203-backend-service --force-new-deployment --region ap-southeast-1

# Restart frontend
aws ecs update-service --cluster cs203-cluster --service cs203-frontend-service --force-new-deployment --region ap-southeast-1
```

---

## ⚠️ Troubleshooting

### Error: "Unable to locate credentials"

**Problem:** AWS CLI not configured.

**Fix:**

```bash
aws configure
# Enter your credentials from Wei Bin
```

### Error: "AccessDeniedException"

**Problem:** Your IAM user doesn't have permissions.

**Fix:** Ask Wei Bin to attach the `SecretsManagerReadWrite` policy to your IAM user:

```bash
# Wei Bin runs:
aws iam attach-user-policy \
  --user-name YOUR_USERNAME \
  --policy-arn arn:aws:iam::aws:policy/SecretsManagerReadWrite
```

### Secrets Not Applied After Sync

**Problem:** Services still using old secret values.

**Fix:** You forgot to restart the services! Run the `aws ecs update-service` commands from Step 4 above.

### Can't Find `.env.prod` File

**Problem:** File is gitignored, might not be in your local clone.

**Fix:** Ask Wei Bin to share the file securely (NOT via Slack/email). Or create it from `.env.prod.example`:

```bash
cp .env.prod.example .env.prod
# Then fill in real values (ask Wei Bin)
```

---

## 🔒 Security Best Practices

- ❌ **NEVER commit `.env.prod` to Git** (it's already in `.gitignore`)
- ❌ **NEVER share secrets in Slack, Discord, or email**
- ❌ **NEVER hardcode secrets in code files**
- ✅ **Always use the sync script** (don't manually update in AWS Console)
- ✅ **Test locally before syncing** (make sure syntax is correct)
- ✅ **Rotate secrets regularly** (every 3-6 months for security)

---

## 📞 Need Help?

**For AWS CLI issues:**

- Ask Wei Bin for help with credentials
- Check if AWS CLI is installed: `aws --version`

**For sync script issues:**

- Check the script exists: `ls scripts/sync-secrets.sh`
- Make sure it's executable: `chmod +x scripts/sync-secrets.sh`

**Team contacts:**

- Wei Bin: lauweibin77@gmail.com (AWS admin, has all credentials)
- See others in [Guide 2: Deploying to Production](GUIDE_2_DEPLOYMENT.md)

---

## ✅ Summary

**To add/update secrets:**

1. ✅ Edit `.env.prod`
2. ✅ Run `./scripts/sync-secrets.sh prod`
3. ✅ Restart services (if needed)
4. ❌ DON'T touch Dockerfiles or task definitions

**That's it!** The secrets automatically flow from AWS Secrets Manager → ECS → Your containers at runtime.
