$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")

$artifactId = "keeper"
$version = "0.0.1-SNAPSHOT"
$jarPath = Join-Path $repoRoot ("target\{0}-{1}.jar" -f $artifactId, $version)

if (-not (Test-Path $jarPath)) {
  Write-Host "Jar not found: $jarPath"
  exit 1
}

$stdoutLog = Join-Path $PSScriptRoot "keeper.log"
$stderrLog = Join-Path $PSScriptRoot "keeper.err.log"

# Start in background, return immediately
Start-Process -FilePath "java" -ArgumentList @("-jar", "$jarPath") -WindowStyle Hidden -RedirectStandardOutput $stdoutLog -RedirectStandardError $stderrLog -WorkingDirectory $repoRoot

Write-Host "Keeper started. Logs: $stdoutLog , $stderrLog"
