$ErrorActionPreference = 'Stop'

$mysqlPath = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
$schemaPath = Join-Path $PSScriptRoot 'sql\schema.sql'
$dataPath = Join-Path $PSScriptRoot 'sql\data.sql'

if (!(Test-Path $mysqlPath)) {
    throw "mysql.exe not found: $mysqlPath"
}

if (!(Test-Path $schemaPath)) {
    throw "schema.sql not found: $schemaPath"
}

if (!(Test-Path $dataPath)) {
    throw "data.sql not found: $dataPath"
}

Write-Host '[1/2] Applying schema.sql...'
Get-Content $schemaPath | & $mysqlPath -uroot -p123456 --default-character-set=utf8mb4

Write-Host '[2/2] Applying data.sql...'
Get-Content $dataPath | & $mysqlPath -uroot -p123456 --default-character-set=utf8mb4 enterprise_canteen

Write-Host 'Database initialization completed.'