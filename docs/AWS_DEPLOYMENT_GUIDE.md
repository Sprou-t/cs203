# AWS Deployment Setup Guide

Complete guide for deploying CS203 to AWS ECS using Secrets Manager and GitHub Actions.

---

## 📋 Prerequisites

- AWS Account with admin access
- AWS CLI installed and configured
- GitHub repository with branch protection on `main`
- Docker images tested locally

---

## 🎯 Step-by-Step Setup

### STAGE 1: AWS Infrastructure Setup

#### 1.1 Create ECR Repositories

```bash
# Set your AWS account ID
AWS_ACCOUNT_ID="your-account-id"
REGION="ap-southeast-1"

# Create frontend repository
aws ecr create-repository \
  --repository-name cs203/frontend \
  --region $REGION

# Create backend repository
aws ecr create-repository \
  --repository-name cs203/backend \
  --region $REGION
```

**✅ TEST CHECKPOINT 1:**

```bash
# Verify repositories exist
aws ecr describe-repositories --region ap-southeast-1 | grep cs203
```

Expected: Both `cs203/frontend` and `cs203/backend` listed

---

#### 1.2 Create ECS Cluster

```bash
# Create Fargate cluster
aws ecs create-cluster \
  --cluster-name cs203-cluster \
  --region $REGION
```

**✅ TEST CHECKPOINT 2:**

```bash
aws ecs list-clusters --region ap-southeast-1
```

Expected: `cs203-cluster` in the list

---

#### 1.3 Setup AWS Secrets Manager

```bash
# Make script executable
chmod +x scripts/sync-secrets.sh

# Sync production secrets
./scripts/sync-secrets.sh prod
```

**✅ TEST CHECKPOINT 3:**

```bash
# List all cs203 secrets
aws secretsmanager list-secrets \
  --region ap-southeast-1 \
  --filters Key=name,Values=cs203/prod/

# Get a specific secret to verify
aws secretsmanager get-secret-value \
  --secret-id cs203/prod/DB_HOST \
  --region ap-southeast-1 \
  --query SecretString \
  --output text
```

Expected: All your environment variables listed as separate secrets

---

### STAGE 2: ECS Task Definitions & Services

#### 2.1 Create IAM Roles

**Task Execution Role** (for ECS to pull images and read secrets):

```bash
# Create trust policy
cat > task-execution-trust-policy.json << 'EOF'
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Service": "ecs-tasks.amazonaws.com"
      },
      "Action": "sts:AssumeRole"
    }
  ]
}
EOF

# Create role
aws iam create-role \
  --role-name cs203-task-execution-role \
  --assume-role-policy-document file://task-execution-trust-policy.json

# Attach managed policy for ECR
aws iam attach-role-policy \
  --role-name cs203-task-execution-role \
  --policy-arn arn:aws:iam::aws:policy/service-role/AmazonECSTaskExecutionRolePolicy

# Create and attach Secrets Manager policy
cat > secrets-policy.json << 'EOF'
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "secretsmanager:GetSecretValue"
      ],
      "Resource": "arn:aws:secretsmanager:ap-southeast-1:*:secret:cs203/*"
    }
  ]
}
EOF

aws iam put-role-policy \
  --role-name cs203-task-execution-role \
  --policy-name SecretsManagerAccess \
  --policy-document file://secrets-policy.json
```

**Task Role** (for application runtime permissions):

```bash
# Create task role
aws iam create-role \
  --role-name cs203-task-role \
  --assume-role-policy-document file://task-execution-trust-policy.json

# Add policies as needed (RDS, S3, etc.)
```

**✅ TEST CHECKPOINT 4:**

```bash
aws iam get-role --role-name cs203-task-execution-role
aws iam get-role --role-name cs203-task-role
```

---

#### 2.2 Create Backend Task Definition

Create `backend-task-def.json`:

