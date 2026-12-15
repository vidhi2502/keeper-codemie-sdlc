$ErrorActionPreference = "Stop"

# Move to repo root based on this script's location
$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Set-Location $repoRoot

$artifactId = "keeper"
$version = "0.0.1-SNAPSHOT"
$jarPath = Join-Path $repoRoot ("target\{0}-{1}.jar" -f $artifactId, $version)

$logPath = Join-Path $PSScriptRoot "mvn-build.log"

# Run Maven and tee output to a log so we can show the tail on failure
$mvnOutput = & mvn clean package -Dmaven.test.skip=true 2>&1 | Tee-Object -FilePath $logPath

if ($LASTEXITCODE -ne 0) {
  Write-Host "Maven build failed with exit code $LASTEXITCODE"
  if (Test-Path $logPath) {
    Write-Host "--- Last 40 lines of Maven output ($logPath) ---"
    Get-Content $logPath -Tail 40 | ForEach-Object { Write-Host $_ }
  }
  exit 1
}

if (-not (Test-Path $jarPath)) {
  Write-Host "Build completed but jar not found: $jarPath"
  exit 1
}

Write-Host "Build succeeded. Jar: $jarPath"
