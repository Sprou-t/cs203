#!/bin/bash
set -e

# Load environment variables from .env.prod
if [ -f .env.prod ]; then
    export $(grep -v '^#' .env.prod | xargs)
else
    echo "Error: .env.prod not found!"
    exit 1
fi

echo "Building frontend for production with environment variables from .env.prod..."

cd frontend

docker build --platform linux/amd64 \
  --build-arg NEXT_PUBLIC_BASE_URL="${NEXT_PUBLIC_BASE_URL}" \
  --build-arg NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY="${NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY}" \
  --build-arg NEXT_PUBLIC_CLERK_SIGN_IN_URL="${NEXT_PUBLIC_CLERK_SIGN_IN_URL}" \
  --build-arg NEXT_PUBLIC_CLERK_SIGN_UP_URL="${NEXT_PUBLIC_CLERK_SIGN_UP_URL}" \
  --build-arg NEXT_PUBLIC_CLERK_AFTER_SIGN_IN_URL="${NEXT_PUBLIC_CLERK_AFTER_SIGN_IN_URL}" \
  --build-arg NEXT_PUBLIC_CLERK_AFTER_SIGN_UP_URL="${NEXT_PUBLIC_CLERK_AFTER_SIGN_UP_URL}" \
  --build-arg NEXT_PUBLIC_APP_URL="${NEXT_PUBLIC_APP_URL}" \
  -t 108782083795.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/frontend:latest .

echo "✅ Build complete! Image tagged as 108782083795.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/frontend:latest"
echo ""
echo "Next steps:"
echo "  1. Push: docker push 108782083795.dkr.ecr.ap-southeast-1.amazonaws.com/cs203/frontend:latest"
echo "  2. Deploy: aws ecs update-service --cluster cs203-cluster --service cs203-frontend-service --force-new-deployment --region ap-southeast-1"
