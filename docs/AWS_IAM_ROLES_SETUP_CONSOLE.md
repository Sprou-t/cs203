# AWS IAM Roles Setup (Console Method)

> **Stage**: STAGE 4 - IAM Roles & Policies  
> **Time**: 15 minutes  
> **Cost**: $0 (FREE)  
> **Why**: Your IAM user doesn't have `iam:CreateRole` permissions via CLI

---

## Prerequisites

- AWS Console access to account `108782083795`
- User with IAM permissions (admin user or user with IAMFullAccess policy)

---

## Role 1: ECS Task Execution Role

**Purpose**: Allows ECS to pull Docker images from ECR and fetch secrets from Secrets Manager.

### Steps:

1. Go to **IAM Console** → **Roles** → **Create role**
2. **Trusted entity type**: AWS service
3. **Use case**: Elastic Container Service → **Elastic Container Service Task**
4. Click **Next**
5. **Permissions policies**: Search and select:
   - ✅ `AmazonECSTaskExecutionRolePolicy` (AWS managed)
6. Click **Next**
7. **Role name**: `cs203-task-execution-role`
8. **Description**: `ECS task execution role for cs203 - pulls images and secrets`
9. Click **Create role**

### Add Custom Secrets Manager Policy:

1. Find the newly created role: **cs203-task-execution-role**
2. Click on it → **Permissions** tab → **Add permissions** → **Create inline policy**
3. Switch to **JSON** tab and paste:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": ["secretsmanager:GetSecretValue"],
      "Resource": "arn:aws:secretsmanager:ap-southeast-1:108782083795:secret:cs203/*"
    }
  ]
}
```

4. Click **Review policy**
5. **Name**: `CS203SecretsManagerAccess`
6. Click **Create policy**

**✅ Role 1 Complete** - Copy the **Role ARN** (should be `arn:aws:iam::108782083795:role/cs203-task-execution-role`)

---

## Role 2: ECS Task Role

**Purpose**: Permissions for the application running inside containers (runtime permissions).

### Steps:

1. Go to **IAM Console** → **Roles** → **Create role**
2. **Trusted entity type**: AWS service
3. **Use case**: Elastic Container Service → **Elastic Container Service Task**
4. Click **Next**
5. **Permissions policies**: Search and select:
   - ✅ `CloudWatchLogsFullAccess` (AWS managed) - for logging
6. Click **Next**
7. **Role name**: `cs203-task-role`
8. **Description**: `ECS task role for cs203 application runtime permissions`
9. Click **Create role**

### Add Custom Policies (if needed for your app):

If your backend needs AWS SDK access (e.g., Bedrock, S3), add those policies here.

For now, we'll keep it minimal (just CloudWatch Logs).

**✅ Role 2 Complete** - Copy the **Role ARN** (should be `arn:aws:iam::108782083795:role/cs203-task-role`)

---

## Role 3: EC2 Instance Role (for ECS Container Instances)

**Purpose**: Allows EC2 instances to register with ECS cluster and send logs to CloudWatch.

### Steps:

1. Go to **IAM Console** → **Roles** → **Create role**
2. **Trusted entity type**: AWS service
3. **Use case**: **EC2**
4. Click **Next**
5. **Permissions policies**: Search and select:
   - ✅ `AmazonEC2ContainerServiceforEC2Role` (AWS managed)
   - ✅ `CloudWatchLogsFullAccess` (AWS managed)
6. Click **Next**
7. **Role name**: `cs203-instance-role`
8. **Description**: `EC2 instance role for ECS container instances in cs203 cluster`
9. Click **Create role**

**✅ Role 3 Complete** - Copy the **Role ARN** (should be `arn:aws:iam::108782083795:role/cs203-instance-role`)

---

## Verification Checklist

After creating all 3 roles, verify:

- [ ] **cs203-task-execution-role** exists with:
  - ✅ Trust relationship: `ecs-tasks.amazonaws.com`
  - ✅ Policies: `AmazonECSTaskExecutionRolePolicy` + `CS203SecretsManagerAccess` (inline)
- [ ] **cs203-task-role** exists with:
  - ✅ Trust relationship: `ecs-tasks.amazonaws.com`
  - ✅ Policies: `CloudWatchLogsFullAccess`
- [ ] **cs203-instance-role** exists with:
  - ✅ Trust relationship: `ec2.amazonaws.com`
  - ✅ Policies: `AmazonEC2ContainerServiceforEC2Role` + `CloudWatchLogsFullAccess`

---

## Save the ARNs

Once all roles are created, save these ARNs (you'll need them in STAGE 8 for task definitions):

```bash
# Task Execution Role ARN
arn:aws:iam::108782083795:role/cs203-task-execution-role

# Task Role ARN
arn:aws:iam::108782083795:role/cs203-task-role

# Instance Role ARN (for Launch Template in STAGE 5)
arn:aws:iam::108782083795:role/cs203-instance-role
```

---

## Next Step

After creating all 3 roles, return to the chat and confirm:

- "IAM roles created, here are the ARNs: ..."

Then we proceed to **STAGE 5: ECS Cluster + Auto Scaling Group** (⚠️ FIRST PAID RESOURCE - $24.20/month for 2x t4g.small instances).

---

## Troubleshooting

### "Access Denied" when creating roles

- You need to be logged in as an **admin user** or a user with **IAMFullAccess** policy
- If you don't have access, ask your AWS account admin to create these roles using this guide

### Can't find "Elastic Container Service Task" use case

- Make sure you selected **AWS service** as trusted entity type first
- Look under "Use cases for other AWS services" → expand "Elastic Container Service"

### Forgot to copy ARN

- Go to **IAM** → **Roles** → Click role name → Copy **ARN** from the top

---

## Alternative: CLI Method (If You Get IAM Permissions)

If your admin grants you IAM permissions, come back to the chat and I'll run the CLI commands to create these roles automatically.

Required permissions:

- `iam:CreateRole`
- `iam:AttachRolePolicy`
- `iam:PutRolePolicy`
- `iam:CreateInstanceProfile` (for EC2 instance role)
- `iam:AddRoleToInstanceProfile`
