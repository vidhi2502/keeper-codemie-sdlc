$ErrorActionPreference = 'Stop'

Set-Location (Split-Path -Parent $PSScriptRoot)

$jarPath = Join-Path -Path 'target' -ChildPath 'keeper-0.0.1-SNAPSHOT.jar'

if (-not (Test-Path $jarPath)) {
    Write-Host "Jar not found. Build first: $jarPath"
    exit 1
}

$outLog = Join-Path -Path $PSScriptRoot -ChildPath 'keeper.log'
$errLog = Join-Path -Path $PSScriptRoot -ChildPath 'keeper-error.log'

Write-Host "Starting Keeper: $jarPath"
Start-Process -FilePath 'java' -ArgumentList @('-jar', $jarPath) -WindowStyle Hidden -RedirectStandardOutput $outLog -RedirectStandardError $errLog
