# Loads the shared demo data into a local PostgreSQL database and copies the demo files into backend storage.
# WARNING: replaces every row in the target database (schema and Flyway history are kept). See README.md.
#
# Usage (from this folder, backend stopped, database already migrated by starting the backend once):
#   .\Load-DemoData.ps1
#   .\Load-DemoData.ps1 -Port 55432 -StorageDir D:\path\to\storage -PsqlPath "C:\Program Files\PostgreSQL\17\bin\psql.exe"
param(
    [string]$Database = 'mealplatform',
    [string]$DbHost = 'localhost',
    [int]$Port = 5432,
    [string]$User = 'postgres',
    [string]$StorageDir = (Join-Path $PSScriptRoot '..\backend\storage'),
    [string]$PsqlPath = '',
    [switch]$Yes
)
$ErrorActionPreference = 'Stop'

function Find-Psql {
    if ($PsqlPath) { return $PsqlPath }
    $cmd = Get-Command psql -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $found = Get-ChildItem 'C:\Program Files\PostgreSQL\*\bin\psql.exe' -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1
    if ($found) { return $found.FullName }
    throw 'psql not found. Add PostgreSQL bin to PATH or pass -PsqlPath.'
}

$psql = Find-Psql
$dataFile = Join-Path $PSScriptRoot 'demo-data.sql'
$filesDir = Join-Path $PSScriptRoot 'storage'
if (!(Test-Path -LiteralPath $dataFile)) { throw "Missing $dataFile" }

if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) {
    throw 'Port 8080 is in use. Stop the backend before loading demo data, then start it again afterwards.'
}

Write-Host "Target database : $User@${DbHost}:$Port/$Database"
Write-Host "Storage folder  : $StorageDir"
Write-Host 'All existing rows in this database will be replaced by the demo data.'
if (-not $Yes) {
    $answer = Read-Host 'Type YES to continue'
    if ($answer -ne 'YES') { Write-Host 'Cancelled.'; exit 1 }
}

$env:PGCLIENTENCODING = 'UTF8'
$migrated = & $psql -h $DbHost -p $Port -U $User -d $Database -tAc "select to_regclass('public.user_account') is not null"
if ($LASTEXITCODE -ne 0) { throw 'Cannot connect to the database. Check host, port, user and password (set PGPASSWORD if needed).' }
if ("$migrated".Trim() -ne 't') {
    throw 'Tables not found. Start the backend once so Flyway creates the schema, stop it, then run this script again.'
}

# One transaction: empty every table except the Flyway history, then load the data dump.
# session_replication_role = replica skips foreign-key checks while rows are loaded in dump order.
$wrapper = Join-Path ([IO.Path]::GetTempPath()) ("load-demo-data-" + [guid]::NewGuid().ToString('N') + '.sql')
$dataPath = $dataFile -replace '\\', '/'
@"
\set ON_ERROR_STOP on
BEGIN;
SET session_replication_role = replica;
DO `$`$
DECLARE r record;
BEGIN
  FOR r IN SELECT tablename FROM pg_tables WHERE schemaname = 'public' AND tablename <> 'flyway_schema_history' LOOP
    EXECUTE format('TRUNCATE TABLE public.%I CASCADE', r.tablename);
  END LOOP;
END
`$`$;
\i '$dataPath'
COMMIT;
"@ | Set-Content -LiteralPath $wrapper -Encoding ASCII

try {
    & $psql -h $DbHost -p $Port -U $User -d $Database -q -f $wrapper
    if ($LASTEXITCODE -ne 0) { throw 'Loading demo data failed; the database was left unchanged.' }
} finally {
    Remove-Item -LiteralPath $wrapper -ErrorAction SilentlyContinue
}

New-Item -ItemType Directory -Force -Path $StorageDir | Out-Null
Copy-Item -Path (Join-Path $filesDir '*') -Destination $StorageDir -Recurse -Force

$counts = & $psql -h $DbHost -p $Port -U $User -d $Database -tAc "select (select count(*) from supplier) || ' suppliers, ' || (select count(*) from company) || ' companies, ' || (select count(*) from meal_order) || ' orders, ' || (select count(*) from dish) || ' dishes'"
Write-Host "Loaded: $counts"
Write-Host 'Done. Start the backend and sign in with the demo accounts listed in README.md.'
