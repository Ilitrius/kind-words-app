<#
Baut das signierte Release (AAB fuer Play, APK zum Testen) und legt alles unter dist/ ab.
Aufruf im Repo-Wurzelordner (PowerShell):   .\tools\build-release.ps1
Mit -SkipChecks ueberspringt man Lint und Unit-Tests (nicht empfohlen).

Voraussetzungen auf diesem Rechner (nicht im Repo, aus Sicherheitsgruenden):
  - keystore.properties im Repo-Wurzelordner (Upload-Schluessel, gitignored)
  - echte AdMob-IDs (ADMOB_APP_ID, ADMOB_BANNER_ID) in gradle.properties (Projekt oder %USERPROFILE%\.gradle)
  - JDK 17 (JAVA_HOME) und Android SDK (ANDROID_HOME oder local.properties)
Das Skript bricht ab, wenn etwas davon fehlt, damit kein unsigniertes Bundle oder eines mit Test-Anzeigen entsteht.
#>
param([switch]$SkipChecks)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)

function Run($what, [scriptblock]$cmd) {
    Write-Host "==> $what" -ForegroundColor Cyan
    & $cmd
    if ($LASTEXITCODE -ne 0) { throw "Fehlgeschlagen: $what (Exit-Code $LASTEXITCODE)" }
}

# --- Vorbedingungen ---
if (-not (Test-Path 'keystore.properties')) { throw 'keystore.properties fehlt. Ohne Upload-Schluessel wird nicht gebaut.' }
$props = @()
foreach ($p in @('gradle.properties', (Join-Path $env:USERPROFILE '.gradle\gradle.properties'))) {
    if (Test-Path $p) { $props += Get-Content $p }
}
$appId = ($props | Where-Object { $_ -match '^\s*ADMOB_APP_ID\s*=' } | Select-Object -Last 1)
$bannerId = ($props | Where-Object { $_ -match '^\s*ADMOB_BANNER_ID\s*=' } | Select-Object -Last 1)
if (-not $appId -or -not $bannerId) { throw 'ADMOB_APP_ID oder ADMOB_BANNER_ID fehlt in gradle.properties. Sonst enthielte das Release Test-Anzeigen.' }
if (($appId + $bannerId) -match '3940256099942544') { throw 'In gradle.properties stehen Googles Test-IDs. Bitte die echten AdMob-IDs eintragen.' }

$gradleKts = Get-Content 'app\build.gradle.kts' -Raw
$version = [regex]::Match($gradleKts, 'APP_VERSION_NAME\s*=\s*"([^"]+)"').Groups[1].Value
$code = [regex]::Match($gradleKts, 'APP_VERSION_CODE\s*=\s*(\d+)').Groups[1].Value
if (-not $version -or -not $code) { throw 'Version in app\build.gradle.kts nicht gefunden.' }
Write-Host "Version $version (Build $code)" -ForegroundColor Green

# --- Pruefen und bauen ---
if (-not $SkipChecks) {
    Run 'Lint (Debug)' { .\gradlew.bat lintDebug }
    Run 'Unit-Tests' { .\gradlew.bat :app:testDebugUnitTest }
}
Run 'Release bauen (AAB und APK)' { .\gradlew.bat :app:bundleRelease :app:assembleRelease }

# --- Ergebnis nach dist/ ---
$name = "kindwords-$version-build$code-release"
$aab = Get-ChildItem 'app\build\outputs\bundle\release' -Filter '*.aab' | Sort-Object LastWriteTime | Select-Object -Last 1
$apk = Get-ChildItem 'app\build\outputs\apk\release' -Filter '*.apk' | Sort-Object LastWriteTime | Select-Object -Last 1
$map = 'app\build\outputs\mapping\release\mapping.txt'
if (-not $aab) { throw 'Kein AAB gefunden.' }
if (-not (Test-Path $map)) { throw 'mapping.txt fehlt (R8 nicht gelaufen?).' }
New-Item -ItemType Directory -Force dist | Out-Null
Copy-Item $aab.FullName "dist\$name.aab" -Force
if ($apk) { Copy-Item $apk.FullName "dist\$name.apk" -Force }
Copy-Item $map 'dist\mapping.txt' -Force

# --- Signatur pruefen ---
$jarsigner = if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\jarsigner.exe")) { "$env:JAVA_HOME\bin\jarsigner.exe" } else { 'jarsigner' }
$out = & $jarsigner -verify -certs "dist\$name.aab" 2>&1 | Out-String
if ($out -notmatch 'jar verified') { throw "Signatur des AAB nicht bestaetigt:`n$out" }
Write-Host 'Signatur des AAB: OK' -ForegroundColor Green

Write-Host "`nFertig. Hochladen in die Play Console:" -ForegroundColor Green
Get-ChildItem dist | Where-Object { $_.Name -like "$name*" -or $_.Name -eq 'mapping.txt' } |
    ForEach-Object { '{0,-45} {1,10:N1} MB  SHA-256 {2}' -f $_.Name, ($_.Length / 1MB), (Get-FileHash $_.FullName).Hash.Substring(0, 16) }
Write-Host "`nDanach: Tag setzen (siehe docs\release\v1.2.1.md) und GitHub-Release mit docs\release\v1.2.1-notes.md."