```json
{
  "family": "cs203-backend",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "512",
  "memory": "1024",
  "executionRoleArn": "arn:aws:iam::YOUR_ACCOUNT_ID:role/cs203-task-execution-role",
  "taskRoleArn": "arn:aws:iam::YOUR_ACCOUNT_ID:role/cs203-task-role",
  "containerDefinitions": [
    {
      "name": "backend",
      "image": "YOUR_ACCOUNT_ID.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/backend:latest",
      "portMappings": [
        {
          "containerPort": 8080,
          "protocol": "tcp"
        }
      ],
      "essential": true,
      "secrets": [
        {
          "name": "DB_HOST",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/DB_HOST"
        },
        {
          "name": "DB_PORT",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/DB_PORT"
        },
        {
          "name": "DB_NAME",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/DB_NAME"
        },
        {
          "name": "DB_USERNAME",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/DB_USERNAME"
        },
        {
          "name": "DB_PASSWORD",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/DB_PASSWORD"
        },
        {
          "name": "JWT_SECRET",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/JWT_SECRET"
        },
        {
          "name": "CLERK_JWKS_URI",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/CLERK_JWKS_URI"
        },
        {
          "name": "CLERK_ISSUER_URI",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/CLERK_ISSUER_URI"
        },
        {
          "name": "GOOGLE_MAPS_API_KEY",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/GOOGLE_MAPS_API_KEY"
        }
      ],
      "environment": [
        {
          "name": "SPRING_PROFILES_ACTIVE",
          "value": "prod"
        }
      ],
      "logConfiguration": {
        "logDriver": "awslogs",
        "options": {
          "awslogs-group": "/ecs/cs203-backend",
          "awslogs-region": "ap-southeast-1",
          "awslogs-stream-prefix": "ecs"
        }
      }
    }
  ]
}
```

Register it:

```bash
aws ecs register-task-definition --cli-input-json file://backend-task-def.json
```

---

#### 2.3 Create Frontend Task Definition

Create `frontend-task-def.json`:

```json
{
  "family": "cs203-frontend",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "256",
  "memory": "512",
  "executionRoleArn": "arn:aws:iam::YOUR_ACCOUNT_ID:role/cs203-task-execution-role",
  "taskRoleArn": "arn:aws:iam::YOUR_ACCOUNT_ID:role/cs203-task-role",
  "containerDefinitions": [
    {
      "name": "frontend",
      "image": "YOUR_ACCOUNT_ID.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/frontend:latest",
      "portMappings": [
        {
          "containerPort": 3000,
          "protocol": "tcp"
        }
      ],
      "essential": true,
      "secrets": [
        {
          "name": "CLERK_SECRET_KEY",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/CLERK_SECRET_KEY"
        },
        {
          "name": "NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:YOUR_ACCOUNT_ID:secret:cs203/prod/NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY"
        }
      ],
      "environment": [
        {
          "name": "NEXT_PUBLIC_API_URL",
          "value": "http://backend.cs203.local:8080"
        },
        {
          "name": "NEXT_PUBLIC_CLERK_SIGN_IN_URL",
          "value": "/sign-in"
        },
        {
          "name": "NEXT_PUBLIC_CLERK_SIGN_UP_URL",
          "value": "/sign-up"
        }
      ],
      "logConfiguration": {
        "logDriver": "awslogs",
        "options": {
          "awslogs-group": "/ecs/cs203-frontend",
          "awslogs-region": "ap-southeast-1",
          "awslogs-stream-prefix": "ecs"
        }
      }
    }
  ]
}
```

Register it:

```bash
aws ecs register-task-definition --cli-input-json file://frontend-task-def.json
```

**✅ TEST CHECKPOINT 5:**

```bash
aws ecs list-task-definitions --region ap-southeast-1 | grep cs203
```

---

#### 2.4 Create CloudWatch Log Groups

```bash
aws logs create-log-group --log-group-name /ecs/cs203-backend --region ap-southeast-1
aws logs create-log-group --log-group-name /ecs/cs203-frontend --region ap-southeast-1
```

---

#### 2.5 Setup VPC and Security Groups

