$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
Push-Location $projectRoot
try {
    New-Item -ItemType Directory -Force out | Out-Null
    $javaSources = @(Get-ChildItem -Path src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
    & javac -cp 'lib/*' -d out @javaSources
    if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
    & java -cp 'lib/*;out' Main
    if ($LASTEXITCODE -ne 0) { throw 'Application exited with an error.' }
} finally {
    Pop-Location
}
