Param()

Write-Host "== 启动 auth-service（一次性导入种子数据） ==" -ForegroundColor Cyan

# 临时覆盖 Flyway locations，包含 seed
$env:SPRING_FLYWAY_LOCATIONS = "classpath:db/migration,classpath:db/seed"

Write-Host "SPRING_FLYWAY_LOCATIONS=$env:SPRING_FLYWAY_LOCATIONS" -ForegroundColor Yellow
Write-Host "即将执行：mvn -DskipTests spring-boot:run" -ForegroundColor Yellow

mvn -DskipTests spring-boot:run

Write-Host "服务退出后，如无特殊需要，请手动清理环境变量 SPRING_FLYWAY_LOCATIONS。" -ForegroundColor Yellow

