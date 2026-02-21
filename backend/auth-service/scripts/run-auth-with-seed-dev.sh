#!/usr/bin/env bash
set -e

echo "== 启动 auth-service（开发环境，自动加载种子数据） =="
echo "使用 profile: dev（application-dev.yml 已配置 flyway.locations 包含 db/seed）"

export SPRING_PROFILES_ACTIVE=dev
echo "SPRING_PROFILES_ACTIVE=${SPRING_PROFILES_ACTIVE}"

mvn -DskipTests spring-boot:run

