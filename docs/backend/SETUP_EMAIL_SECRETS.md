# Email Notification Setup for Production

## AWS Secrets Manager Configuration

You need to add the following 3 secrets to AWS Secrets Manager for the email notification feature to work in production.

### 1. RESEND_API_KEY

```bash
aws secretsmanager create-secret \
    --name "cs203/prod/RESEND_API_KEY" \
    --secret-string "re_WNBLkBbL_AV9xZL6ikPYKuXZVcutLctmv" \
    --region ap-southeast-1
```

**OR via AWS Console:**

- Navigate to: AWS Secrets Manager > Secrets
- Click "Store a new secret"
- Secret type: Other type of secret
- Key/value pairs:
  - Plaintext: `re_WNBLkBbL_AV9xZL6ikPYKuXZVcutLctmv`
- Secret name: `cs203/prod/RESEND_API_KEY`
- Region: `ap-southeast-1`

---

### 2. RESEND_FROM_EMAIL

```bash
aws secretsmanager create-secret \
    --name "cs203/prod/RESEND_FROM_EMAIL" \
    --secret-string "noreply@tariffease.org" \
    --region ap-southeast-1
```

**OR via AWS Console:**

- Navigate to: AWS Secrets Manager > Secrets
- Click "Store a new secret"
- Secret type: Other type of secret
- Key/value pairs:
  - Plaintext: `noreply@tariffease.org`
- Secret name: `cs203/prod/RESEND_FROM_EMAIL`
- Region: `ap-southeast-1`

---

### 3. EMAIL_ENABLED

```bash
aws secretsmanager create-secret \
    --name "cs203/prod/EMAIL_ENABLED" \
    --secret-string "true" \
    --region ap-southeast-1
```

**OR via AWS Console:**

- Navigate to: AWS Secrets Manager > Secrets
- Click "Store a new secret"
- Secret type: Other type of secret
- Key/value pairs:
  - Plaintext: `true`
- Secret name: `cs203/prod/EMAIL_ENABLED`
- Region: `ap-southeast-1`

---

## Verify Secrets

After creating the secrets, verify they exist:

```bash
aws secretsmanager describe-secret --secret-id "cs203/prod/RESEND_API_KEY" --region ap-southeast-1
aws secretsmanager describe-secret --secret-id "cs203/prod/RESEND_FROM_EMAIL" --region ap-southeast-1
aws secretsmanager describe-secret --secret-id "cs203/prod/EMAIL_ENABLED" --region ap-southeast-1
```

## Update ECS Task Definition

The secrets are already configured in `aws-task-def-backend.json`:

- ✅ RESEND_API_KEY
- ✅ RESEND_FROM_EMAIL
- ✅ EMAIL_ENABLED

No changes needed to the task definition!

## Email Schedule

The email notification system will:

- ✅ Run at **9 AM** and **9 PM** daily (Singapore Time - UTC+8)
- ✅ Fetch new trade news from Perplexity API
- ✅ Create notifications in database for all users
- ✅ Send email digest to all registered users

### Development Mode (Currently Commented Out)

To test locally every 2 minutes, uncomment this line in `NewsProcessingService.java`:

```java
// @Scheduled(cron = "0 0/2 * * * *")  // Development: Every 2 minutes
```

And comment out the production line:

```java
// @Scheduled(cron = "0 0 9,21 * * *")  // Production: 9 AM and 9 PM
```

---

## Domain Configuration (Already Done ✅)

Your domain `tariffease.org` is already verified in Resend with DNS records configured in AWS Route 53:

- ✅ SPF Record
- ✅ DKIM Records
- ✅ DMARC Record

Emails will be sent from: **TariffEase <noreply@tariffease.org>**

---

## API Quota (Free Tier)

Resend Free Tier Limits:

- **100 emails per day**
- **3,000 emails per month**

With 8 users:

- Each scheduled run = 8 emails
- Daily (2 runs) = 16 emails
- Monthly (60 runs) = 480 emails

You're well within the free tier limits! 🎉

---

## Troubleshooting

If emails are not being sent in production:

1. Check ECS logs:

```bash
aws logs tail /ecs/cs203-backend --follow --region ap-southeast-1
```

2. Look for:

   - `"Scheduled news processing completed"` - News fetch successful
   - `"Sending email digest to X users"` - Email service triggered
   - `"Successfully sent email"` - Resend API success
   - `"Resend API Error"` - Check error message

3. Verify secrets are accessible:

```bash
aws secretsmanager get-secret-value --secret-id "cs203/prod/RESEND_API_KEY" --region ap-southeast-1
```

4. Check Resend dashboard: https://resend.com/emails
   - View sent emails
   - Check delivery status
   - Monitor bounce rate

---

## Next Steps

1. ✅ Create the 3 AWS Secrets Manager entries above
2. ✅ Deploy backend to ECS
3. ✅ Wait until 9 AM or 9 PM for first scheduled run
4. ✅ Check CloudWatch logs for success
5. ✅ Verify users receive emails in their inbox
6. ✅ Check Resend dashboard for delivery status

---

## Manual Testing in Production

To manually trigger news processing and email sending:

```bash
curl -X POST "https://your-backend-url.com/api/admin/newsroom/process" \
    -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

This will immediately:

1. Fetch new trade news
2. Create notifications
3. Send emails to all users
