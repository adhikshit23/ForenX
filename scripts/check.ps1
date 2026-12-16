param([switch]$Integration)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
Push-Location $projectRoot
try {
    New-Item -ItemType Directory -Force out | Out-Null
    $javaSources = @(Get-ChildItem -Path src,tests -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
    & javac -cp 'lib/*' -d out @javaSources
    if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
    & java -cp 'lib/*;out' RegressionTests
    if ($LASTEXITCODE -ne 0) { throw 'Regression tests failed.' }
    if ([string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) {
        & java -cp 'lib/*;out' DatabaseFailureTests
        if ($LASTEXITCODE -ne 0) { throw 'Database failure-path tests failed.' }
    }
    if ($Integration) {
        & java -cp 'lib/*;out' MySqlIntegrationTests
        if ($LASTEXITCODE -ne 0) { throw 'MySQL integration tests failed.' }
    }
} finally {
    Pop-Location
}
