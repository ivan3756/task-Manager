$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

Write-Host "Checking required libraries..."
& powershell.exe -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'SETUP_LIBS.ps1')
if ($LASTEXITCODE -ne 0) {
    Write-Error "Could not prepare required libraries."
    exit 1
}

$sourceRoot = Join-Path $PSScriptRoot 'src\main\java'
$sources = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
if ($sources.Count -eq 0) {
    Write-Error "No Java source files found."
    exit 1
}

$outDir = Join-Path $PSScriptRoot 'out'
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

Write-Host "Compiling Task Manager..."
$javacArgs = @(
    '-encoding', 'UTF-8',
    '--release', '21',
    '--module-path', 'lib\javafx',
    '--add-modules', 'javafx.controls,javafx.fxml',
    '-cp', 'lib\*',
    '-d', 'out'
) + $sources

& javac @javacArgs
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$resources = Join-Path $PSScriptRoot 'src\main\resources'
if (Test-Path -LiteralPath $resources) {
    Write-Host "Copying application resources..."
    Copy-Item -Path (Join-Path $resources '*') -Destination $outDir -Recurse -Force
}
exit 0
