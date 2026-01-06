#!/bin/bash
aws ecr get-login-password --region ap-northeast-2 | docker login --username AWS --password-stdin 069423016509.dkr.ecr.ap-northeast-2.amazonaws.com
docker pull 069423016509.dkr.ecr.ap-northeast-2.amazonaws.com/megaz-mr-prd-app-ecr-an2:latest