#!/bin/bash

# CI/CD IAM User Setup Script
# This script creates an IAM user with permissions for GitHub Actions

set -e

echo "🚀 Setting up IAM user for GitHub Actions CI/CD"
echo "================================================"

# Configuration
IAM_USER="github-actions-cs203"
POLICY_NAME="GitHubActionsCS203Policy"
AWS_ACCOUNT_ID="108782083795"
AWS_REGION="ap-southeast-1"

# Determine policy file path based on where script is run from
if [ -f "github-actions-policy.json" ]; then
    POLICY_FILE="github-actions-policy.json"
elif [ -f ".github/github-actions-policy.json" ]; then
    POLICY_FILE=".github/github-actions-policy.json"
else
    echo "❌ Error: Could not find github-actions-policy.json"
    echo "   Tried: ./github-actions-policy.json and ./.github/github-actions-policy.json"
    exit 1
fi

# Check if AWS CLI is configured
if ! aws sts get-caller-identity &> /dev/null; then
    echo "❌ Error: AWS CLI not configured or credentials invalid"
    echo "Run: aws configure"
    exit 1
fi

echo "✅ AWS CLI configured"

# Check if policy file exists
if [ ! -f "$POLICY_FILE" ]; then
    echo "❌ Error: Policy file not found: $POLICY_FILE"
    exit 1
fi

echo "✅ Policy file found"

# Create IAM user
echo ""
echo "📝 Creating IAM user: $IAM_USER"
if aws iam create-user --user-name "$IAM_USER" &> /dev/null; then
    echo "✅ IAM user created"
else
    echo "⚠️  IAM user already exists, skipping creation"
fi

# Create policy
echo ""
echo "📝 Creating IAM policy: $POLICY_NAME"
POLICY_ARN="arn:aws:iam::${AWS_ACCOUNT_ID}:policy/${POLICY_NAME}"

if aws iam create-policy \
    --policy-name "$POLICY_NAME" \
    --policy-document "file://$POLICY_FILE" &> /dev/null; then
    echo "✅ IAM policy created"
else
    echo "⚠️  IAM policy already exists, skipping creation"
fi

# Attach policy to user
echo ""
echo "📝 Attaching policy to user"
if aws iam attach-user-policy \
    --user-name "$IAM_USER" \
    --policy-arn "$POLICY_ARN" &> /dev/null; then
    echo "✅ Policy attached to user"
else
    echo "⚠️  Policy already attached, skipping"
fi

# Create access key
echo ""
echo "📝 Creating access key"
ACCESS_KEY_OUTPUT=$(aws iam create-access-key --user-name "$IAM_USER" 2>&1)

if echo "$ACCESS_KEY_OUTPUT" | grep -q "AccessKeyId"; then
    echo "✅ Access key created"
    echo ""
    echo "================================================"
    echo "🔑 IMPORTANT: Save these credentials securely!"
    echo "================================================"
    echo ""
    echo "$ACCESS_KEY_OUTPUT" | jq -r '"AWS_ACCESS_KEY_ID: \(.AccessKey.AccessKeyId)"'
    echo "$ACCESS_KEY_OUTPUT" | jq -r '"AWS_SECRET_ACCESS_KEY: \(.AccessKey.SecretAccessKey)"'
    echo ""
    echo "================================================"
    echo "📋 Next Steps:"
    echo "================================================"
    echo ""
    echo "1. Go to GitHub: https://github.com/Sprou-t/cs203/settings/secrets/actions"
    echo "2. Add these secrets:"
    echo "   - AWS_ACCESS_KEY_ID (from above)"
    echo "   - AWS_SECRET_ACCESS_KEY (from above)"
    echo ""
    echo "3. Set up Gmail for notifications:"
    echo "   - Enable 2FA on Gmail account"
    echo "   - Generate App Password: https://myaccount.google.com/apppasswords"
    echo "   - Add NOTIFICATION_EMAIL (your Gmail address)"
    echo "   - Add NOTIFICATION_EMAIL_PASSWORD (16-char app password)"
    echo ""
    echo "4. Test the pipeline:"
    echo "   - Make a change in backend/ or frontend/"
    echo "   - Commit and push to main branch"
    echo "   - Check GitHub Actions tab for workflow run"
    echo ""
    echo "⚠️  WARNING: These credentials are shown only once!"
    echo "    Save them now before closing this terminal."
    echo ""
elif echo "$ACCESS_KEY_OUTPUT" | grep -q "LimitExceeded"; then
    echo "❌ Error: Access key limit reached for user $IAM_USER"
    echo ""
    echo "To fix this:"
    echo "1. List existing access keys:"
    echo "   aws iam list-access-keys --user-name $IAM_USER"
    echo ""
    echo "2. Delete old access key:"
    echo "   aws iam delete-access-key --user-name $IAM_USER --access-key-id <KEY_ID>"
    echo ""
    echo "3. Run this script again"
    exit 1
else
    echo "❌ Error creating access key"
    echo "$ACCESS_KEY_OUTPUT"
    exit 1
fi
