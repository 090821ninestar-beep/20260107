#!/bin/bash
SECRET_NAME="megaz-mr-prd-env-sm-an2"
REGION="ap-northeast-2"

# Secrets Manager에서 비밀 값 가져오기
SECRET_JSON=$(aws secretsmanager get-secret-value --secret-id $SECRET_NAME --region $REGION --query SecretString --output text)

# Python을 사용하여 JSON 파싱 및 환경 변수 추출 (Amazon Linux 2/2023에는 python3가 설치되어 있음)
export SPRING_DATASOURCE_URL=$(echo $SECRET_JSON | python3 -c "import sys, json; print(json.load(sys.stdin).get('SPRING_DATASOURCE_URL', ''))")
export SPRING_DATASOURCE_USERNAME=$(echo $SECRET_JSON | python3 -c "import sys, json; print(json.load(sys.stdin).get('SPRING_DATASOURCE_USERNAME', ''))")
export SPRING_DATASOURCE_PASSWORD=$(echo $SECRET_JSON | python3 -c "import sys, json; print(json.load(sys.stdin).get('SPRING_DATASOURCE_PASSWORD', ''))")
export SPRING_REDIS_HOST=$(echo $SECRET_JSON | python3 -c "import sys, json; print(json.load(sys.stdin).get('SPRING_REDIS_HOST', ''))")
export SPRING_REDIS_PORT=$(echo $SECRET_JSON | python3 -c "import sys, json; print(json.load(sys.stdin).get('SPRING_REDIS_PORT', '6379'))")
export JWT_SECRET=$(echo $SECRET_JSON | python3 -c "import sys, json; print(json.load(sys.stdin).get('JWT_SECRET', ''))")

docker run -d --name megaz-backend \
  -p 3000:3000 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e SPRING_DATASOURCE_URL="$SPRING_DATASOURCE_URL" \
  -e SPRING_DATASOURCE_USERNAME="$SPRING_DATASOURCE_USERNAME" \
  -e SPRING_DATASOURCE_PASSWORD="$SPRING_DATASOURCE_PASSWORD" \
  -e SPRING_REDIS_HOST="$SPRING_REDIS_HOST" \
  -e SPRING_REDIS_PORT="$SPRING_REDIS_PORT" \
  -e JWT_SECRET="$JWT_SECRET" \
  069423016509.dkr.ecr.ap-northeast-2.amazonaws.com/megaz-mr-prd-app-ecr-an2:latest