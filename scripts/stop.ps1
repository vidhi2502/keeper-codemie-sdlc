$ErrorActionPreference = 'Stop'

Set-Location (Split-Path -Parent $PSScriptRoot)

$jarName = 'keeper-0.0.1-SNAPSHOT.jar'

$procs = Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object {
    $_.CommandLine -and $_.CommandLine -like "*$jarName*"
}

foreach ($p in $procs) {
    Write-Host "Stopping Keeper process PID $($p.ProcessId) ($jarName)"
    Stop-Process -Id $p.ProcessId -Force
}
