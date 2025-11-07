# AI-Powered HTS Code Classification

## Overview

This feature uses AWS Bedrock's **Cohere Embed Multilingual V4** model to provide semantic search for HTS codes. Users can describe a product in natural language (in 108+ languages!), and the system returns the most relevant HTS codes ranked by similarity.

**Why Cohere Embed V4?**

- ✅ **State-of-the-art**: Latest multimodal embedding model (text, images, documents)
- ✅ **Regional availability**: Available in AWS Singapore region (ap-southeast-1)
- ✅ **Multilingual**: Supports 108+ languages including English, Chinese, Malay, Tamil, etc.
- ✅ **Optimized for search**: Specialized input types for indexing vs querying
- ✅ **High accuracy**: 1024-dimensional vectors provide excellent classification
- ✅ **Future-ready**: Can extend to image-based product classification later

## Architecture

```
User Query → Spring Boot → AWS Bedrock (embeddings) → PostgreSQL (pgvector) → Ranked Results
```

### Components

1. **AWS Bedrock**: Generates 1024-dimensional embeddings using Cohere Embed Multilingual V4
2. **PostgreSQL + pgvector**: Stores and searches vector embeddings efficiently
3. **Spring Boot Services**:
   - `EmbeddingService`: Communicates with AWS Bedrock using Cohere V4 API
   - `HtsCodeSearchService`: Performs vector similarity searches
   - `HtsCodeSearchController`: Exposes REST API

## Prerequisites

### 1. AWS Account Setup

1. **Get AWS Credentials**:

   ```bash
   # Set environment variables
   export AWS_ACCESS_KEY_ID=your_access_key
   export AWS_SECRET_ACCESS_KEY=your_secret_key
   export AWS_REGION=ap-southeast-1  # Singapore region for Cohere Embed
   ```

2. **Enable Bedrock Access**:

   - Go to AWS Console → Bedrock → **Model access** (left sidebar)
   - **Important**: Switch to **ap-southeast-1** (Singapore) region
   - Find and enable "**Cohere Embed Multilingual**" (Model ID: `cohere.embed-multilingual-v3` or `cohere.embed-v4:0`)
   - Click "Save changes" and wait for approval (usually instant for standard accounts)

3. **Verify Access**:
   ```bash
   aws bedrock list-foundation-models --region ap-southeast-1 | grep -i cohere
   ```

### 2. Database Setup

The pgvector extension must be installed in your PostgreSQL database:

```sql
-- Connect to your database
\c your_database

-- Install pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Verify installation
SELECT * FROM pg_extension WHERE extname = 'vector';
```

**Note**: If you're using a managed PostgreSQL service:

- **AWS RDS**: pgvector is available for PostgreSQL 15.2+
- **Azure Database**: Request pgvector extension support
- **Google Cloud SQL**: pgvector available in PostgreSQL 14+
- **Supabase**: pgvector pre-installed

## Initial Setup

### Step 1: Run Database Migration

The migration `V11__add_vector_search.sql` will:

- Enable pgvector extension
- Add `description_embedding` column to `hts_codes` table
- Create vector similarity index

```bash
# Migration runs automatically on startup (Flyway)
./mvnw spring-boot:run
```

### Step 2: Generate Embeddings (One-Time)

Generate embeddings for all HTS codes (~12,941 records):

```bash
# Set environment variable
export GENERATE_EMBEDDINGS=true
export AWS_ACCESS_KEY_ID=your_key
export AWS_SECRET_ACCESS_KEY=your_secret
export AWS_REGION=us-east-1

# Run application (will generate embeddings on startup)
./mvnw spring-boot:run
```

**Expected Output**:

```
Starting HTS Code Embedding Generation
Found 12941 total HTS codes in database
Processing batch 1 (100 codes)...
Progress: 50/12941 codes processed (50 updated, 0 errors)
Progress: 100/12941 codes processed (100 updated, 0 errors)
...
✓ Embedding generation completed successfully
```

