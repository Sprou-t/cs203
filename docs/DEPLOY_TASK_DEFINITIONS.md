# How to Execute AWS ECS Task Definitions

This guide explains how to register and execute the AWS ECS task definitions for the backend and frontend services.

## Prerequisites

- AWS CLI installed and configured
- AWS credentials with permissions to:
  - Register task definitions (`ecs:RegisterTaskDefinition`)
  - Run tasks (`ecs:RunTask`) or update services (`ecs:UpdateService`)
  - Access Secrets Manager (for secrets referenced in task definitions)
- Docker images already pushed to ECR:
  - `108782083795.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/backend:latest`
  - `108782083795.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/frontend:latest`

## Method 1: Register Task Definitions (Required First Step)

Before you can execute tasks, you must register the task definitions with AWS ECS:

```bash
# Register backend task definition
aws ecs register-task-definition \
  --cli-input-json file://aws-task-def-backend.json \
  --region ap-southeast-1

# Register frontend task definition
aws ecs register-task-definition \
  --cli-input-json file://aws-task-def-frontend.json \
  --region ap-southeast-1
```

**Output:** Each command returns the registered task definition with a revision number (e.g., `cs203-backend:5`, `cs203-frontend:3`).

## Method 2: Execute Tasks

After registering, you have two options:

### Option A: Run One-Off Tasks (Testing/Ad-Hoc)

Run a single task instance without creating a service:

```bash
# Get your VPC subnet IDs and security group ID
# You can find these in AWS Console or via:
aws ec2 describe-subnets --region ap-southeast-1 --filters "Name=tag:Name,Values=*cs203*"
aws ec2 describe-security-groups --region ap-southeast-1 --filters "Name=tag:Name,Values=*cs203*"

# Run backend task (replace SUBNET_ID and SECURITY_GROUP_ID)
aws ecs run-task \
  --cluster cs203-cluster \
  --task-definition cs203-backend:latest \
  --launch-type EC2 \
  --network-configuration "awsvpcConfiguration={subnets=[subnet-xxxxx],securityGroups=[sg-xxxxx],assignPublicIp=DISABLED}" \
  --region ap-southeast-1

# Run frontend task
aws ecs run-task \
  --cluster cs203-cluster \
  --task-definition cs203-frontend:latest \
  --launch-type EC2 \
  --network-configuration "awsvpcConfiguration={subnets=[subnet-xxxxx],securityGroups=[sg-xxxxx],assignPublicIp=DISABLED}" \
  --region ap-southeast-1
```

### Option B: Create/Update ECS Services (Production - Recommended)

Create or update ECS services that will manage your tasks automatically:

#### Create Services (First Time)

```bash
# Create backend service
aws ecs create-service \
  --cluster cs203-cluster \
  --service-name cs203-backend-service \
  --task-definition cs203-backend:latest \
  --desired-count 1 \
  --launch-type EC2 \
  --network-configuration "awsvpcConfiguration={subnets=[subnet-xxxxx],securityGroups=[sg-xxxxx],assignPublicIp=DISABLED}" \
  --load-balancers targetGroupArn=arn:aws:elasticloadbalancing:ap-southeast-1:108782083795:targetgroup/...,containerName=backend,containerPort=8080 \
  --region ap-southeast-1

# Create frontend service
aws ecs create-service \
  --cluster cs203-cluster \
  --service-name cs203-frontend-service \
  --task-definition cs203-frontend:latest \
  --desired-count 1 \
  --launch-type EC2 \
  --network-configuration "awsvpcConfiguration={subnets=[subnet-xxxxx],securityGroups=[sg-xxxxx],assignPublicIp=DISABLED}" \
  --load-balancers targetGroupArn=arn:aws:elasticloadbalancing:ap-southeast-1:108782083795:targetgroup/...,containerName=frontend,containerPort=3000 \
  --region ap-southeast-1
```

#### Update Existing Services (After Task Definition Changes)

```bash
# Update backend service to use latest task definition
aws ecs update-service \
  --cluster cs203-cluster \
  --service cs203-backend-service \
  --task-definition cs203-backend:latest \
  --force-new-deployment \
  --region ap-southeast-1

# Update frontend service to use latest task definition
aws ecs update-service \
  --cluster cs203-cluster \
  --service cs203-frontend-service \
  --task-definition cs203-frontend:latest \
  --force-new-deployment \
  --region ap-southeast-1
```

**Note:** The CI/CD pipeline (`.github/workflows/deploy-production.yml`) uses `update-service` with `--force-new-deployment` to deploy new versions.

## Quick Reference Commands

```bash
# 1. Register task definitions
aws ecs register-task-definition --cli-input-json file://aws-task-def-backend.json --region ap-southeast-1
aws ecs register-task-definition --cli-input-json file://aws-task-def-frontend.json --region ap-southeast-1

# 2. Update services (if services already exist)
aws ecs update-service --cluster cs203-cluster --service cs203-backend-service --force-new-deployment --region ap-southeast-1
aws ecs update-service --cluster cs203-cluster --service cs203-frontend-service --force-new-deployment --region ap-southeast-1

# 3. Check service status
aws ecs describe-services \
  --cluster cs203-cluster \
  --services cs203-backend-service cs203-frontend-service \
  --region ap-southeast-1

# 4. View running tasks
aws ecs list-tasks --cluster cs203-cluster --region ap-southeast-1

# 5. View task definition revisions
aws ecs list-task-definitions --family-prefix cs203-backend --region ap-southeast-1
aws ecs list-task-definitions --family-prefix cs203-frontend --region ap-southeast-1
```

## Troubleshooting

### Task Definition Registration Fails

**Error:** `AccessDeniedException` or `InvalidParameterException`

**Solutions:**
- Verify AWS credentials: `aws sts get-caller-identity`
- Check IAM permissions for `ecs:RegisterTaskDefinition`
- Verify all secret ARNs in the task definition exist in Secrets Manager

### Tasks Fail to Start

**Error:** Tasks show as `STOPPED` with error messages

**Common Causes:**
- Missing or incorrect subnet/security group IDs
- Secrets Manager ARNs don't exist or task role lacks permissions
- Docker image doesn't exist in ECR
- Insufficient CPU/memory on EC2 instances in cluster

**Debug:**
```bash
# Get task details
aws ecs describe-tasks --cluster cs203-cluster --tasks <task-id> --region ap-southeast-1

# Check CloudWatch logs
aws logs tail /ecs/cs203-backend --follow --region ap-southeast-1
aws logs tail /ecs/cs203-frontend --follow --region ap-southeast-1
```

### Service Update Fails

**Error:** Service update times out or fails

**Solutions:**
- Check cluster has available EC2 instances with sufficient resources
- Verify task definition revision exists
- Check service events: `aws ecs describe-services --cluster cs203-cluster --services cs203-backend-service --region ap-southeast-1`

## Related Documentation

- [Deploy Quick Reference](./DEPLOY_QUICK_REFERENCE.md) - General deployment guide
- [CI/CD Setup](../.github/CI_CD_SETUP.md) - GitHub Actions workflow details
- [Generate Task Definitions](../scripts/generate-task-definitions.sh) - Script to regenerate task definitions from `.env.prod`

## Notes

- Task definitions are versioned. Each registration creates a new revision (e.g., `cs203-backend:1`, `cs203-backend:2`)
- Services automatically use the `:latest` revision unless you specify a specific revision number
- The `--force-new-deployment` flag forces ECS to stop old tasks and start new ones with the updated task definition
- For production, services are preferred over one-off tasks as they provide automatic restarts, load balancing, and scaling

