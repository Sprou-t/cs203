# AWS ECS EC2 Deployment Plan - Complete Overview

**Zero-Downtime Deployment with CloudMap & RDS Integration**

---

## 📊 Architecture Summary

```
Internet
   ↓
Application Load Balancer
   ↓
┌─────────────────────────────────────────────────────┐
│           ECS Cluster (cs203-cluster)               │
│                                                     │
│  Auto Scaling Group (2x t4g.small instances)       │
│  ┌──────────────────┐    ┌──────────────────┐     │
│  │  EC2 Instance 1  │    │  EC2 Instance 2  │     │
│  │  ┌────┐  ┌────┐  │    │  ┌────┐  ┌────┐  │     │
│  │  │ FE │  │ BE │  │    │  │ FE │  │ BE │  │     │
│  │  └────┘  └────┘  │    │  └────┘  └────┘  │     │
│  └──────────────────┘    └──────────────────┘     │
│         ↓                         ↓                │
│    CloudMap: backend.cs203.local                   │
└─────────────────────────────────────────────────────┘
                    ↓
            ┌───────────────┐
            │  RDS Instance │
            │  (Private)    │
            └───────────────┘
                    ↑
            SSH Tunnel (for local dev)
                    ↑
            Your Laptop
```

---

## 💰 Cost Breakdown

```
Component                      Monthly Cost    Notes
─────────────────────────────────────────────────────
2x t4g.small EC2 instances     $24.20         ARM-based
Application Load Balancer      ~$1.00         Minimal traffic
RDS db.t3.micro               FREE           Free tier
CloudMap namespace            ~$1.00         Service discovery
EBS Storage (2x 8GB)          ~$1.60         Instance storage
Data Transfer                 ~$1.00         Normal usage
─────────────────────────────────────────────────────
TOTAL                         ~$28.80/month

With t4g free trial           ~$23.00/month
With $200 AWS credits         6.9-8.7 months
```

---

## 🗺️ Deployment Stages Overview

### ✅ STAGE 0: COMPLETED

- [x] AWS Secrets Manager sync script created
- [x] 21 production secrets synced to `cs203/prod/*`
- [x] Verified secrets accessible via AWS CLI

---

### 📦 STAGE 1: Docker Multi-Architecture Setup (30 mins)

**Goal:** Make Docker images compatible with ARM (t4g instances)

**Tasks:**

1. ✏️ Update `backend/Dockerfile` for multi-arch builds
2. ✏️ Update `frontend/Dockerfile` for multi-arch builds
3. 🔧 Install Docker Buildx (if not installed)
4. 🧪 Test local ARM builds
5. ✏️ Update `.github/workflows/deploy.yml` for multi-platform

**Key Changes:**

```dockerfile
# Add platform support
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-17-alpine AS build
FROM --platform=$TARGETPLATFORM gcr.io/distroless/java17-debian12
```

**Deliverables:**

- ✅ Dockerfiles support `linux/amd64` and `linux/arm64`
- ✅ Test builds complete successfully
- ✅ Images tagged for both architectures

**Files Modified:**

- `backend/Dockerfile`
- `frontend/Dockerfile`
- `.github/workflows/deploy.yml`

---

### 🌐 STAGE 2: AWS Network Infrastructure (45 mins)

**Goal:** Configure VPC, subnets, and security groups for ECS + RDS

**Tasks:**

1. 🔍 Check existing VPC or create new one
2. 🔧 Create/verify public subnets (for ECS instances + ALB)
3. 🔧 Create/verify private subnets (for RDS)
4. 🔧 Create ALB Security Group (`cs203-alb-sg`)
5. 🔧 Create ECS Security Group (`cs203-ecs-sg`)
6. 🔧 Update RDS Security Group (`cs203-rds-sg`)
7. 🔧 Update Secrets Manager: Change `DB_HOST` for production
8. 🧪 Test RDS connectivity from local (via SSH tunnel)

**Security Group Rules:**

**ALB Security Group (`cs203-alb-sg`):**

```
Inbound:
  - Port 80 from 0.0.0.0/0 (HTTP from internet)
  - Port 443 from 0.0.0.0/0 (HTTPS - future)
Outbound:
  - All traffic
```

