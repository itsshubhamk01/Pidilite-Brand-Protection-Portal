$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
Write-Warning 'This deletes the local PostgreSQL and document volumes.'
Set-Location backend
docker compose down -v
Set-Location ..
Write-Host 'Local database volumes removed. The next start creates a clean schema.' -ForegroundColor Yellow
