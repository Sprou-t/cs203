# Attach AWS Permissions to `weibin` IAM User

> **Purpose**: Grant `weibin` user full permissions to continue ECS deployment via CLI  
> **Time**: 5 minutes  
> **Who**: AWS account admin (or user with IAM permissions)

---

## Required Managed Policies

Attach these **4 AWS Managed Policies** to the `weibin` IAM user:

1. ✅ **AutoScalingFullAccess** - Create Auto Scaling Groups
2. ✅ **ElasticLoadBalancingFullAccess** - Create Application Load Balancers
3. ✅ **AmazonECS_FullAccess** - Full ECS permissions (cluster, services, tasks, capacity providers)
4. ✅ **IAMReadOnlyAccess** - Read IAM roles (optional but helpful for verification)

---

## Step-by-Step Instructions (AWS Console)

### 1. Navigate to IAM Users

1. Sign in to **AWS Console** as an **admin user** (someone with IAM permissions)
2. Go to: https://console.aws.amazon.com/iam/
3. Click **Users** in the left sidebar
4. Search for and click on user: **`weibin`**

---

### 2. Attach Policy #1: AutoScalingFullAccess

1. On the `weibin` user page, click the **"Permissions"** tab
2. Click **"Add permissions"** → **"Attach policies directly"**
3. In the search box, type: **`AutoScalingFullAccess`**
4. ✅ Check the box next to **AutoScalingFullAccess**
5. Click **"Next"**
6. Click **"Add permissions"**

**✅ Policy 1 attached**

---

### 3. Attach Policy #2: ElasticLoadBalancingFullAccess

1. Still on the `weibin` user page, click **"Add permissions"** → **"Attach policies directly"**
2. In the search box, type: **`ElasticLoadBalancingFullAccess`**
3. ✅ Check the box next to **ElasticLoadBalancingFullAccess**
4. Click **"Next"**
5. Click **"Add permissions"**

**✅ Policy 2 attached**

---

### 4. Attach Policy #3: AmazonECS_FullAccess

1. Click **"Add permissions"** → **"Attach policies directly"**
2. In the search box, type: **`AmazonECS_FullAccess`**
3. ✅ Check the box next to **AmazonECS_FullAccess**
4. Click **"Next"**
5. Click **"Add permissions"**

**✅ Policy 3 attached**

---

### 5. Attach Policy #4: IAMReadOnlyAccess (Optional but Recommended)

1. Click **"Add permissions"** → **"Attach policies directly"**
2. In the search box, type: **`IAMReadOnlyAccess`**
3. ✅ Check the box next to **IAMReadOnlyAccess**
4. Click **"Next"**
5. Click **"Add permissions"**

**✅ Policy 4 attached**

---

## Verification

After attaching all policies, verify on the `weibin` user page:

**Permissions** tab should show these **Policies**:

- ✅ AutoScalingFullAccess
- ✅ ElasticLoadBalancingFullAccess
- ✅ AmazonECS_FullAccess
- ✅ IAMReadOnlyAccess
- ✅ (Any existing policies like EC2, ECR, Secrets Manager)

---

## Alternative: Attach All at Once (Faster)

Instead of attaching one-by-one, you can attach all 4 policies in a single step:

1. Go to **IAM** → **Users** → **`weibin`**
2. Click **"Add permissions"** → **"Attach policies directly"**
3. Search and check **ALL 4 policies**:
   - ✅ AutoScalingFullAccess
   - ✅ ElasticLoadBalancingFullAccess
   - ✅ AmazonECS_FullAccess
   - ✅ IAMReadOnlyAccess
4. Click **"Next"**
5. Click **"Add permissions"**

**Done in 1 step!**

---

## After Attaching Permissions

Come back to the chat and confirm:

- **"Permissions attached to weibin user"**

Then I'll continue creating:

- ✅ Auto Scaling Group (2x t4g.small instances) - **⚠️ FIRST COST: $24.20/month**
- ✅ ECS Capacity Provider
- ✅ CloudMap Service Discovery
- ✅ Application Load Balancer
- ✅ ECS Task Definitions & Services
- ✅ GitHub Actions CI/CD

---

## Troubleshooting

### "You need permissions to perform this action"

- You're not logged in as an admin user
- Ask someone with **IAMFullAccess** or **AdministratorAccess** to do this for you

### Can't find the policies

- Make sure you're searching in the **"Attach policies directly"** section
- The policy names are case-sensitive (use exact names above)

### Policies already attached

- If some policies are already attached (e.g., you see them in the list), skip those
- Only attach the missing ones

---

## What These Policies Do

| Policy                             | What It Allows                                                      |
| ---------------------------------- | ------------------------------------------------------------------- |
| **AutoScalingFullAccess**          | Create/manage Auto Scaling Groups (EC2 instance scaling)            |
| **ElasticLoadBalancingFullAccess** | Create/manage Application Load Balancers (ALB)                      |
| **AmazonECS_FullAccess**           | Full control over ECS clusters, services, tasks, capacity providers |
| **IAMReadOnlyAccess**              | Read IAM roles/policies (useful for verification, not required)     |

---

## Security Note

These are **full access** policies for their respective services. If you want more restrictive permissions, you can create custom policies scoped to `cs203-*` resources only. But for development/deployment, full access is standard and makes troubleshooting easier.

---

## Next Steps

After permissions are attached:

1. Return to the chat
2. Confirm: "Permissions attached"
3. I'll continue with STAGE 5 (Auto Scaling Group creation)
4. **⚠️ This will start billing** at ~$24.20/month for 2x t4g.small instances
