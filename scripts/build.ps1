$ErrorActionPreference = 'Stop'

# Ensure we run from repo root even if launched elsewhere
Set-Location (Split-Path -Parent $PSScriptRoot)

$artifactId = 'keeper'
$version = '0.0.1-SNAPSHOT'
$jarPath = Join-Path -Path 'target' -ChildPath "$artifactId-$version.jar"

$logPath = Join-Path -Path $PSScriptRoot -ChildPath 'mvn-build.log'

# Build (skip tests)
mvn clean package "-Dmaven.test.skip=true" *>&1 | Tee-Object -FilePath $logPath

if ($LASTEXITCODE -ne 0) {
    Write-Host "Maven build failed with exit code $LASTEXITCODE"
    if (Test-Path $logPath) {
        Write-Host "--- Last 40 lines of Maven output ($logPath) ---"
        Get-Content -Path $logPath -Tail 40
    }
    exit 1
}

if (-not (Test-Path $jarPath)) {
    Write-Host "Expected jar not found: $jarPath"
    exit 1
}

Write-Host "Jar built: $jarPath"
