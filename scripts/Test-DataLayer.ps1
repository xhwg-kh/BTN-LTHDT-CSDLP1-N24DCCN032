param(
    [string]$Server = 'tcp:localhost,1433',
    [string]$JdbcAddress = 'localhost:1433'
)

$ErrorActionPreference = 'Stop'
$project = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$testWork = Join-Path ([IO.Path]::GetTempPath()) ('qlvt-data-test-' + [Guid]::NewGuid().ToString('N'))
$testDb = 'QuanLyVatTu_Test_' + (Get-Date -Format 'yyyyMMdd_HHmmss') + '_' + [Guid]::NewGuid().ToString('N').Substring(0, 8)
if ($testDb -notmatch '^QuanLyVatTu_Test_[0-9]{8}_[0-9]{6}_[a-f0-9]{8}$') { throw 'Invalid temporary database name.' }
New-Item -ItemType Directory -Path $testWork | Out-Null
$oldTestUrl = $env:QLVT_TEST_DB_URL
$exitTest = 1
Push-Location -LiteralPath $project
try {
    $schema = [IO.File]::ReadAllText((Join-Path $project 'database\01_schema.sql')).Replace('QuanLyVatTu', $testDb)
    $schemaPath = Join-Path $testWork 'schema.sql'
    [IO.File]::WriteAllText($schemaPath, $schema, [Text.UTF8Encoding]::new($true))
    & sqlcmd -S $Server -E -C -b -l 5 -i $schemaPath | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Could not create the temporary SQL Server database.' }

    $login = $env:DB_USER
    if ([string]::IsNullOrWhiteSpace($login)) {
        foreach ($configPath in @('src\main\resources\database.properties', 'config\database.properties')) {
            if (Test-Path -LiteralPath $configPath) {
                $line = Get-Content -LiteralPath $configPath |
                    Where-Object { $_ -match '^\s*db\.user\s*=' } | Select-Object -Last 1
                if ($null -ne $line) { $login = ($line -split '=', 2)[1].Trim() }
            }
        }
    }
    if ($login -notmatch '^[A-Za-z0-9_]+$') { throw 'Configure a SQL login in DB_USER or config/database.properties.' }
    $grant = "CREATE USER [$login] FOR LOGIN [$login]; ALTER ROLE db_datareader ADD MEMBER [$login]; ALTER ROLE db_datawriter ADD MEMBER [$login];"
    & sqlcmd -S $Server -E -C -b -l 5 -d $testDb -Q $grant | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Could not grant the SQL login access to the temporary database.' }

    $env:QLVT_TEST_DB_URL = "jdbc:sqlserver://$JdbcAddress;databaseName=$testDb;encrypt=true;trustServerCertificate=true;loginTimeout=5"
    Write-Output ('SQL_SERVER_TEST_DATABASE: ' + $testDb)
    & mvn --batch-mode --no-transfer-progress test
    $exitTest = $LASTEXITCODE
} finally {
    $env:QLVT_TEST_DB_URL = $oldTestUrl
    try {
        & sqlcmd -S $Server -E -C -b -l 5 -d master -Q "IF DB_ID(N'$testDb') IS NOT NULL BEGIN ALTER DATABASE [$testDb] SET SINGLE_USER WITH ROLLBACK IMMEDIATE; DROP DATABASE [$testDb]; END;" | Out-Null
        if ($LASTEXITCODE -ne 0) { throw ('Could not remove temporary database: ' + $testDb) }
        Write-Output ('REMOVED_TEST_DATABASE: ' + $testDb)
    } finally {
        Pop-Location
        $cleanupPath = [IO.Path]::GetFullPath($testWork)
        $tempPrefix = [IO.Path]::GetFullPath([IO.Path]::GetTempPath()).TrimEnd('\') + '\'
        if (-not $cleanupPath.StartsWith($tempPrefix, [StringComparison]::OrdinalIgnoreCase) -or
            [IO.Path]::GetFileName($cleanupPath) -notmatch '^qlvt-data-test-[a-f0-9]{32}$') {
            throw 'Refusing cleanup outside the temporary test directory.'
        }
        if (Test-Path -LiteralPath $cleanupPath) { Remove-Item -LiteralPath $cleanupPath -Recurse -Force }
    }
}
if ($exitTest -ne 0) { throw 'Data layer tests failed. See target/surefire-reports.' }
