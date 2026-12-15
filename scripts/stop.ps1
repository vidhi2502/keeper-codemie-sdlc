$ErrorActionPreference = "Stop"

$artifactId = "keeper"
$version = "0.0.1-SNAPSHOT"
$jarName = "{0}-{1}.jar" -f $artifactId, $version

$procs = Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
  Where-Object { $_.CommandLine -and ($_.CommandLine -like "*$jarName*") }

foreach ($p in $procs) {
  try {
    Write-Host "Stopping Keeper process Id=$($p.ProcessId)"
    Stop-Process -Id $p.ProcessId -Force
  } catch {
    Write-Host "Failed to stop process Id=$($p.ProcessId): $($_.Exception.Message)"
  }
}
