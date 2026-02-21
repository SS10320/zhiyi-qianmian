#!/usr/bin/env bash
set -e

echo "== 启动 auth-service（一次性导入种子数据） =="
echo "临时设置 SPRING_FLYWAY_LOCATIONS=classpath:db/migration,classpath:db/seed"

export SPRING_FLYWAY_LOCATIONS="classpath:db/migration,classpath:db/seed"
echo "SPRING_FLYWAY_LOCATIONS=${SPRING_FLYWAY_LOCATIONS}"

mvn -DskipTests spring-boot:run

echo "服务退出后，如无特殊需要，请记得清理 SPRING_FLYWAY_LOCATIONS 环境变量。"

