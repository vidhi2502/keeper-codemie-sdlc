$ErrorActionPreference = 'Stop'

$jarPath = Join-Path -Path 'target' -ChildPath 'keeper-0.0.1-SNAPSHOT.jar'
if (-not (Test-Path $jarPath)) {
  throw "Jar not found. Build first. Expected: $jarPath"
}

$stdoutPath = Join-Path -Path 'scripts' -ChildPath 'keeper.log'
$stderrPath = Join-Path -Path 'scripts' -ChildPath 'keeper.err.log'

Write-Host "Starting Keeper (KEEP-2) from $jarPath"
Write-Host "Logging stdout to $stdoutPath"
Write-Host "Logging stderr to $stderrPath"

Start-Process -FilePath 'java' -ArgumentList @('-jar', $jarPath) -WindowStyle Hidden -RedirectStandardOutput $stdoutPath -RedirectStandardError $stderrPath

Write-Host 'Started.'
