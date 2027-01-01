param(
    [string]$BaseUrl = 'http://localhost:8080',
    [ValidateSet('api', 'ui', 'combined')]
    [string[]]$Runs = @('api', 'ui', 'combined')
)

$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
$session = Get-Date -Format 'yyyyMMdd-HHmmss-fff'
$evidence = Join-Path $project "docs/evidence/225114N/$session"
$failed = $false

Push-Location -LiteralPath $project
try {
    foreach ($run in $Runs) {
        $destination = (New-Item -ItemType Directory -Path (Join-Path $evidence $run)).FullName
        $filter = '@catalog225114N'
        if ($run -ne 'combined') {
            $filter += " and @$run"
        }
        $arguments = @('test', "-Dcucumber.filter.tags=$filter", "-DbaseUrl=$BaseUrl", '-Dstyle.color=never')
        if ($run -eq 'ui') {
            $arguments += '-Dheadless=false'
        }
        $command = 'mvn ' + (($arguments | ForEach-Object { '"' + $_ + '"' }) -join ' ')
        $command | Set-Content -LiteralPath (Join-Path $destination 'command.txt') -Encoding UTF8

        $started = [DateTime]::UtcNow
        & mvn @arguments | Tee-Object -FilePath (Join-Path $destination 'maven-output.txt')
        $exitCode = $LASTEXITCODE
        Set-Content -LiteralPath (Join-Path $destination 'exit-code.txt') -Value $exitCode
        $failed = $failed -or ($exitCode -ne 0)

        foreach ($name in 'cucumber-report.html', 'cucumber.json') {
            $report = Get-Item -LiteralPath "target/$name" -ErrorAction SilentlyContinue
            if ($report -and $report.LastWriteTimeUtc -ge $started) {
                Copy-Item -LiteralPath $report.FullName -Destination $destination
            }
        }
        foreach ($suite in @(
                @{ Name = 'surefire-reports'; Mask = '*RunCucumberTest*' },
                @{ Name = 'screenshots'; Mask = 'M1_UI_*.png' }
            )) {
            $folder = "target/$($suite.Name)"
            $files = @(Get-ChildItem -LiteralPath $folder -Filter $suite.Mask -File -ErrorAction SilentlyContinue |
                    Where-Object LastWriteTimeUtc -GE $started)
            if ($files.Count -gt 0) {
                $archive = (New-Item -ItemType Directory -Path (Join-Path $destination $suite.Name)).FullName
                $files | Copy-Item -Destination $archive
            }
        }
        Write-Host "Saved $run reports in $destination (Maven exit code $exitCode)"
    }
} finally {
    Pop-Location
}

if ($failed) {
    exit 1
}
