param(
    [ValidatePattern('^[A-Za-z][A-Za-z0-9_]{0,63}$')]
    [string]$Database = 'digital_evidence_db',
    [string]$DbUser = 'root',
    [ValidateRange(1, 65535)]
    [int]$Port = 3306,
    [string]$MySqlClient,
    [switch]$UseEnvironmentPassword
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot

if (-not $MySqlClient) {
    $clientCommand = Get-Command mysql.exe -ErrorAction SilentlyContinue
    if ($clientCommand) {
        $MySqlClient = $clientCommand.Source
    } else {
        $MySqlClient = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
    }
}
if (-not (Test-Path -LiteralPath $MySqlClient -PathType Leaf)) {
    throw 'MySQL client not found. Install MySQL Server/client, or pass -MySqlClient with the full path to mysql.exe.'
}
if ($UseEnvironmentPassword) {
    $localPassword = $env:DB_PASSWORD
} else {
    $securePassword = Read-Host "MySQL password for $DbUser on your computer" -AsSecureString
    $localPassword = [System.Net.NetworkCredential]::new('', $securePassword).Password
}
if ([string]::IsNullOrWhiteSpace($localPassword)) {
    throw 'A nonblank MySQL password is required by ForenX.'
}

$previousMysqlPassword = $env:MYSQL_PWD
$previousOutputEncoding = $OutputEncoding
try {
    # Password is never written to a file or passed as a command-line argument.
    $env:MYSQL_PWD = $localPassword
    $OutputEncoding = [System.Text.UTF8Encoding]::new($false)
    $clientArgs = @('--no-defaults', '--protocol=TCP', '--host=127.0.0.1',
        "--port=$Port", "--user=$DbUser", '--connect-timeout=5',
        '--default-character-set=utf8mb4', '--batch', '--skip-column-names')

    function Invoke-LocalSql([string]$Sql, [string]$TargetDatabase = '') {
        $arguments = $clientArgs
        if ($TargetDatabase) { $arguments += "--database=$TargetDatabase" }
        $result = $Sql | & $MySqlClient @arguments
        if ($LASTEXITCODE -ne 0) { throw 'MySQL command failed. Check the server, password, and database permissions.' }
        return $result
    }

    # Database is validated above, so it is safe as a SQL identifier and string literal.
    Invoke-LocalSql "CREATE DATABASE IF NOT EXISTS $Database CHARACTER SET utf8mb4;" | Out-Null
    $tables = @(Invoke-LocalSql "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = '$Database';")
    $required = @('users', 'investigation_cases', 'evidence', 'custody_records', 'audit_logs')
    if ($tables.Count -eq 0) {
        $schema = Get-Content -LiteralPath (Join-Path $projectRoot 'database/digital_evidence_db.sql') -Raw
        Invoke-LocalSql $schema $Database | Out-Null
        Write-Host 'Imported the project schema and sample data into the empty local database.'
    } elseif (@($required | Where-Object { $_ -notin $tables }).Count -eq 0) {
        Write-Host 'Existing project tables found. Kept all existing records.'
    } else {
        throw 'This database is not empty and does not contain all five project tables. Choose a new database name with -Database; setup will not overwrite it.'
    }
    $verified = @(Invoke-LocalSql "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = '$Database';")
    if (@($required | Where-Object { $_ -notin $verified }).Count -ne 0) {
        throw 'Import did not produce all five project tables. Inspect the database before retrying.'
    }
    $env:DB_URL = "jdbc:mysql://127.0.0.1:$Port/$Database"
    $env:DB_USER = $DbUser
    $env:DB_PASSWORD = $localPassword
    Write-Host "Local database ready: $Database on port $Port."
    Write-Host 'Connection settings are available in this PowerShell session only.'
    Write-Host 'Next: .\scripts\run.ps1'
} finally {
    $env:MYSQL_PWD = $previousMysqlPassword
    $OutputEncoding = $previousOutputEncoding
    $localPassword = $null
}
