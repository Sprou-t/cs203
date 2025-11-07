# AWS Resource ARNs

> **Purpose**: Centralized reference for all AWS resource ARNs used in cs203 deployment  
> **Last Updated**: November 6, 2025

---

## IAM Roles

### Task Execution Role

```
arn:aws:iam::108782083795:role/cs203-task-execution-role
```

- **Purpose**: ECS pulls Docker images from ECR and secrets from Secrets Manager
- **Policies**: AmazonECSTaskExecutionRolePolicy, CS203SecretsManagerAccess (inline)

### Task Role

```
arn:aws:iam::108782083795:role/cs203-task-role
```

- **Purpose**: Application runtime permissions (CloudWatch Logs, AWS SDK calls)
- **Policies**: CloudWatchLogsFullAccess

### Instance Role

```
arn:aws:iam::108782083795:role/cs203-instance-role
```

- **Purpose**: EC2 instances register with ECS cluster and send logs
- **Policies**: AmazonEC2ContainerServiceforEC2Role, CloudWatchLogsFullAccess

---

## ECR Repositories

### Backend

```
108782083795.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/backend
```

- **Latest Image**: sha256:02a00ead5ef9b6af99ad932b6d60672c41c17ed71c5365e8d604388ec54767cf
- **Size**: 541MB

### Frontend

```
108782083795.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/frontend
```

- **Latest Image**: sha256:31faf20c06b3fa6710b43ba39dc6eb539a0706fbf3ed323765521718d6db0514
- **Size**: 301MB

---

## VPC & Networking

### VPC

```
vpc-08c9a628c0094cd49
```

- **Type**: Default VPC
- **Region**: ap-southeast-1

### Subnets (Public)

```
subnet-07d59cfb2b496c24c (ap-southeast-1a)
subnet-0c984f34de0d619b6 (ap-southeast-1b)
subnet-032c1e020b399a582 (ap-southeast-1c)
```

### Security Groups

#### ALB Security Group

```
sg-0c813e62dc321027b (cs203-alb-sg)
```

- **Ingress**: Port 80 from 0.0.0.0/0

#### ECS Security Group

```
sg-0d1481453d52b57be (cs203-ecs-sg)
```

- **Ingress**:
  - Port 3000 from ALB SG (frontend traffic)
  - Port 8080 from self (backend internal)
  - Port 22 from 202.166.74.12/32 (SSH tunnel)

#### RDS Security Group

```
sg-04e26171a1cc82e69
```

- **Ingress**:
  - Port 5432 from sg-0b7b162835d3e6a60 (bastion)
  - Port 5432 from ECS SG (production access)

---

## RDS Database

### Endpoint

```
cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com:5432
```

- **Instance**: db.t3.micro (free tier)
- **Engine**: PostgreSQL
- **Access**: VPC-only

---

## Secrets Manager

### Namespace

```
cs203/prod/*
```

- **Total Secrets**: 21
- **Key Secret**: DB_HOST (set to RDS endpoint)

---

## ECS Cluster

### Cluster ARN

```
arn:aws:ecs:ap-southeast-1:108782083795:cluster/cs203-cluster
```

- **Status**: ACTIVE
- **Registered Instances**: 2
- **Capacity Provider**: cs203-capacity-provider

### Container Instances

```
Instance 1: i-036e11d22bd49df17 (IP: 47.130.153.186)
Instance 2: i-0b64a634c359fee2a (IP: 52.74.126.151)
```

- **Type**: t4g.small (ARM64)
- **CPU**: 2048 units (2 vCPU) each
- **Memory**: 1934 MB available each

---

## CloudMap Service Discovery

### Namespace

```
ns-qplqswmr556dbttn (cs203.local)
```

- **Type**: DNS_PRIVATE
- **VPC**: vpc-08c9a628c0094cd49

### Backend Service

```
srv-ds7vp2yt6bjgrztp (backend.cs203.local)
```

- **ARN**: arn:aws:servicediscovery:ap-southeast-1:108782083795:service/srv-ds7vp2yt6bjgrztp
- **DNS Record**: A record, TTL=10s
- **Health Check**: Custom (FailureThreshold=1)

---

## Auto Scaling Group

### ASG ARN

```
arn:aws:autoscaling:ap-southeast-1:108782083795:autoScalingGroup:87e254bd-6652-478a-a316-974cb43468d1:autoScalingGroupName/cs203-asg
```

- **Min**: 2, **Max**: 3, **Desired**: 2
- **Launch Template**: lt-07abd4302c40e5dbd (cs203-lt)
- **Instance Type**: t4g.small (ARM64)
- **SSH Key**: cs203-ecs-key.pem

---

## Application Load Balancer

### ALB ARN

```
arn:aws:elasticloadbalancing:ap-southeast-1:108782083795:loadbalancer/app/cs203-alb/0fcf2ababab4b2f0
```

- **DNS Name**: cs203-alb-1967407801.ap-southeast-1.elb.amazonaws.com
- **Status**: Provisioning → Active
- **Scheme**: internet-facing
- **Type**: application
- **Security Group**: sg-0c813e62dc321027b (cs203-alb-sg)

### Frontend Target Group

```
arn:aws:elasticloadbalancing:ap-southeast-1:108782083795:targetgroup/cs203-frontend-tg/815d7254065cc123
```

- **Port**: 3000 (HTTP)
- **Target Type**: IP
- **Health Check**: HTTP GET / (30s interval, 2 healthy, 3 unhealthy)

### HTTP Listener

```
arn:aws:elasticloadbalancing:ap-southeast-1:108782083795:listener/app/cs203-alb/0fcf2ababab4b2f0/14b9722f089a1930
```

- **Port**: 80 (HTTP)
- **Default Action**: Forward to cs203-frontend-tg

---

## Resources To Be Created

### ECS Task Definitions

```
cs203-backend (STAGE 8)
cs203-frontend (STAGE 8)
```

### ECS Services

```
cs203-backend-service (STAGE 9)
cs203-frontend-service (STAGE 9)
```
