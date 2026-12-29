param(
    [Parameter(Mandatory = $true)]
    [string]$BackupFile,
    [string]$TargetDatabase = "trackora_phase13_restore_test",
    [string]$DatabaseUser = "trackora_app"
)

$ErrorActionPreference = "Stop"
$psql = (Get-Command psql -ErrorAction SilentlyContinue).Source
if (-not $psql -and (Test-Path "C:\Program Files\PostgreSQL\17\bin\psql.exe")) {
    $psql = "C:\Program Files\PostgreSQL\17\bin\psql.exe"
}
if (-not $psql) {
    throw "psql executable not found."
}

if (-not (Test-Path $BackupFile)) {
    throw "Backup file not found: $BackupFile"
}

$checksumFile = "${BackupFile}.sha256"
if (Test-Path $checksumFile) {
    $expected = ((Get-Content $checksumFile) -split "\s+")[0]
    $actual = (Get-FileHash -Path $BackupFile -Algorithm SHA256).Hash
    if ($expected -ne $actual) {
        throw "Checksum mismatch for $BackupFile"
    }
    Write-Host "Checksum verified: $actual"
}

& $psql -U $DatabaseUser -d $TargetDatabase -f $BackupFile
if ($LASTEXITCODE -ne 0) {
    throw "Restore failed with exit code $LASTEXITCODE"
}
Write-Host "Restore completed into $TargetDatabase"