```bash
# Get your default VPC ID
VPC_ID=$(aws ec2 describe-vpcs --filters "Name=isDefault,Values=true" --query "Vpcs[0].VpcId" --output text)

# Create security group for backend
aws ec2 create-security-group \
  --group-name cs203-backend-sg \
  --description "Security group for CS203 backend" \
  --vpc-id $VPC_ID

BACKEND_SG_ID=$(aws ec2 describe-security-groups --filters "Name=group-name,Values=cs203-backend-sg" --query "SecurityGroups[0].GroupId" --output text)

# Allow port 8080 from frontend
aws ec2 authorize-security-group-ingress \
  --group-id $BACKEND_SG_ID \
  --protocol tcp \
  --port 8080 \
  --cidr 0.0.0.0/0

# Create security group for frontend
aws ec2 create-security-group \
  --group-name cs203-frontend-sg \
  --description "Security group for CS203 frontend" \
  --vpc-id $VPC_ID

FRONTEND_SG_ID=$(aws ec2 describe-security-groups --filters "Name=group-name,Values=cs203-frontend-sg" --query "SecurityGroups[0].GroupId" --output text)

# Allow port 3000 from internet
aws ec2 authorize-security-group-ingress \
  --group-id $FRONTEND_SG_ID \
  --protocol tcp \
  --port 3000 \
  --cidr 0.0.0.0/0
```

---

#### 2.6 Create CloudMap Namespace

```bash
aws servicediscovery create-private-dns-namespace \
  --name cs203.local \
  --vpc $VPC_ID \
  --region ap-southeast-1
```

Get namespace ID:

```bash
NAMESPACE_ID=$(aws servicediscovery list-namespaces --filters Name=TYPE,Values=DNS_PRIVATE --query "Namespaces[?Name=='cs203.local'].Id" --output text)
```

---

#### 2.7 Create ECS Services with CloudMap

**Backend service:**

```bash
# Get subnet IDs
SUBNETS=$(aws ec2 describe-subnets --filters "Name=vpc-id,Values=$VPC_ID" --query "Subnets[*].SubnetId" --output text | tr '\t' ',')

aws ecs create-service \
  --cluster cs203-cluster \
  --service-name backend-service \
  --task-definition cs203-backend \
  --desired-count 1 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[$SUBNETS],securityGroups=[$BACKEND_SG_ID],assignPublicIp=ENABLED}" \
  --service-registries "registryArn=arn:aws:servicediscovery:ap-southeast-1:YOUR_ACCOUNT_ID:service/srv-xxx,containerName=backend,containerPort=8080" \
  --region ap-southeast-1
```

**Frontend service:**

```bash
aws ecs create-service \
  --cluster cs203-cluster \
  --service-name frontend-service \
  --task-definition cs203-frontend \
  --desired-count 1 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[$SUBNETS],securityGroups=[$FRONTEND_SG_ID],assignPublicIp=ENABLED}" \
  --region ap-southeast-1
```

**✅ TEST CHECKPOINT 6:**

```bash
aws ecs list-services --cluster cs203-cluster --region ap-southeast-1
aws ecs describe-services --cluster cs203-cluster --services backend-service frontend-service --region ap-southeast-1
```

---

### STAGE 3: GitHub Actions Setup

#### 3.1 Add GitHub Secrets

Go to your repository → Settings → Secrets and variables → Actions

Add these secrets:

```
AWS_ACCESS_KEY_ID=your-access-key
AWS_SECRET_ACCESS_KEY=your-secret-key
AWS_ACCOUNT_ID=123456789012
ECR_REPOSITORY_PREFIX=cs203
ECS_CLUSTER_NAME=cs203-cluster
FRONTEND_SERVICE_NAME=frontend-service
BACKEND_SERVICE_NAME=backend-service
FRONTEND_TASK_FAMILY=cs203-frontend
BACKEND_TASK_FAMILY=cs203-backend
FRONTEND_CONTAINER_NAME=frontend
BACKEND_CONTAINER_NAME=backend
NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY=pk_test_...
```

