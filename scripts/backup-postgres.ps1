param(
    [string]$DatabaseName = "trackora_phase13_test",
    [string]$DatabaseUser = "trackora_app",
    [string]$BackupDir = "backups",
    [int]$RetentionDays = 7
)

$ErrorActionPreference = "Stop"
$pgDump = (Get-Command pg_dump -ErrorAction SilentlyContinue).Source
if (-not $pgDump -and (Test-Path "C:\Program Files\PostgreSQL\17\bin\pg_dump.exe")) {
    $pgDump = "C:\Program Files\PostgreSQL\17\bin\pg_dump.exe"
}
if (-not $pgDump) {
    throw "pg_dump executable not found."
}

if (-not (Test-Path $BackupDir)) {
    New-Item -ItemType Directory -Path $BackupDir | Out-Null
}

$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$backupFile = Join-Path $BackupDir "${DatabaseName}_${timestamp}.sql"
$checksumFile = "${backupFile}.sha256"

& $pgDump -U $DatabaseUser -d $DatabaseName -F p -f $backupFile
if ($LASTEXITCODE -ne 0) {
    throw "pg_dump failed with exit code $LASTEXITCODE"
}

$hash = (Get-FileHash -Path $backupFile -Algorithm SHA256).Hash
Set-Content -Path $checksumFile -Value "$hash  $(Split-Path $backupFile -Leaf)"

$cutoff = (Get-Date).AddDays(-$RetentionDays)
Get-ChildItem -Path $BackupDir -Filter "${DatabaseName}_*.sql*" | Where-Object { $_.LastWriteTime -lt $cutoff } | Remove-Item -Force

Write-Host "Backup completed: $backupFile (SHA256: $hash)"