**ECS Security Group (`cs203-ecs-sg`):**

```
Inbound:
  - Port 3000 from cs203-alb-sg (frontend containers)
  - Port 8080 from cs203-ecs-sg (backend internal)
  - Port 22 from Your IP (SSH for bastion/tunnel)
Outbound:
  - All traffic (ECR, Secrets Manager, RDS)
```

**RDS Security Group (`cs203-rds-sg`):**

```
Inbound:
  - Port 5432 from cs203-ecs-sg (ECS tasks → RDS)
  - Port 5432 from cs203-ecs-sg (SSH tunnel via ECS)
Outbound:
  - None needed
```

**RDS Access Pattern:**

```yaml
Production (ECS Tasks):
  DB_HOST: cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com
  Connection: Direct via AWS internal network

Local Development (Your Laptop):
  DB_HOST: localhost (or host.docker.internal)
  Connection: SSH tunnel via ECS instance
  Command: ssh -i key.pem -N -L 5432:rds-endpoint:5432 ec2-user@ecs-ip
```

**Deliverables:**

- ✅ VPC with proper subnet configuration
- ✅ 3 security groups created/updated
- ✅ RDS accessible from both ECS and localhost
- ✅ Production `DB_HOST` updated in Secrets Manager

**AWS CLI Commands to Save:**

```bash
# Your RDS endpoint
RDS_ENDPOINT="cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com"

# Update production DB_HOST
aws secretsmanager put-secret-value \
  --secret-id cs203/prod/DB_HOST \
  --secret-string "$RDS_ENDPOINT" \
  --region ap-southeast-1
```

---

### 📦 STAGE 3: ECR Repositories (10 mins)

**Goal:** Create container registries for Docker images

**Tasks:**

1. 🔧 Create ECR repository: `cs203/backend`
2. 🔧 Create ECR repository: `cs203/frontend`
3. 🔐 Login to ECR
4. 🧪 Test push image to ECR
5. 📝 Document ECR URIs

**Deliverables:**

- ✅ 2 ECR repositories created
- ✅ Test images pushed successfully
- ✅ ECR URIs saved for GitHub Actions

**ECR URIs Format:**

```
<AWS_ACCOUNT_ID>.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/backend
<AWS_ACCOUNT_ID>.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/frontend
```

---

### 🔑 STAGE 4: IAM Roles & Policies (20 mins)

**Goal:** Create permissions for ECS tasks and EC2 instances

**Tasks:**

1. 🔧 Create ECS Task Execution Role (`cs203-task-execution-role`)
2. 🔧 Create ECS Task Role (`cs203-task-role`)
3. 🔧 Create EC2 Instance Role (`cs203-instance-role`)
4. 🔧 Attach Secrets Manager policy (access `cs203/*` secrets)
5. 🔧 Attach CloudWatch Logs policy
6. 🔧 Attach ECR pull policy
7. 🧪 Test role permissions

**Roles Summary:**

**Task Execution Role:** (Used by ECS to setup containers)

- Pull images from ECR
- Fetch secrets from Secrets Manager
- Write logs to CloudWatch

**Task Role:** (Used by running application)

- Application runtime permissions
- Access AWS services if needed (S3, etc.)

**Instance Role:** (Used by EC2 instances)

- Register with ECS cluster
- Pull images
- Report metrics

**Deliverables:**

- ✅ 3 IAM roles created with policies
- ✅ Roles can access `cs203/prod/*` secrets
- ✅ Role ARNs saved for task definitions

---

### 🖥️ STAGE 5: ECS Cluster & Auto Scaling (30 mins)

**Goal:** Create ECS cluster with EC2 capacity

**Tasks:**

1. 🔧 Create ECS Cluster: `cs203-cluster`
2. 🔧 Create Launch Template (t4g.small, ECS-optimized AMI)
3. 🔧 Create Auto Scaling Group (min: 2, max: 3, desired: 2)
4. 🔧 Create Capacity Provider
5. 🔧 Associate Capacity Provider with cluster
6. 🧪 Verify 2 EC2 instances launched
7. 🧪 Verify instances registered with ECS cluster
8. 🔐 Save SSH key for instances

