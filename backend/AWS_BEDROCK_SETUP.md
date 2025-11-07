# AWS Bedrock HTS Code Classification - Quick Setup

## 🚀 Quick Start (5 minutes)

### Prerequisites

- AWS Account with credits
- PostgreSQL database with pgvector support

### Step 1: AWS Configuration (2 min)

1. **Get your AWS credentials**:

   - Go to AWS Console → IAM → Users → Security Credentials
   - Create access key if you don't have one

2. **Set environment variables**:

   ```bash
   # Add to your .env file
   AWS_ACCESS_KEY_ID=your_access_key_here
   AWS_SECRET_ACCESS_KEY=your_secret_key_here
   AWS_REGION=ap-southeast-1  # Singapore region for Cohere
   ```

3. **Enable Bedrock Cohere Embed V4 model**:
   - Go to AWS Console → Bedrock → **Model access** (left sidebar)
   - **Switch to ap-southeast-1 (Singapore) region** in top-right corner
   - Click "Manage model access" or "Modify model access"
   - Find and enable "**Cohere Embed Multilingual**" (Model ID: `cohere.embed-v4:0`)
   - Click "Save changes" (usually approved instantly)

### Step 2: Database Setup (1 min)

```bash
# The migration will run automatically on next startup
# It adds pgvector extension and embedding column
./mvnw spring-boot:run
```

### Step 3: Generate Embeddings (2-5 min, one-time)

```bash
# Set this environment variable
export GENERATE_EMBEDDINGS=true

# Run the application
./mvnw spring-boot:run

# Watch the progress in logs
# Uses batch processing for fast generation (~100 codes per API call)
# This will cost approximately $1.30 using your AWS credits
```

### Step 4: Test It!

```bash
# Once embeddings are generated, test the search:
curl -X POST http://localhost:8080/api/v1/hts/search \
  -H "Content-Type: application/json" \
  -d '{
    "productDescription": "wireless bluetooth headphones",
    "countryCode": "USA",
    "limit": 5,
    "searchMethod": "HYBRID"
  }'
```

## 📊 What This Costs

Using your AWS credits (Cohere Embed V4 pricing):

| Item                                         | Cost     |
| -------------------------------------------- | -------- |
| One-time embedding generation (12,941 codes) | ~$1.30   |
| Per search query                             | ~$0.0001 |
| 10,000 searches/month                        | ~$1.00   |

**Total to get started**: $1.30 (one-time)

**Benefits of Cohere V4**:

- ✅ Multilingual support (108+ languages including Chinese, Malay)
- ✅ Multimodal capable (can extend to image search later)
- ✅ Optimized for Singapore region
- ✅ Native batch processing (faster embedding generation)

## ✅ Verification Checklist

- [ ] AWS credentials set in environment
- [ ] Bedrock Titan model access enabled
- [ ] Database migration completed (V11)
- [ ] Embeddings generated (check logs for "✓ completed successfully")
- [ ] Test search returns results

## 🔍 Verify Embeddings Generated

```sql
-- Check embedding status
SELECT
    COUNT(*) as total_codes,
    COUNT(description_embedding) as with_embeddings,
    ROUND(COUNT(description_embedding) * 100.0 / COUNT(*), 2) as percent_complete
FROM hts_codes;

-- Should show 100% if generation completed
```

## 🚨 Common Issues

### "pgvector extension not available"

**Solution**: Your PostgreSQL version must be 11+, or use a managed service that supports pgvector (AWS RDS 15.2+, Supabase, etc.)

### "Bedrock AccessDeniedException"

**Solution**:

1. Check model access is enabled in AWS Console
2. Verify your IAM user has `bedrock:InvokeModel` permission

### "Embeddings not generating"

**Solution**:

```bash
# Make sure variable is set
echo $GENERATE_EMBEDDINGS  # Should output: true

# Check AWS credentials are valid
aws sts get-caller-identity
```

## 📚 Full Documentation

See [docs/backend/feature/hts-code-ai-classification.md](../docs/backend/feature/hts-code-ai-classification.md) for complete documentation including:

- API usage examples
- Integration guides
- Performance tuning
- Troubleshooting

## 💡 After Setup

Once setup is complete, **turn off embedding generation**:

```bash
# In .env file or environment
export GENERATE_EMBEDDINGS=false

# Or remove the variable entirely
# Only needs to run once unless you add new HTS codes
```

## 🎯 Next Steps

1. Integrate into your tariff calculator UI
2. Add HTS code suggestions in product forms
3. Monitor usage and costs in AWS Console
4. Consider caching frequent queries for better performance

---

**Questions?** See the full documentation or check the troubleshooting section.