**✅ TEST CHECKPOINT 7:**

- Verify all secrets are added in GitHub UI
- No typos in secret names

---

#### 3.2 Test Deployment Workflow

```bash
# Create a test branch
git checkout -b test-deployment

# Make a small change
echo "# Test deployment" >> README.md

# Commit and push
git add README.md
git commit -m "test: trigger deployment"
git push origin test-deployment

# Create PR to main
gh pr create --title "Test deployment" --body "Testing CI/CD pipeline"

# Approve and merge (or approve via GitHub UI)
gh pr review --approve
gh pr merge --auto --squash
```

**✅ TEST CHECKPOINT 8:**

- Check GitHub Actions tab for workflow run
- Verify build-and-push job completes
- Verify deploy job completes
- Check ECS services are updated

---

### STAGE 4: Verification

#### 4.1 Check ECS Tasks

```bash
# Get running tasks
aws ecs list-tasks --cluster cs203-cluster --region ap-southeast-1

# Describe tasks
aws ecs describe-tasks --cluster cs203-cluster --tasks TASK_ARN --region ap-southeast-1
```

#### 4.2 View Logs

```bash
# Backend logs
aws logs tail /ecs/cs203-backend --follow --region ap-southeast-1

# Frontend logs
aws logs tail /ecs/cs203-frontend --follow --region ap-southeast-1
```

#### 4.3 Test Application

```bash
# Get task public IP
TASK_ID=$(aws ecs list-tasks --cluster cs203-cluster --service-name frontend-service --query "taskArns[0]" --output text | cut -d'/' -f3)

TASK_DETAILS=$(aws ecs describe-tasks --cluster cs203-cluster --tasks $TASK_ID --query "tasks[0].attachments[0].details")

PUBLIC_IP=$(echo $TASK_DETAILS | jq -r '.[] | select(.name=="networkInterfaceId") | .value' | xargs -I {} aws ec2 describe-network-interfaces --network-interface-ids {} --query "NetworkInterfaces[0].Association.PublicIp" --output text)

echo "Frontend: http://$PUBLIC_IP:3000"
echo "Backend: http://$PUBLIC_IP:8080"
```

**✅ FINAL TEST CHECKPOINT:**

```bash
# Test backend health
curl http://BACKEND_IP:8080/actuator/health

# Test frontend
curl http://FRONTEND_IP:3000
```

---

## 🎉 Success Criteria

- ✅ All secrets synced to AWS Secrets Manager
- ✅ ECR repositories created
- ✅ ECS cluster and services running
- ✅ CloudMap service discovery working
- ✅ GitHub Actions workflow passing
- ✅ Application accessible via public IPs
- ✅ Backend connecting to RDS
- ✅ Frontend connecting to backend via CloudMap

---

## 🔧 Troubleshooting

### Secrets not loading

```bash
# Verify execution role has permissions
aws iam get-role-policy --role-name cs203-task-execution-role --policy-name SecretsManagerAccess

# Check secret ARNs match in task definition
aws secretsmanager list-secrets --filters Key=name,Values=cs203/prod/
```

### Tasks failing to start

```bash
# Check task stopped reason
aws ecs describe-tasks --cluster cs203-cluster --tasks TASK_ARN

# View logs
aws logs tail /ecs/cs203-backend --follow
```

### Service discovery not working

```bash
# Check CloudMap service
aws servicediscovery list-services --filters Name=NAMESPACE_ID,Values=$NAMESPACE_ID

# Verify DNS resolution inside task
aws ecs execute-command --cluster cs203-cluster --task TASK_ARN --container backend --command "nslookup backend.cs203.local" --interactive
```

---

## 📝 Next Steps

1. Setup Application Load Balancer for HTTPS
2. Configure auto-scaling policies
3. Add monitoring with CloudWatch dashboards
4. Setup alerts for service health
5. Configure backups for RDS
6. Implement blue/green deployments
