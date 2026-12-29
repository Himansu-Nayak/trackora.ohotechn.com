param(
    [string[]]$Paths = @("backend\trackora-api\src", "frontend\src", "scripts", "docs")
)

$ErrorActionPreference = "Stop"
$patterns = @(
    "\bre_[A-Za-z0-9_]{12,}",
    "\bAKIA[0-9A-Z]{16}",
    "-----BEGIN (RSA|EC|OPENSSH|PGP)? ?PRIVATE KEY-----",
    "\bsk_live_[0-9a-zA-Z]{16,}"
)

$findings = @()
foreach ($path in $Paths) {
    if (Test-Path $path) {
        $files = Get-ChildItem -Path $path -Recurse -File -ErrorAction SilentlyContinue
        foreach ($file in $files) {
            if ($file.FullName -match "\\node_modules\\|\\target\\|\\.next\\") { continue }
            $hits = Select-String -Path $file.FullName -Pattern $patterns -ErrorAction SilentlyContinue
            if ($hits) {
                foreach ($hit in $hits) {
                    $findings += "$($file.FullName):$($hit.LineNumber)"
                }
            }
        }
    }
}

if ($findings.Count -gt 0) {
    Write-Host "SECRET SCAN FAILED: $($findings.Count) potential secret(s) detected:"
    $findings | ForEach-Object { Write-Host " - $_" }
    exit 1
}

Write-Host "SECRET SCAN PASSED: 0 secrets detected."
exit 0