**Launch Template Configuration:**

```yaml
Instance Type: t4g.small
AMI: Amazon ECS-Optimized Amazon Linux 2 (ARM64)
IAM Instance Profile: cs203-instance-role
Security Group: cs203-ecs-sg
User Data: ECS cluster registration script
Key Pair: cs203-ecs-key (create & download)
```

**Auto Scaling Group:**

```yaml
Min Size: 2 (for zero-downtime)
Max Size: 3 (for traffic spikes)
Desired: 2
Availability Zones: 2 (ap-southeast-1a, ap-southeast-1b)
Health Check: EC2 + ECS
```

**Deliverables:**

- ✅ ECS cluster created and active
- ✅ 2 EC2 instances running and registered
- ✅ Capacity provider linked
- ✅ SSH key downloaded for bastion access

**SSH Tunnel Command (for RDS):**

```bash
ssh -i cs203-ecs-key.pem -N -L 5432:$RDS_ENDPOINT:5432 ec2-user@<ecs-instance-ip>
```

---

### 🗺️ STAGE 6: CloudMap Service Discovery (15 mins)

**Goal:** Set up DNS for backend service discovery

**Tasks:**

1. 🔧 Create CloudMap namespace: `cs203.local` (private DNS)
2. 🔧 Create CloudMap service: `backend`
3. 🔧 Configure DNS TTL and health checks
4. 🧪 Verify namespace created
5. 📝 Document backend DNS: `backend.cs203.local`

**CloudMap Configuration:**

```yaml
Namespace: cs203.local
Type: DNS_PRIVATE (VPC only)
Service: backend
  DNS Records: A (IPv4 addresses)
  TTL: 60 seconds
  Health Check: ECS task health
```

**Usage in Frontend:**

```bash
# Frontend environment variable
NEXT_PUBLIC_API_URL=http://backend.cs203.local:8080
```

**Deliverables:**

- ✅ CloudMap namespace `cs203.local` created
- ✅ Backend service will register as `backend.cs203.local`
- ✅ DNS resolution configured

---

### ⚖️ STAGE 7: Application Load Balancer (25 mins)

**Goal:** Set up ALB for routing internet traffic to frontend

**Tasks:**

1. 🔧 Create Application Load Balancer (`cs203-alb`)
2. 🔧 Create Target Group for frontend (`cs203-frontend-tg`)
3. 🔧 Configure health checks (path: `/`, interval: 30s)
4. 🔧 Create HTTP listener (port 80)
5. 🔧 Create listener rules (forward to frontend target group)
6. 🧪 Test ALB DNS endpoint
7. 📝 Document ALB DNS name

**ALB Configuration:**

```yaml
Name: cs203-alb
Scheme: internet-facing
IP Type: IPv4
Subnets: 2 public subnets (different AZs)
Security Group: cs203-alb-sg
```

**Target Group:**

```yaml
Name: cs203-frontend-tg
Protocol: HTTP
Port: 3000
Target Type: IP (for awsvpc network mode)
Health Check:
  Path: /
  Interval: 30 seconds
  Timeout: 5 seconds
  Healthy Threshold: 2
  Unhealthy Threshold: 2
```

**Deliverables:**

- ✅ ALB created and active
- ✅ Target group configured
- ✅ Health checks working
- ✅ ALB DNS name saved

**Access URL:**

```
http://cs203-alb-123456789.ap-southeast-1.elb.amazonaws.com
```

---

### 📋 STAGE 8: ECS Task Definitions (30 mins)

**Goal:** Define how containers should run

**Tasks:**

1. ✏️ Create backend task definition JSON
2. ✏️ Create frontend task definition JSON
3. 🔧 Register backend task definition
4. 🔧 Register frontend task definition
5. 🧪 Verify task definitions registered
6. 📝 Document task definition families

**Backend Task Definition:**