**Time Estimate**: ~20-30 minutes (with rate limiting)
**Cost Estimate**: ~$1.30 (AWS Titan pricing: $0.0001 per request)

### Step 3: Verify Embeddings

```sql
-- Check how many codes have embeddings
SELECT
    COUNT(*) as total_codes,
    COUNT(description_embedding) as codes_with_embeddings,
    COUNT(*) - COUNT(description_embedding) as codes_without_embeddings
FROM hts_codes;

-- Sample a few embeddings
SELECT hts_code, brief_description,
       array_length(description_embedding::float[], 1) as embedding_dimension
FROM hts_codes
WHERE description_embedding IS NOT NULL
LIMIT 5;
```

## API Usage

### Endpoint 1: Advanced Search (POST)

**URL**: `POST /api/v1/hts/search`

**Request Body**:

```json
{
  "productDescription": "wireless bluetooth headphones with active noise cancellation",
  "countryCode": "USA",
  "limit": 10,
  "searchMethod": "HYBRID"
}
```

**Search Methods**:

- `VECTOR`: Pure semantic similarity (best for ambiguous descriptions)
- `HYBRID`: Vector search + keyword boosting (recommended, default)
- `FULLTEXT`: PostgreSQL text search fallback (if vector unavailable)

**Response**:

```json
[
  {
    "htsCodeId": 8523,
    "htsCode": "8518302000",
    "briefDescription": "Headphones and earphones, whether or not combined with a microphone",
    "countryCode": "USA",
    "quantity1Code": "NO",
    "quantity2Code": null,
    "similarityScore": 0.92,
    "confidenceLevel": "HIGH",
    "matchExplanation": "Strong semantic match - recommended classification"
  },
  {
    "htsCodeId": 8524,
    "htsCode": "8518309000",
    "briefDescription": "Other headphones, earphones and combined microphone/speaker sets",
    "countryCode": "USA",
    "quantity1Code": "NO",
    "quantity2Code": null,
    "similarityScore": 0.87,
    "confidenceLevel": "HIGH",
    "matchExplanation": "Strong semantic match - recommended classification"
  }
]
```

### Endpoint 2: Simple Search (GET)

**URL**: `GET /api/v1/hts/search/simple?query=bluetooth+headphones&country=USA&limit=5`

**Response**: Same format as POST endpoint

### Confidence Levels

Results include automated confidence scoring:

| Score Range | Level    | Recommendation                    |
| ----------- | -------- | --------------------------------- |
| 0.85 - 1.00 | HIGH     | Recommended classification        |
| 0.70 - 0.84 | MEDIUM   | Verify product details match      |
| 0.50 - 0.69 | LOW      | Review other results              |
| 0.00 - 0.49 | VERY_LOW | Manual classification recommended |

## Integration Examples

### Frontend Integration

```typescript
// Using fetch API
const searchHtsCodes = async (productDescription: string) => {
  const response = await fetch("/api/v1/hts/search", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      productDescription,
      countryCode: "USA",
      limit: 10,
      searchMethod: "HYBRID",
    }),
  });

  return await response.json();
};

// Usage
const results = await searchHtsCodes("leather boots for women");
console.log(`Top match: ${results[0].htsCode} (${results[0].similarityScore})`);
```

### Tariff Calculator Integration

```java
// In TariffCalculatorService
public CalculateTariffResponse calculateWithAutoClassify(
        AutoClassifyTariffRequest req) {

    // Use AI to find HTS code if not provided
    if (req.getHtsCode() == null && req.getProductDescription() != null) {
        List<HtsCodeSearchResult> suggestions = htsCodeSearchService.searchByDescription(
            req.getProductDescription(),
            req.getImportIso3(),
            1  // Get top match only
        );

        if (!suggestions.isEmpty() && suggestions.get(0).getSimilarityScore() > 0.85) {
            req.setHtsCode(suggestions.get(0).getHtsCode());
        }
    }

    // Continue with normal tariff calculation
    return calculate(req);
}
```

