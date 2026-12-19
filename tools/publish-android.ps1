param(
    [string]$Tag = "",
    [string]$NotesFile = "",
    [string]$Notes = "",
    [string]$Repo = "ctomall/ctomall-ai",
    [switch]$DryRun
)

# Publish the APK that was just built by android/build.ps1 as a GitHub Release,
# and update root update.json so installed clients see it via /releases/latest/download/update.json.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$last = Get-Content (Join-Path $root 'android\build\last-build.json') -Raw -Encoding UTF8 | ConvertFrom-Json
$apk = Join-Path $root ("release\CtomallAI-v{0}.apk" -f $last.versionName)
if (-not (Test-Path $apk)) { throw "APK not found: $apk (run android\build.ps1 first)" }
if (-not $Tag) { $Tag = "v" + $last.versionName }
if (-not $Notes) {
    if ($NotesFile -and (Test-Path $NotesFile)) { $Notes = Get-Content $NotesFile -Raw -Encoding UTF8 }
    else { $Notes = [string]$last.notes }
}
$size = (Get-Item $apk).Length
$sha = (Get-FileHash $apk -Algorithm SHA256).Hash.ToLower()
$apkName = Split-Path -Leaf $apk
$apkUrl = "https://github.com/$Repo/releases/download/$Tag/$apkName"
$manifest = [ordered]@{
    versionCode = [int]$last.versionCode
    versionName = [string]$last.versionName
    size        = $size
    sha256      = $sha
    apkUrl      = $apkUrl
    notes       = $Notes
    publishedAt = (Get-Date).ToString('o')
}
$json = $manifest | ConvertTo-Json -Depth 5
[IO.File]::WriteAllText((Join-Path $root 'update.json'), $json, (New-Object System.Text.UTF8Encoding($false)))
Write-Host "prepared update.json: v$($last.versionName) ($($last.versionCode)) $size bytes"
Write-Host "sha256: $sha"

# Verify the repository is set up as the origin before we change anything remotely.
$remote = (& git -C $root remote get-url origin 2>$null)
if ($LASTEXITCODE -ne 0 -or $remote -notmatch [regex]::Escape($Repo)) {
    throw "git origin is '$remote', expected $Repo. Create/push the repo first."
}

if ($DryRun) {
    Write-Host "dry-run: manifest written; no git push / release changes."
    exit 0
}

& gh auth status *> $null
if ($LASTEXITCODE -ne 0) { throw 'gh is not logged in' }

# Commit and push the manifest first so clone users see the same version.
& git -C $root add update.json
& git -C $root -c user.name=ctomall -c user.email=ctomall@users.noreply.github.com commit -m "chore(release): $Tag update manifest" *> $null
if ($LASTEXITCODE -eq 0) {
    & git -C $root push origin main
    if ($LASTEXITCODE -ne 0) { throw 'git push failed' }
} else {
    Write-Host 'update.json unchanged; no manifest commit'
}

# Create the release if missing, otherwise replace its assets.
# gh writes "release not found" to stderr for a missing tag; that is an expected
# probe, so temporarily continue instead of treating it as a terminating error.
$ErrorActionPreference = 'Continue'
& gh release view $Tag --repo $Repo 2>$null | Out-Null
$releaseExists = ($LASTEXITCODE -eq 0)
$notesPath = Join-Path $root 'android\build\release-notes.md'
[IO.File]::WriteAllText($notesPath, $Notes, (New-Object System.Text.UTF8Encoding($false)))
if (-not $releaseExists) {
    # Use --notes-file: passing multi-line notes (with JSON quotes / backticks) as one
    # Windows argument is unreliable and made gh look for a bogus filename in v0.3.0.
    & gh release create $Tag $apk (Join-Path $root 'update.json') --repo $Repo --title "Ctomall AI $Tag" --notes-file $notesPath
    if ($LASTEXITCODE -ne 0) { throw 'gh release create failed' }
    Write-Host "created release $Tag"
} else {
    & gh release upload $Tag $apk (Join-Path $root 'update.json') --repo $Repo --clobber
    if ($LASTEXITCODE -ne 0) { throw 'gh release upload failed' }
    & gh release edit $Tag --repo $Repo --notes-file $notesPath
    if ($LASTEXITCODE -ne 0) { throw 'gh release edit failed' }
    Write-Host "updated release $Tag assets"
}

Write-Host ''
Write-Host "release : https://github.com/$Repo/releases/tag/$Tag"
Write-Host "manifest: https://github.com/$Repo/releases/latest/download/update.json"
Write-Host "apk     : $apkUrl"
