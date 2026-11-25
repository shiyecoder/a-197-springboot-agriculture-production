# 一键启动三个微服务到独立 PowerShell 窗口
# 用法：在 backend 目录下执行 .\start-all.ps1
$root = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "=== 启动 smart-farm-auth (9092) ==="
Start-Process powershell -ArgumentList "-NoExit","-Command","cd '$root'; java -jar auth\target\smart-farm-auth.jar"

Start-Sleep -Seconds 3

Write-Host "=== 启动 smart-farm-service (9091) ==="
Start-Process powershell -ArgumentList "-NoExit","-Command","cd '$root'; java -jar service\target\smart-farm-service.jar"

Start-Sleep -Seconds 3

Write-Host "=== 启动 smart-farm-gateway (9090) ==="
Start-Process powershell -ArgumentList "-NoExit","-Command","cd '$root'; java -jar gateway\target\smart-farm-gateway.jar"

Write-Host ""
Write-Host "三个服务已在独立窗口启动。"
Write-Host "等待 ~20 秒后访问：http://localhost:9090/api/auth/login（应返回 401 + JSON）"
