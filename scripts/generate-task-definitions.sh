#!/bin/bash

# Script to auto-generate ECS task definitions from .env.production
# This eliminates manual editing of task definition JSON files

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
ENV_FILE="$PROJECT_ROOT/.env.prod"
REGION="ap-southeast-1"
ACCOUNT_ID="108782083795"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}=== ECS Task Definition Generator ===${NC}"

if [ ! -f "$ENV_FILE" ]; then
    echo -e "${RED}Error: .env.prod not found at $ENV_FILE${NC}"
    exit 1
fi

# Parse .env.prod and build secrets JSON array
build_secrets_json() {
    local service=$1
    local secrets_json="["
    local first=true

    # Filter secrets based on service (backend/frontend)
    while IFS='=' read -r key value; do
        # Skip comments and empty lines
        [[ "$key" =~ ^#.*$ ]] || [[ -z "$key" ]] && continue
        
        # Remove leading/trailing whitespace
        key=$(echo "$key" | xargs)
        
        # Skip NEXT_PUBLIC_ variables from backend
        if [ "$service" = "backend" ] && [[ "$key" =~ ^NEXT_PUBLIC_ ]]; then
            continue
        fi
        
        # Only include NEXT_PUBLIC_ and CLERK_SECRET_KEY for frontend
        if [ "$service" = "frontend" ]; then
            if [[ ! "$key" =~ ^NEXT_PUBLIC_ ]] && [[ "$key" != "CLERK_SECRET_KEY" ]]; then
                continue
            fi
        fi
        
        # Get secret ARN (with suffix if exists)
        local secret_name="cs203/prod/$key"
        local secret_arn=$(aws secretsmanager describe-secret \
            --secret-id "$secret_name" \
            --region "$REGION" \
            --query 'ARN' \
            --output text 2>/dev/null || echo "")
        
        if [ -z "$secret_arn" ]; then
            echo -e "${YELLOW}Warning: Secret not found in AWS: $secret_name${NC}"
            continue
        fi
        
        # Add to JSON array
        if [ "$first" = true ]; then
            first=false
        else
            secrets_json+=","
        fi
        
        secrets_json+="
                {
                    \"name\": \"$key\",
                    \"valueFrom\": \"$secret_arn\"
                }"
    done < "$ENV_FILE"
    
    secrets_json+="
            ]"
    
    echo "$secrets_json"
}

# Generate backend task definition
generate_backend_task_def() {
    echo -e "${GREEN}Generating backend task definition...${NC}"
    
    local secrets=$(build_secrets_json "backend")
    
    cat > "$PROJECT_ROOT/aws-task-def-backend.json" <<EOF
{
    "family": "cs203-backend",
    "networkMode": "awsvpc",
    "requiresCompatibilities": [
        "EC2"
    ],
    "cpu": "512",
    "memory": "1024",
    "executionRoleArn": "arn:aws:iam::$ACCOUNT_ID:role/cs203-task-execution-role",
    "taskRoleArn": "arn:aws:iam::$ACCOUNT_ID:role/cs203-task-role",
    "containerDefinitions": [
        {
            "name": "backend",
            "image": "$ACCOUNT_ID.dkr.ecr.$REGION.amazonaws.com/cs203/backend:latest",
            "cpu": 512,
            "memory": 1024,
            "essential": true,
            "portMappings": [
                {
                    "containerPort": 8080,
                    "protocol": "tcp"
                }
            ],
            "environment": [
                {
                    "name": "SPRING_PROFILES_ACTIVE",
                    "value": "prod"
                },
                {
                    "name": "AWS_REGION",
                    "value": "$REGION"
                }
            ],
            "secrets": $secrets,
            "logConfiguration": {
                "logDriver": "awslogs",
                "options": {
                    "awslogs-group": "/ecs/cs203-backend",
                    "awslogs-region": "$REGION",
                    "awslogs-stream-prefix": "ecs",
                    "awslogs-create-group": "true"
                }
            }
        }
    ]
}
EOF

    echo -e "${GREEN}✓ Backend task definition generated${NC}"
}

# Generate frontend task definition
generate_frontend_task_def() {
    echo -e "${GREEN}Generating frontend task definition...${NC}"
    
    local secrets=$(build_secrets_json "frontend")
    
    cat > "$PROJECT_ROOT/aws-task-def-frontend.json" <<EOF
{
    "family": "cs203-frontend",
    "networkMode": "awsvpc",
    "requiresCompatibilities": [
        "EC2"
    ],
    "cpu": "256",
    "memory": "512",
    "executionRoleArn": "arn:aws:iam::$ACCOUNT_ID:role/cs203-task-execution-role",
    "taskRoleArn": "arn:aws:iam::$ACCOUNT_ID:role/cs203-task-role",
    "containerDefinitions": [
        {
            "name": "frontend",
            "image": "$ACCOUNT_ID.dkr.ecr.$REGION.amazonaws.com/cs203/frontend:latest",
            "cpu": 256,
            "memory": 512,
            "essential": true,
            "portMappings": [
                {
                    "containerPort": 3000,
                    "protocol": "tcp"
                }
            ],
            "environment": [
                {
                    "name": "NODE_ENV",
                    "value": "production"
                }
            ],
            "secrets": $secrets,
            "logConfiguration": {
                "logDriver": "awslogs",
                "options": {
                    "awslogs-group": "/ecs/cs203-frontend",
                    "awslogs-region": "$REGION",
                    "awslogs-stream-prefix": "ecs",
                    "awslogs-create-group": "true"
                }
            }
        }
    ]
}
EOF

    echo -e "${GREEN}✓ Frontend task definition generated${NC}"
}

# Main execution
generate_backend_task_def
generate_frontend_task_def

echo -e "${GREEN}=== Task definitions generated successfully ===${NC}"
echo -e "${YELLOW}Next steps:${NC}"
echo "1. Review generated files:"
echo "   - aws-task-def-backend.json"
echo "   - aws-task-def-frontend.json"
echo "2. Register task definitions:"
echo "   aws ecs register-task-definition --cli-input-json file://aws-task-def-backend.json"
echo "   aws ecs register-task-definition --cli-input-json file://aws-task-def-frontend.json"
