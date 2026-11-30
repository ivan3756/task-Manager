$ErrorActionPreference = 'Stop'
$db = Join-Path $env:USERPROFILE '.task-manager\tasks.db'
if (-not (Test-Path -LiteralPath $db)) {
    Write-Host 'Database not found yet. Nothing to back up.' -ForegroundColor Yellow
    exit 0
}
$backupRoot = Join-Path (Split-Path -Parent $db) 'backups'
New-Item -ItemType Directory -Path $backupRoot -Force | Out-Null
$stamp = Get-Date -Format 'yyyy-MM-dd_HH-mm-ss'
$target = Join-Path $backupRoot $stamp
New-Item -ItemType Directory -Path $target -Force | Out-Null
foreach ($suffix in @('', '-wal', '-shm')) {
    $source = "$db$suffix"
    if (Test-Path -LiteralPath $source) {
        Copy-Item -LiteralPath $source -Destination (Join-Path $target (Split-Path -Leaf $source)) -Force
    }
}
# Keep the 20 most recent backup folders.
$old = Get-ChildItem -LiteralPath $backupRoot -Directory | Sort-Object Name -Descending | Select-Object -Skip 20
foreach ($folder in $old) {
    Remove-Item -LiteralPath $folder.FullName -Recurse -Force
}
Write-Host "Backup created: $target" -ForegroundColor Green
