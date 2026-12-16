param([Parameter(Mandatory)][int]$Port, [Parameter(Mandatory)][string]$MySqlClient)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$setup = Join-Path $projectRoot 'scripts/setup-local.ps1'
$mysqlArguments = @('--no-defaults', '--protocol=TCP', '--host=127.0.0.1', "--port=$Port",
    '--user=root', '--batch', '--skip-column-names')
function Sql([string]$Text) {
    $result = $Text | & $MySqlClient @mysqlArguments
    if ($LASTEXITCODE -ne 0) { throw 'Test query failed.' }
    return $result
}
function Check([bool]$Condition, [string]$Name) {
    if (-not $Condition) { throw $Name }
    Write-Output "PASS $Name"
}
# This file is called only by the disposable MySQL runner.
if ($env:FORENX_ISOLATED_SETUP_TEST -ne '1') { throw 'Use scripts/test-isolated-mysql.py --setup-only.' }
$initialPassword = $env:MYSQL_PWD
& $setup -Database forenx_setup_test -Port $Port -MySqlClient $MySqlClient -UseEnvironmentPassword
Check ($env:DB_URL -eq "jdbc:mysql://127.0.0.1:$Port/forenx_setup_test") 'session points to the local database'
Check ($env:DB_USER -eq 'root' -and $env:DB_PASSWORD -eq $initialPassword) 'session credentials configured without changing password'
Check ($env:MYSQL_PWD -eq $initialPassword) 'previous MySQL client environment restored'
Check ((Sql "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA='forenx_setup_test';") -eq '5') 'fresh setup creates all five tables'
Check ((Sql "SELECT COUNT(*) FROM forenx_setup_test.users WHERE username='project_admin';") -eq '1') 'sample administrator imported once'
Sql "UPDATE forenx_setup_test.investigation_cases SET title='LOCAL_SETUP_SENTINEL' WHERE case_id=65; CREATE TABLE forenx_setup_test.keep_me (id INT); INSERT INTO forenx_setup_test.keep_me VALUES (42);" | Out-Null
& $setup -Database forenx_setup_test -Port $Port -MySqlClient $MySqlClient -UseEnvironmentPassword
Check ((Sql "SELECT title FROM forenx_setup_test.investigation_cases WHERE case_id=65;") -eq 'LOCAL_SETUP_SENTINEL') 'repeat setup preserves edited records'
Check ((Sql "SELECT id FROM forenx_setup_test.keep_me;") -eq '42') 'repeat setup preserves additional tables'
Sql "CREATE DATABASE forenx_setup_partial; CREATE TABLE forenx_setup_partial.keep_me (id INT); INSERT INTO forenx_setup_partial.keep_me VALUES (7);" | Out-Null
$rejected = $false
try { & $setup -Database forenx_setup_partial -Port $Port -MySqlClient $MySqlClient -UseEnvironmentPassword }
catch { $rejected = $_.Exception.Message -like '*will not overwrite*' }
Check $rejected 'partial or unrelated database is rejected'
Check ((Sql "SELECT id FROM forenx_setup_partial.keep_me;") -eq '7') 'rejected setup leaves existing data intact'
Check ($env:DB_URL -eq "jdbc:mysql://127.0.0.1:$Port/forenx_setup_test") 'rejected setup leaves working application connection unchanged'
Check ($env:MYSQL_PWD -eq $initialPassword) 'MySQL client environment restored after failure'
