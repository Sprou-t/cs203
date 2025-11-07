#!/bin/bash
# Script to sync .env files to AWS Secrets Manager for CS203 project
# Usage: ./scripts/sync-secrets.sh <environment>
# Example: ./scripts/sync-secrets.sh prod

set -uo pipefail  # Exit on undefined variables and pipe failures (but continue on errors to show all results)

# Configuration
ENV=$1
REGION="ap-southeast-1"
PROJECT_NAME="cs203"  # Changed from t3-todo

echo "🔍 Starting secrets sync for $PROJECT_NAME environment: $ENV"
echo "📍 AWS Region: $REGION"
echo ""

# Validate environment argument
if [ -z "$ENV" ]; then
  echo "❌ Error: Environment not specified"
  echo "Usage: $0 <environment> (dev|staging|prod)"
  echo ""
  echo "Examples:"
  echo "  $0 dev      # Sync .env to dev environment"
  echo "  $0 prod     # Sync .env to prod environment (uses .env as source)"
  exit 1
fi

# Determine which .env file to use
if [ "$ENV" = "prod" ]; then
  ENV_FILE=".env.prod"  # Production uses .env.prod
else
  ENV_FILE=".env.$ENV"  # Other envs use .env.{env}
fi

# Check if .env file exists
if [ ! -f "$ENV_FILE" ]; then
  echo "❌ Error: $ENV_FILE file not found!"
  echo "Please create $ENV_FILE with your environment variables"
  exit 1
fi

# Test AWS credentials
echo "🔐 Testing AWS credentials..."
if ! aws sts get-caller-identity --region "$REGION" > /dev/null 2>&1; then
  echo "❌ Error: AWS credentials not configured or invalid"
  echo "Please run: aws configure"
  exit 1
fi
echo "✅ AWS credentials valid"
echo ""

# Test Secrets Manager permissions
echo "🔑 Testing AWS Secrets Manager permissions..."
if ! aws secretsmanager list-secrets --region "$REGION" --max-items 1 > /dev/null 2>&1; then
  echo "❌ Error: No permission to access AWS Secrets Manager"
  echo "Required IAM permissions:"
  echo "  - secretsmanager:CreateSecret"
  echo "  - secretsmanager:DescribeSecret"
  echo "  - secretsmanager:PutSecretValue"
  exit 1
fi
echo "✅ Secrets Manager permissions OK"
echo ""

# Start importing secrets
echo "🔄 Importing $ENV_FILE to AWS Secrets Manager..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

SUCCESS_COUNT=0
SKIP_COUNT=0
ERROR_COUNT=0

while IFS= read -r line; do
  # Skip comments and empty lines
  [[ $line == \#* || $line != *=* ]] && continue
  
  # Extract key and value
  key=${line%%=*}
  val=${line#*=}
  
  # Trim whitespace
  key=$(echo "$key" | tr -d '[:space:]')
  val=$(echo "$val" | sed 's/^[[:space:]]*//;s/[[:space:]]*$//')
  
  # Skip empty keys or empty values
  if [[ -z "$key" || -z "$val" ]]; then
    if [[ -n "$key" ]]; then
      echo "⏭️  Skipping $key (empty value)"
      echo ""
    fi
    ((SKIP_COUNT++))
    continue
  fi
  
  # Define secret name: cs203/{env}/{KEY}
  SECRET_NAME="$PROJECT_NAME/$ENV/$key"
  
  echo "📝 Processing: $key"
  
  # Check if secret exists
  if aws secretsmanager describe-secret --secret-id "$SECRET_NAME" --region "$REGION" >/dev/null 2>&1; then
    # Update existing secret
    if aws secretsmanager put-secret-value \
      --secret-id "$SECRET_NAME" \
      --secret-string "$val" \
      --region "$REGION" \
      >/dev/null 2>&1; then
      echo "   🔄 Updated existing secret: $SECRET_NAME"
      ((SUCCESS_COUNT++))
    else
      echo "   ❌ Failed to update: $SECRET_NAME"
      ((ERROR_COUNT++))
    fi
  else
    # Create new secret
    if aws secretsmanager create-secret \
      --name "$SECRET_NAME" \
      --secret-string "$val" \
      --description "CS203 $ENV environment variable: $key" \
      --region "$REGION" \
      >/dev/null 2>&1; then
      echo "   ✨ Created new secret: $SECRET_NAME"
      ((SUCCESS_COUNT++))
    else
      echo "   ❌ Failed to create: $SECRET_NAME"
      ((ERROR_COUNT++))
    fi
  fi
  echo ""
  
done < "$ENV_FILE"

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📊 Summary:"
echo "   ✅ Success: $SUCCESS_COUNT secrets"
echo "   ⏭️  Skipped: $SKIP_COUNT lines"
echo "   ❌ Errors:  $ERROR_COUNT failures"
echo ""

if [ $ERROR_COUNT -eq 0 ]; then
  echo "🎉 Successfully synced $ENV_FILE to AWS Secrets Manager!"
  echo "🔗 View secrets at: https://console.aws.amazon.com/secretsmanager/home?region=$REGION"
  exit 0
else
  echo "⚠️  Completed with $ERROR_COUNT errors"
  exit 1
fi
