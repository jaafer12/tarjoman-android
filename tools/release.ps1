param(
    [Parameter(Mandatory = $true)]
    [string]$Version,

    [Parameter(Mandatory = $true)]
    [string]$Notes
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$tomlPath = Join-Path $root "gradle\libs.versions.toml"
$changelogPath = Join-Path $root "CHANGELOG.md"

$toml = Get-Content $tomlPath -Raw -Encoding UTF8
if ($toml -match 'appVersionCode\s*=\s*"(\d+)"') {
    $newCode = [int]$Matches[1] + 1
} else {
    throw "Could not find appVersionCode in libs.versions.toml"
}

$toml = $toml -replace 'appVersionName\s*=\s*"[^"]+"', "appVersionName = `"$Version`""
$toml = $toml -replace 'appVersionCode\s*=\s*"\d+"', "appVersionCode = `"$newCode`""
Set-Content -Path $tomlPath -Value $toml -Encoding UTF8

$dateStr = Get-Date -Format "yyyy-MM-dd"
$bullets = ($Notes -split '\|') | ForEach-Object { "- $($_.Trim())" } | Where-Object { $_ -ne "-" }
$releaseBody = $bullets -join "`n"

$oldChangelog = Get-Content $changelogPath -Raw -Encoding UTF8
$headerIdx = $oldChangelog.IndexOf("## ")
$newSection = "## $Version — $dateStr`n`n$releaseBody`n`n"
if ($headerIdx -ge 0) {
    $updatedChangelog = $oldChangelog.Substring(0, $headerIdx) + $newSection + $oldChangelog.Substring($headerIdx)
} else {
    $updatedChangelog = "$oldChangelog`n$newSection"
}
Set-Content -Path $changelogPath -Value $updatedChangelog -Encoding UTF8

Write-Host "Building signed APK v$Version (code $newCode)..." -ForegroundColor Cyan
& "$root\gradlew.bat" assembleRelease --console=plain
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed!" }

$apkPath = Join-Path $root "app\build\outputs\apk\release\TarjomanIranPro-$Version-release.apk"
if (-not (Test-Path $apkPath)) { throw "APK not found at $apkPath" }

git add .
git commit -m "Release v$Version"
git push origin main

gh release create "v$Version" $apkPath --title "ترجمان إيران برو v$Version" --notes $releaseBody
Write-Host "Published v$Version to GitHub Releases!" -ForegroundColor Green
