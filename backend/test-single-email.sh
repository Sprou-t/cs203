#!/bin/bash

# Test Email to Single User Only
# Usage: ./test-single-email.sh YOUR_JWT_TOKEN YOUR_EMAIL

echo "🧪 Testing Email to Single User..."

if [ -z "$1" ] || [ -z "$2" ]; then
    echo "❌ Error: JWT token and email required"
    echo "Usage: ./test-single-email.sh YOUR_JWT_TOKEN YOUR_EMAIL"
    echo "Example: ./test-single-email.sh eyJhbG... lauweibin77@gmail.com"
    exit 1
fi

JWT_TOKEN="$1"
TEST_EMAIL="$2"

echo "📧 Sending test email to: $TEST_EMAIL"

curl -X POST "http://localhost:8080/api/notifications/test/send-single?email=$TEST_EMAIL" \
    -H "Authorization: Bearer $JWT_TOKEN" \
    -H "Content-Type: application/json" \
    | python3 -m json.tool 2>/dev/null || cat

echo ""