```json
{
  "family": "cs203-backend",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["EC2"],
  "cpu": "512",
  "memory": "512",
  "executionRoleArn": "arn:aws:iam::ACCOUNT:role/cs203-task-execution-role",
  "taskRoleArn": "arn:aws:iam::ACCOUNT:role/cs203-task-role",
  "containerDefinitions": [
    {
      "name": "backend",
      "image": "ACCOUNT.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/backend:latest",
      "cpu": 512,
      "memory": 512,
      "portMappings": [
        {
          "containerPort": 8080,
          "protocol": "tcp"
        }
      ],
      "secrets": [
        {
          "name": "DB_HOST",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:ACCOUNT:secret:cs203/prod/DB_HOST"
        },
        {
          "name": "DB_PORT",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:ACCOUNT:secret:cs203/prod/DB_PORT"
        }
        // ... all other secrets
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

**Frontend Task Definition:**

```json
{
  "family": "cs203-frontend",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["EC2"],
  "cpu": "256",
  "memory": "256",
  "executionRoleArn": "arn:aws:iam::ACCOUNT:role/cs203-task-execution-role",
  "taskRoleArn": "arn:aws:iam::ACCOUNT:role/cs203-task-role",
  "containerDefinitions": [
    {
      "name": "frontend",
      "image": "ACCOUNT.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/frontend:latest",
      "cpu": 256,
      "memory": 256,
      "portMappings": [
        {
          "containerPort": 3000,
          "protocol": "tcp"
        }
      ],
      "secrets": [
        {
          "name": "CLERK_SECRET_KEY",
          "valueFrom": "arn:aws:secretsmanager:ap-southeast-1:ACCOUNT:secret:cs203/prod/CLERK_SECRET_KEY"
        }
        // ... other secrets
      ],
      "environment": [
        {
          "name": "NEXT_PUBLIC_API_URL",
          "value": "http://backend.cs203.local:8080"
        },
        {
          "name": "NODE_ENV",
          "value": "production"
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

**Deliverables:**

- ✅ Backend task definition registered
- ✅ Frontend task definition registered
- ✅ Secrets properly referenced as ARNs
- ✅ CloudWatch log groups created

---

### 🚀 STAGE 9: ECS Services (20 mins)

**Goal:** Deploy and run the applications

**Tasks:**

1. 🔧 Create backend ECS service
2. 🔧 Create frontend ECS service
3. 🧪 Wait for tasks to become healthy
4. 🧪 Verify CloudMap DNS registration
5. 🧪 Verify ALB health checks passing
6. 🧪 Test application via ALB URL

**Backend Service Configuration:**

```yaml
Service Name: cs203-backend-service
Cluster: cs203-cluster
Task Definition: cs203-backend:latest
Desired Count: 2
Launch Type: EC2
Network Mode: awsvpc
Subnets: 2 public subnets
Security Group: cs203-ecs-sg
Service Discovery:
  Namespace: cs203.local
  Service Name: backend
  DNS Name: backend.cs203.local
Deployment Config:
  Min Healthy: 50%
  Max Percent: 200%
  Type: Rolling Update
```

**Frontend Service Configuration:**

```yaml
Service Name: cs203-frontend-service
Cluster: cs203-cluster
Task Definition: cs203-frontend:latest
Desired Count: 2
Launch Type: EC2
Network Mode: awsvpc
Subnets: 2 public subnets
Security Group: cs203-ecs-sg
Load Balancer:
  Target Group: cs203-frontend-tg
  Container: frontend
  Port: 3000
Deployment Config:
  Min Healthy: 50%
  Max Percent: 200%
  Type: Rolling Update
```

**Deliverables:**

- ✅ Backend service running (2 tasks healthy)
- ✅ Frontend service running (2 tasks healthy)
- ✅ CloudMap DNS resolving
- ✅ ALB routing to frontend
- ✅ Frontend can call backend via CloudMap

**Test Commands:**

```bash
# Check service status
aws ecs describe-services \
  --cluster cs203-cluster \
  --services cs203-backend-service cs203-frontend-service

# Test ALB
curl http://<alb-dns-name>

# Test CloudMap DNS (from ECS instance)
ssh -i cs203-ecs-key.pem ec2-user@<ecs-ip>
dig backend.cs203.local
```

---

### 🔄 STAGE 10: GitHub Actions CI/CD (30 mins)

**Goal:** Automate deployments on PR approval

**Tasks:**

1. 🔐 Add GitHub repository secrets
2. ✏️ Update `.github/workflows/deploy.yml`
3. 🧪 Test workflow with dummy commit
4. 🧪 Create test PR and approve
5. 🧪 Verify zero-downtime deployment
6. 📝 Document deployment process

**GitHub Secrets to Add:**

```yaml
AWS_ACCESS_KEY_ID: <your-access-key>
AWS_SECRET_ACCESS_KEY: <your-secret-key>
AWS_ACCOUNT_ID: <your-account-id>
AWS_REGION: ap-southeast-1

ECR_BACKEND_REPOSITORY: cs203/backend
ECR_FRONTEND_REPOSITORY: cs203/frontend

ECS_CLUSTER: cs203-cluster
BACKEND_SERVICE: cs203-backend-service
FRONTEND_SERVICE: cs203-frontend-service
BACKEND_TASK_FAMILY: cs203-backend
FRONTEND_TASK_FAMILY: cs203-frontend

# Frontend build-time env vars
NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY: <from-secrets-manager>
NEXT_PUBLIC_API_URL: http://backend.cs203.local:8080
```

**Updated Workflow:**

```yaml
name: Deploy to AWS ECS

on:
  pull_request_review:
    types: [submitted]
  push:
    branches:
      - main

jobs:
  build-and-push:
    if: github.event.review.state == 'approved' || github.event_name == 'push'
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v3

      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v2

      - name: Configure AWS credentials
        uses: aws-actions/configure-aws-credentials@v2
        with:
          aws-access-key-id: ${{ secrets.AWS_ACCESS_KEY_ID }}
          aws-secret-access-key: ${{ secrets.AWS_SECRET_ACCESS_KEY }}
          aws-region: ${{ secrets.AWS_REGION }}

      - name: Login to ECR
        run: |
          aws ecr get-login-password --region ${{ secrets.AWS_REGION }} | \
          docker login --username AWS --password-stdin \
          ${{ secrets.AWS_ACCOUNT_ID }}.dkr.ecr.${{ secrets.AWS_REGION }}.amazonaws.com

      - name: Build and push backend (multi-arch)
        uses: docker/build-push-action@v4
        with:
          context: ./backend
          platforms: linux/amd64,linux/arm64
          push: true
          tags: |
            ${{ secrets.AWS_ACCOUNT_ID }}.dkr.ecr.${{ secrets.AWS_REGION }}.amazonaws.com/${{ secrets.ECR_BACKEND_REPOSITORY }}:${{ github.sha }}
            ${{ secrets.AWS_ACCOUNT_ID }}.dkr.ecr.${{ secrets.AWS_REGION }}.amazonaws.com/${{ secrets.ECR_BACKEND_REPOSITORY }}:latest

      - name: Build and push frontend (multi-arch)
        uses: docker/build-push-action@v4
        with:
          context: ./frontend
          platforms: linux/amd64,linux/arm64
          push: true
          build-args: |
            NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY=${{ secrets.NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY }}
            NEXT_PUBLIC_API_URL=${{ secrets.NEXT_PUBLIC_API_URL }}
          tags: |
            ${{ secrets.AWS_ACCOUNT_ID }}.dkr.ecr.${{ secrets.AWS_REGION }}.amazonaws.com/${{ secrets.ECR_FRONTEND_REPOSITORY }}:${{ github.sha }}
            ${{ secrets.AWS_ACCOUNT_ID }}.dkr.ecr.${{ secrets.AWS_REGION }}.amazonaws.com/${{ secrets.ECR_FRONTEND_REPOSITORY }}:latest

  deploy:
    needs: build-and-push
    runs-on: ubuntu-latest

    steps:
      - name: Configure AWS credentials
        uses: aws-actions/configure-aws-credentials@v2
        with:
          aws-access-key-id: ${{ secrets.AWS_ACCESS_KEY_ID }}
          aws-secret-access-key: ${{ secrets.AWS_SECRET_ACCESS_KEY }}
          aws-region: ${{ secrets.AWS_REGION }}

      - name: Force new deployment (backend)
        run: |
          aws ecs update-service \
            --cluster ${{ secrets.ECS_CLUSTER }} \
            --service ${{ secrets.BACKEND_SERVICE }} \
            --force-new-deployment

      - name: Force new deployment (frontend)
        run: |
          aws ecs update-service \
            --cluster ${{ secrets.ECS_CLUSTER }} \
            --service ${{ secrets.FRONTEND_SERVICE }} \
            --force-new-deployment

      - name: Wait for services stable
        run: |
          aws ecs wait services-stable \
            --cluster ${{ secrets.ECS_CLUSTER }} \
            --services ${{ secrets.BACKEND_SERVICE }} ${{ secrets.FRONTEND_SERVICE }}
```

**Deliverables:**

- ✅ GitHub Actions workflow updated
- ✅ All secrets added to repository
- ✅ Test deployment successful
- ✅ Zero-downtime confirmed

---

### ✅ STAGE 11: Testing & Verification (30 mins)

**Goal:** Comprehensive end-to-end testing

**Test Checklist:**

**1. Frontend Access:**

```bash
# Access via ALB
curl http://<alb-dns-name>
# Should return HTML

# Browser test
open http://<alb-dns-name>
# Should load application
```

**2. Backend API:**

```bash
# Test health endpoint
curl http://<alb-dns-name>/api/actuator/health
# Should return {"status":"UP"}

# Test authenticated endpoint (via frontend)
# Login and make API calls
```

**3. CloudMap DNS:**

```bash
# SSH into ECS instance
ssh -i cs203-ecs-key.pem ec2-user@<ecs-ip>

# Resolve backend DNS
dig backend.cs203.local

# Should show 2 A records (2 backend task IPs)
```

**4. RDS Connectivity:**

```bash
# From ECS task (check logs)
# Should see Hibernate connection pool messages

# From local (SSH tunnel)
ssh -i cs203-ecs-key.pem -N -L 5432:$RDS_ENDPOINT:5432 ec2-user@<ecs-ip>
psql -h localhost -p 5432 -U postgres -d cs203db_dev
```

**5. CloudWatch Logs:**

```bash
# View backend logs
aws logs tail /ecs/cs203-backend --follow

# View frontend logs
aws logs tail /ecs/cs203-frontend --follow
```

**6. Zero-Downtime Deployment:**

```bash
# Make a code change
# Push to trigger deployment
# Monitor ALB:
#   - Old tasks continue serving
#   - New tasks start
#   - Health checks pass
#   - Traffic shifts to new tasks
#   - Old tasks drain and terminate
#   - No 502/503 errors
```

**7. Auto Scaling:**

```bash
# Check instance count
aws autoscaling describe-auto-scaling-groups \
  --auto-scaling-group-names cs203-asg

# Should show 2 instances

# Simulate load (optional)
# Watch ASG scale to 3 instances
```

**Deliverables:**

- ✅ All endpoints responding
- ✅ Frontend → Backend communication working
- ✅ RDS accessible from tasks
- ✅ Logs streaming to CloudWatch
- ✅ Zero-downtime deployment verified
- ✅ Auto scaling functional

---

### 📝 STAGE 12: Documentation & Monitoring (20 mins)

**Goal:** Document setup and configure monitoring

**Tasks:**

1. 📝 Document ALB endpoint URL
2. 📝 Document SSH tunnel command for RDS
3. 📝 Create deployment runbook
4. 🔧 Set up CloudWatch alarms
5. 🔧 Set up billing alerts
6. 📊 Create cost tracking dashboard

**Documentation to Create:**

**1. Team Access Guide:**

```markdown
# CS203 Production Access

## Application URL

http://<alb-dns-name>

## SSH Access to ECS Instances

ssh -i cs203-ecs-key.pem ec2-user@<instance-ip>

## RDS Access (Local Dev)

ssh -i cs203-ecs-key.pem -N -L 5432:<rds-endpoint>:5432 ec2-user@<instance-ip>

## CloudWatch Logs

Backend: /ecs/cs203-backend
Frontend: /ecs/cs203-frontend

## Deployment

1. Create PR
2. Get approval
3. Merge to main
4. GitHub Actions auto-deploys
```

**2. Cost Monitoring:**

```bash
# Set billing alarm
aws cloudwatch put-metric-alarm \
  --alarm-name cs203-monthly-cost \
  --alarm-description "Alert when monthly cost exceeds $50" \
  --metric-name EstimatedCharges \
  --namespace AWS/Billing \
  --statistic Maximum \
  --period 21600 \
  --evaluation-periods 1 \
  --threshold 50 \
  --comparison-operator GreaterThanThreshold
```

**3. CloudWatch Alarms:**

```bash
# High CPU alarm
aws cloudwatch put-metric-alarm \
  --alarm-name cs203-high-cpu \
  --alarm-description "Alert when ECS CPU > 80%" \
  --metric-name CPUUtilization \
  --namespace AWS/ECS \
  --statistic Average \
  --period 300 \
  --evaluation-periods 2 \
  --threshold 80 \
  --comparison-operator GreaterThanThreshold \
  --dimensions Name=ClusterName,Value=cs203-cluster
```

**Deliverables:**

- ✅ Complete access documentation
- ✅ Billing alerts configured
- ✅ CloudWatch alarms set
- ✅ Cost tracking enabled
- ✅ Team onboarding guide

---

## 🎯 Success Criteria

### ✅ Deployment Complete When:

- [ ] Frontend accessible via ALB URL
- [ ] Backend accessible via CloudMap DNS from frontend
- [ ] RDS accessible from ECS tasks (check logs)
- [ ] RDS accessible from local dev via SSH tunnel
- [ ] GitHub Actions deploys on PR approval
- [ ] Zero-downtime deployments working
- [ ] CloudWatch logs streaming
- [ ] Cost monitoring enabled
- [ ] Team can access and deploy

---

## 📊 Post-Deployment Checklist

### Daily:

- [ ] Check CloudWatch logs for errors
- [ ] Monitor application performance

### Weekly:

- [ ] Review AWS costs (should be ~$28/month)
- [ ] Check for failed deployments
- [ ] Review CloudWatch metrics

### Monthly:

- [ ] Verify AWS credits balance
- [ ] Review and optimize costs
- [ ] Update dependencies
- [ ] Rotate secrets if needed

---

## 🆘 Troubleshooting Quick Reference

### Issue: Tasks not starting

```bash
# Check service events
aws ecs describe-services --cluster cs203-cluster --services cs203-backend-service

# Check task stopped reason
aws ecs list-tasks --cluster cs203-cluster --desired-status STOPPED

# View task logs
aws logs tail /ecs/cs203-backend --since 1h
```

### Issue: ALB health checks failing

```bash
# Check target health
aws elbv2 describe-target-health --target-group-arn <tg-arn>

# SSH into instance and test
ssh -i cs203-ecs-key.pem ec2-user@<ecs-ip>
curl http://<task-ip>:3000
```

### Issue: Backend can't connect to RDS

```bash
# Check security group rules
aws ec2 describe-security-groups --group-ids <rds-sg-id>

# Verify RDS endpoint in secrets
aws secretsmanager get-secret-value --secret-id cs203/prod/DB_HOST

# Check backend logs
aws logs tail /ecs/cs203-backend --filter-pattern "SQLException"
```

### Issue: CloudMap DNS not resolving

```bash
# Check CloudMap service
aws servicediscovery list-services

# Test DNS from ECS instance
ssh -i cs203-ecs-key.pem ec2-user@<ecs-ip>
dig backend.cs203.local
nslookup backend.cs203.local
```

---

## 📞 Support Resources

- **AWS Documentation:** https://docs.aws.amazon.com/ecs/
- **Cost Calculator:** https://calculator.aws/
- **CloudWatch Console:** https://console.aws.amazon.com/cloudwatch/
- **ECS Console:** https://console.aws.amazon.com/ecs/

---

**Last Updated:** November 6, 2025  
**Architecture:** ECS EC2 with Auto Scaling, CloudMap, RDS  
**Cost:** ~$28.80/month (~$23/month with t4g trial)  
**Deployment:** Zero-downtime via GitHub Actions
