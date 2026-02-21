@echo off
chcp 65001 >nul
cd /d "%~dp0docker"
docker compose up -d
echo.
echo 等待 Docker 服务启动...
timeout /t 10 /nobreak >nul
echo.
echo 检查服务状态:
docker compose ps
pause
