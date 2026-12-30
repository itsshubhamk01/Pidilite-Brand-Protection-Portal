$ErrorActionPreference = 'Stop'
Write-Host 'Checking Copycat & Counterfeit Portal...' -ForegroundColor Cyan
try { $b = Invoke-WebRequest 'http://localhost:8080/actuator/health' -UseBasicParsing; Write-Host "Backend: HTTP $($b.StatusCode)" -ForegroundColor Green } catch { Write-Host 'Backend: NOT REACHABLE' -ForegroundColor Red }
try { $f = Invoke-WebRequest 'http://localhost:8088' -UseBasicParsing; Write-Host "Frontend: HTTP $($f.StatusCode)" -ForegroundColor Green } catch { Write-Host 'Frontend: NOT REACHABLE on 8088' -ForegroundColor Red }
try { docker compose ps } catch { Write-Host 'docker compose ps failed.' -ForegroundColor Yellow }
