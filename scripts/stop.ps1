$ErrorActionPreference = 'Stop'

$jarName = 'keeper-0.0.1-SNAPSHOT.jar'

Write-Host "Stopping previous Keeper instance (jar: $jarName) if running..."

$procs = Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
  Where-Object { $_.CommandLine -and ($_.CommandLine -like "*$jarName*") }

if (-not $procs) {
  Write-Host 'No matching Keeper process found.'
  exit 0
}

foreach ($p in $procs) {
  Write-Host "Stopping PID $($p.ProcessId) ..."
  Stop-Process -Id $p.ProcessId -Force
}

Write-Host 'Stop complete.'
