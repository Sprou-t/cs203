#!/bin/bash

# Test Email Notification System
# This script manually triggers email sending using existing articles

echo "🧪 Testing Email Notification System..."
echo ""
echo "Prerequisites:"
echo "1. Backend must be running (./run.bat)"
echo "2. You must be logged in as SuperAdmin"
echo "3. You need your Clerk JWT token"
echo ""

# Check if JWT token is provided
if [ -z "$1" ]; then
    echo "❌ Error: JWT token required"
    echo ""
    echo "Usage: ./test-email-notification.sh YOUR_JWT_TOKEN"
    echo ""
    echo "To get your JWT token:"
    echo "1. Open browser dev tools (F12)"
    echo "2. Go to Application/Storage > Local Storage > http://localhost:3000"
    echo "3. Find '__clerk_db_jwt' or '__session' and copy the token"
    echo ""
    exit 1
fi

JWT_TOKEN="$1"

echo "🚀 Sending request to: GET http://localhost:8080/api/notifications/test/send-emails?limit=3"
echo ""

# Make the API call
response=$(curl -s -w "\n%{http_code}" \
    -X GET "http://localhost:8080/api/notifications/test/send-emails?limit=3" \
    -H "Authorization: Bearer $JWT_TOKEN" \
    -H "Content-Type: application/json")

# Extract response body and status code
http_code=$(echo "$response" | tail -n 1)
body=$(echo "$response" | sed '$d')

echo "📊 HTTP Status: $http_code"
echo ""
echo "📧 Response:"
echo "$body" | python3 -m json.tool 2>/dev/null || echo "$body"
echo ""

if [ "$http_code" -eq 200 ]; then
    echo "✅ Success! Check your email at lauweibin77@gmail.com"
    echo "   Look for email from: onboarding@resend.dev"
    echo "   Subject: TariffEase News Digest - X New Updates"
    echo "   Also check spam folder if not in inbox"
else
    echo "❌ Failed! Status code: $http_code"
fi
