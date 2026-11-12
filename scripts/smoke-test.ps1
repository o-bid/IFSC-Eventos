$ErrorActionPreference = "Stop"
$base = "http://localhost:8080"
Write-Host "Verificando health..."
$health = Invoke-RestMethod "$base/actuator/health"
if ($health.status -ne "UP") { throw "Health check falhou" }
Write-Host "Health OK"
foreach ($kind in @("courses","events","lectures","news")) {
  $result = Invoke-RestMethod "$base/api/public/$kind"
  Write-Host "$kind : $($result.Count) item(ns)"
}
Write-Host "Smoke test concluído."
