Param()

Write-Host "== 启动 auth-service（开发环境，自动加载种子数据） ==" -ForegroundColor Cyan

# 使用 dev Profile：application-dev.yml 中已经配置了 flyway.locations=classpath:db/migration,classpath:db/seed
$env:SPRING_PROFILES_ACTIVE = "dev"

Write-Host "SPRING_PROFILES_ACTIVE=$env:SPRING_PROFILES_ACTIVE" -ForegroundColor Yellow
Write-Host "即将执行：mvn -DskipTests spring-boot:run" -ForegroundColor Yellow

mvn -DskipTests spring-boot:run

