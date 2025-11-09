#!/bin/bash
# Test script for Role Management API
# Usage: ./test-roles-api.sh YOUR_JWT_TOKEN

set -e

# Configuration
API_URL="http://localhost:8080"
TOKEN="${1}"

if [ -z "$TOKEN" ]; then
  echo "❌ Error: JWT token required"
  echo "Usage: $0 <jwt_token>"
  echo ""
  echo "Get your JWT token by:"
  echo "1. Sign in to frontend (localhost:3000)"
  echo "2. Open DevTools Console"
  echo "3. Run: await window.Clerk.session.getToken()"
  exit 1
fi

echo "🧪 Testing Role Management API"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Test 1: Get my role
echo "📝 Test 1: Get my role"
echo "GET $API_URL/api/roles/me"
curl -s -X GET "$API_URL/api/roles/me" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" | jq '.'
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Test 2: Check pending applications (should be empty initially)
echo "📝 Test 2: Get pending applications (SuperAdmin only)"
echo "GET $API_URL/api/roles/applications/pending"
curl -s -X GET "$API_URL/api/roles/applications/pending" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" | jq '.'
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Test 3: Try to apply for ADMIN (should fail if already SuperAdmin)
echo "📝 Test 3: Try to apply for ADMIN (should fail if you're SuperAdmin)"
echo "POST $API_URL/api/roles/apply/admin"
curl -s -X POST "$API_URL/api/roles/apply/admin" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Testing the application system"
  }' | jq '.'
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

echo "✅ API tests completed!"
echo ""
echo "📋 Next steps:"
echo "1. Create a second test user with USER role"
echo "2. Get that user's JWT token"
echo "3. Test application submission as USER"
echo "4. Test approval as SUPERADMIN"
