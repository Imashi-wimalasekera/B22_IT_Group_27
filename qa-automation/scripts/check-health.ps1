# Waits until the QA Training App answers UP on /api/health (used by the Jenkinsfile on Windows).
$ok = $false
for ($i = 1; $i -le 20; $i++) {
    try {
        $r = Invoke-RestMethod http://localhost:8080/api/health
        if ($r.data.status -eq 'UP') { $ok = $true; break }
    } catch { }
    Start-Sleep -Seconds 3
}
if (-not $ok) { Write-Host 'Application is not running'; exit 1 }
Write-Host 'Application is UP'
