$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')

Write-Host 'Checking prerequisites...' -ForegroundColor Cyan
Get-Command docker -ErrorAction Stop | Out-Null
Get-Command mvn -ErrorAction Stop | Out-Null
Get-Command node -ErrorAction Stop | Out-Null

Write-Host 'Starting PostgreSQL...' -ForegroundColor Cyan
Set-Location backend
docker compose up -d
Set-Location ..

Write-Host 'Starting Spring Boot in a new PowerShell window...' -ForegroundColor Cyan
Start-Process powershell -ArgumentList '-NoExit','-Command',"Set-Location '$((Join-Path (Get-Location) 'backend'))'; mvn spring-boot:run"

Write-Host 'Starting React/Vite in a new PowerShell window...' -ForegroundColor Cyan
Start-Process powershell -ArgumentList '-NoExit','-Command',"Set-Location '$((Join-Path (Get-Location) 'frontend'))'; if (-not (Test-Path node_modules)) { npm install }; npm run dev"

Write-Host ''
Write-Host 'Portal: http://localhost:5173' -ForegroundColor Green
Write-Host 'API:    http://localhost:8080' -ForegroundColor Green
