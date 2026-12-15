$ErrorActionPreference = 'Stop'

Write-Host 'Building Keeper (KEEP-2)...'

mvn -q clean package -DskipTests

$jarPath = Join-Path -Path 'target' -ChildPath 'keeper-0.0.1-SNAPSHOT.jar'
if (-not (Test-Path $jarPath)) {
  # Spring Boot may disable repackaging when using plain jar packaging; fail explicitly.
  throw "Build succeeded but jar not found at: $jarPath"
}

Write-Host "Build OK. Jar: $jarPath"