## Cost Management

### AWS Bedrock Pricing (Cohere Embed Multilingual V4)

- **Input tokens**: $0.0001 per 1,000 tokens
- **Average HTS description**: ~10-20 tokens
- **Cost per search**: ~$0.000001 (essentially free)
- **Max input tokens**: 512 tokens per text (auto-truncated if longer)
- **Batch processing**: Cohere supports native batching for faster embedding generation

### Cost Estimates

| Usage                       | Requests/Month | Cost/Month |
| --------------------------- | -------------- | ---------- |
| Low (100 searches/day)      | 3,000          | $0.03      |
| Medium (1,000 searches/day) | 30,000         | $0.30      |
| High (10,000 searches/day)  | 300,000        | $3.00      |

### Using AWS Credits

If you have AWS Educate or AWS Credits:

1. Apply credits to your account
2. Set up billing alerts:

   ```bash
   aws budgets create-budget \
     --account-id your_account_id \
     --budget file://budget.json
   ```

3. Monitor usage:
   ```bash
   aws bedrock get-model-invocation-logging-configuration
   ```

## Performance

### Query Latency

- **Vector search**: ~50-150ms (depends on DB size)
- **AWS Bedrock embedding generation**: ~200-500ms
- **Total end-to-end**: ~300-700ms

### Optimization Tips

1. **Cache frequent queries**:

   ```java
   @Cacheable(value = "htsSearchCache", key = "#productDescription")
   public List<HtsCodeSearchResult> searchByDescription(String productDescription) {
       // ...
   }
   ```

2. **Pre-warm embeddings** for common products
3. **Use hybrid search** for best accuracy vs. speed

## Troubleshooting

### Issue: "pgvector extension not found"

```sql
-- Manually install pgvector
CREATE EXTENSION vector;

-- If error persists, check PostgreSQL version
SELECT version();  -- Must be 11+
```

### Issue: "AWS Bedrock AccessDeniedException"

1. Verify model access in AWS Console
2. Check IAM permissions:
   ```json
   {
     "Version": "2012-10-17",
     "Statement": [
       {
         "Effect": "Allow",
         "Action": ["bedrock:InvokeModel"],
         "Resource": [
           "arn:aws:bedrock:*::foundation-model/cohere.embed-multilingual-v3",
           "arn:aws:bedrock:*::foundation-model/cohere.embed-v4:0"
         ]
       }
     ]
   }
   ```

### Issue: "Embeddings not generating"

```bash
# Check logs
tail -f logs/application.log | grep -i embedding

# Verify environment variable
echo $GENERATE_EMBEDDINGS  # Should be "true"

# Test AWS connectivity
aws bedrock list-foundation-models --region us-east-1
```

## Maintenance

### Updating Embeddings

When new HTS codes are added:

```sql
-- Find codes without embeddings
SELECT COUNT(*)
FROM hts_codes
WHERE description_embedding IS NULL;

-- Re-run embedding generation
# Set GENERATE_EMBEDDINGS=true and restart
```

### Index Maintenance

```sql
-- Reindex if search becomes slow
REINDEX INDEX idx_hts_embedding_cosine;

-- Analyze for query optimization
ANALYZE hts_codes;
```

## Future Enhancements

1. **Multi-language support**: Embed descriptions in multiple languages
2. **User feedback loop**: Improve suggestions based on user selections
3. **Batch classification**: Upload CSV of products for bulk classification
4. **Confidence thresholds**: Auto-reject low-confidence matches

## Related Documentation

- [AWS Bedrock Titan Embeddings](https://docs.aws.amazon.com/bedrock/latest/userguide/titan-embedding-models.html)
- [pgvector Documentation](https://github.com/pgvector/pgvector)
- [Tariff Calculation Feature](./tariff-calculation.md)
