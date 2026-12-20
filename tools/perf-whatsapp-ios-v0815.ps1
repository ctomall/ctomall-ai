param(
    [string]$Serial = "emulator-5558",
    [string]$Adb = "E:\dev\android-sdk\platform-tools\adb.exe",
    [string]$Node = "node",
    [string]$MockBridge = "",
    [int]$ForwardPort = 18791,
    [string]$OutDir = ""
)

# v0.8.15 performance comparison (scroll fast path without HazeEffect/shadow).
# Reproducible on the read-only whaleness-clean AVD. It does NOT touch emulator-5554.
# Prereqs: device booted/unlocked, v0.8.15-compose (code49) installed, adb root available.
# It clears the app's data on the selected QA emulator only.

$ErrorActionPreference = "Stop"
$repo = Split-Path -Parent $PSScriptRoot
if (-not $MockBridge) { $MockBridge = Join-Path $repo "tools\mock-bridge.mjs" }
if (-not $OutDir) { $OutDir = Join-Path $repo "docs\perf" }
if (-not (Test-Path -LiteralPath $Adb)) { throw "adb not found: $Adb" }
if (-not (Test-Path -LiteralPath $MockBridge)) { throw "mock bridge not found: $MockBridge" }
if ($Serial -ne "emulator-5558") {
    throw "Refusing: this script clears app data and is only allowed on the disposable read-only QA AVD emulator-5558."
}
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null
# Windows PowerShell's Start-Process rejects the duplicated HTTP_PROXY/http_proxy
# spelling in this shell. The mock bridge is local-only, so drop proxy variables
# for this measurement process before spawning it.
foreach ($k in @("http_proxy", "https_proxy", "HTTP_PROXY", "HTTPS_PROXY", "NO_PROXY", "no_proxy")) {
    Remove-Item -LiteralPath "Env:$k" -ErrorAction SilentlyContinue
}

$script:AdbPath = $Adb
$script:Serial = $Serial
$app = "com.ctomall.ai"
$component = "com.ctomall.ai/com.ctomall.ai.compose.MainActivity"
$uiPath = Join-Path ([IO.Path]::GetTempPath()) "ctomall-perf-ui.xml"

function Invoke-Adb {
    $prev = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    try { & $script:AdbPath -s $script:Serial @args 2>$null } finally { $ErrorActionPreference = $prev }
}
function Get-NowMs { [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds() }
function Get-UiTexts {
    Invoke-Adb shell uiautomator dump /sdcard/window.xml | Out-Null
    $raw = (Invoke-Adb shell cat /sdcard/window.xml) -join "`n"
    if ($raw -notmatch "<hierarchy") { return @() }
    try { return @(([xml]$raw).SelectNodes("//node") | ForEach-Object { $_.text } | Where-Object { $_ }) } catch { return @() }
}
function Get-AnrFiles {
    $prev = $ErrorActionPreference; $ErrorActionPreference = "Continue"
    try {
        $result = & $script:AdbPath -s $script:Serial shell 'ls /data/anr 2>/dev/null'
        return @($result | ForEach-Object { "$_".Trim() } | Where-Object { $_ -match '^(anr_|trace_)' } | Sort-Object -Unique)
    } finally { $ErrorActionPreference = $prev }
}
function Get-StartMetrics {
    param([string]$Phase)
    Invoke-Adb shell am force-stop $app | Out-Null
    Start-Sleep -Milliseconds 500
    Invoke-Adb logcat -c | Out-Null
    $raw = (Invoke-Adb shell am start -W -n $component) -join "`n"
    $total = [regex]::Match($raw, 'TotalTime:\s*(\d+)').Groups[1].Value
    $wait = [regex]::Match($raw, 'WaitTime:\s*(\d+)').Groups[1].Value
    if (-not $total) { throw "am start -W gave no TotalTime during $Phase`n$raw" }
    Start-Sleep -Seconds 8
    $procId = ((Invoke-Adb shell pidof $app) -join "`n").Trim()
    if (-not $procId) { throw "app process not found after startup during $Phase" }
    $lc = (Invoke-Adb shell logcat -d --pid=$procId -t 5000) -join "`n"
    $skipped = 0
    foreach ($m in [regex]::Matches($lc, 'Skipped (\d+) frames')) { $skipped += [int]$m.Groups[1].Value }
    $davey = 0
    foreach ($m in [regex]::Matches($lc, 'Davey! duration=(\d+)ms')) { $davey = [Math]::Max($davey, [int]$m.Groups[1].Value) }
    $all = (Invoke-Adb logcat -d -t 3000) -join "`n"
    $logAnr = ([regex]::Matches($all, 'ANR in com\.ctomall\.ai')).Count
    $out = [ordered]@{
        phase = $Phase
        totalTimeMs = [int]$total
        waitTimeMs = [int]$wait
        skippedFrames = $skipped
        maxDaveyMs = $davey
        logcatAnrCount = $logAnr
        pidAtMeasure = $procId
    }
    Write-Host ("[START] {0}: TotalTime={1}ms WaitTime={2}ms Skipped={3} maxDavey={4}ms logcatAnr={5}" -f $Phase, $out.totalTimeMs, $out.waitTimeMs, $out.skippedFrames, $out.maxDaveyMs, $out.logcatAnrCount)
    return $out
}

# --- Environment -----------------------------------------------------------
& $script:AdbPath -s $script:Serial root | Out-Null
Start-Sleep -Seconds 1
Invoke-Adb shell input keyevent 82 | Out-Null
Invoke-Adb shell wm dismiss-keyguard | Out-Null
Invoke-Adb shell svc power stayon true | Out-Null
Invoke-Adb shell cmd uimode night no | Out-Null
Invoke-Adb shell settings put global window_animation_scale 1.0 | Out-Null
Invoke-Adb shell settings put global transition_animation_scale 1.0 | Out-Null
Invoke-Adb shell settings put global animator_duration_scale 1.0 | Out-Null

$pkgOut = (Invoke-Adb shell dumpsys package $app) -join "`n"
$versionCode = [int]([regex]::Match($pkgOut, 'versionCode=(\d+)').Groups[1].Value)
$versionName = [regex]::Match($pkgOut, 'versionName=([^\s]+)').Groups[1].Value
if ($versionName -ne "0.8.15-compose" -or $versionCode -ne 49) {
    throw "Expected v0.8.15-compose code49, got $versionName code$versionCode. Refusing to label this a v0.8.5 run."
}
$envInfo = [ordered]@{
    serial = $Serial
    sdk = (Invoke-Adb shell getprop ro.build.version.sdk | Out-String).Trim()
    abi = (Invoke-Adb shell getprop ro.product.cpu.abi | Out-String).Trim()
    wmSize = (Invoke-Adb shell wm size | Out-String).Trim()
    wmDensity = (Invoke-Adb shell wm density | Out-String).Trim()
    gpu = "swiftshader_indirect (AVD launch flag)"
    memoryMb = 1536
    nightMode = "no"
    windowAnimationScale = (Invoke-Adb shell settings get global window_animation_scale | Out-String).Trim()
    transitionAnimationScale = (Invoke-Adb shell settings get global transition_animation_scale | Out-String).Trim()
    animatorDurationScale = (Invoke-Adb shell settings get global animator_duration_scale | Out-String).Trim()
    measuredAt = (Get-Date).ToString("o")
}
$apkBytes = (Get-Item -LiteralPath (Join-Path $repo "release\CtomallAI-v0.8.15-compose.apk")).Length
$appInfo = [ordered]@{
    package = $app
    versionName = $versionName
    versionCode = $versionCode
    apkBytes = $apkBytes
}

$anrBefore = @(Get-AnrFiles)
$mockProc = $null
$oldPref = $ErrorActionPreference
try {
    # --- Startup: first launch after pm clear, then 3 warm cold starts -----
    Invoke-Adb forward "tcp:$ForwardPort" tcp:8788 | Out-Null
    Invoke-Adb shell pm clear $app | Out-Null
    $fresh = Get-StartMetrics "freshData"

    $sessionReady = $false
    for ($i = 0; $i -lt 40; $i++) {
        try {
            $r = Invoke-WebRequest -Uri "http://127.0.0.1:$ForwardPort/api/session" -UseBasicParsing -TimeoutSec 2
            if ($r.StatusCode -eq 200) { $sessionReady = $true; break }
        } catch {}
        Start-Sleep -Milliseconds 500
    }
    if (-not $sessionReady) { throw "native bridge /api/session did not become ready on forward $ForwardPort" }
    $seed = Invoke-WebRequest -Uri "http://127.0.0.1:$ForwardPort/api/demo/seed" -Method Post -ContentType "application/json" -Body "{}" -UseBasicParsing -TimeoutSec 5
    Write-Host "[SEED] $(($seed.Content -replace '[\r\n]+',' '))"
    Start-Sleep -Seconds 2

    $warm = @()
    for ($i = 1; $i -le 3; $i++) { $warm += Get-StartMetrics "warmCold-$i" }

    # --- Long-list scroll: mock long fixture via adb reverse -----------------
    Invoke-Adb forward --remove "tcp:$ForwardPort" | Out-Null
    Invoke-Adb shell am force-stop $app | Out-Null
    Invoke-Adb shell pm clear $app | Out-Null

    $mockOut = Join-Path ([IO.Path]::GetTempPath()) "ctomall-perf-mock-out.log"
    $mockErr = Join-Path ([IO.Path]::GetTempPath()) "ctomall-perf-mock-err.log"
    $mockProc = Start-Process -FilePath $Node -ArgumentList @($MockBridge, "8788", "long") -PassThru -WindowStyle Hidden -RedirectStandardOutput $mockOut -RedirectStandardError $mockErr
    $mockReady = $false
    for ($i = 0; $i -lt 40; $i++) {
        if ($mockProc.HasExited) { throw "mock bridge exited early: $(Get-Content -LiteralPath $mockErr -Raw -ErrorAction SilentlyContinue)" }
        try {
            $r = Invoke-WebRequest -Uri "http://127.0.0.1:8788/api/session" -UseBasicParsing -TimeoutSec 2
            if ($r.StatusCode -eq 200) { $mockReady = $true; break }
        } catch {}
        Start-Sleep -Milliseconds 250
    }
    if (-not $mockReady) { throw "mock bridge on 8788 did not become ready" }
    Invoke-Adb reverse tcp:8788 tcp:8788 | Out-Null

    Invoke-Adb logcat -c | Out-Null
    Invoke-Adb shell am start -n $component | Out-Null
    $loaded = $false
    for ($i = 0; $i -lt 50; $i++) {
        Start-Sleep -Milliseconds 500
        $texts = Get-UiTexts
        if ($texts | Where-Object { $_ -like "QA 长列表*" }) { $loaded = $true; break }
    }
    if (-not $loaded) { throw "long-list QA fixture did not become visible" }
    Start-Sleep -Seconds 2

    $memBefore = (Invoke-Adb shell dumpsys meminfo $app) -join "`n"
    $gfxReset = (Invoke-Adb shell dumpsys gfxinfo $app reset) -join "`n"
    $swipeStart = Get-NowMs
    for ($i = 0; $i -lt 12; $i++) {
        if (($i % 2) -eq 0) { Invoke-Adb shell input swipe 540 1750 540 950 250 | Out-Null }
        else { Invoke-Adb shell input swipe 540 950 540 1750 250 | Out-Null }
        Start-Sleep -Milliseconds 250
    }
    $swipeEnd = Get-NowMs
    Start-Sleep -Milliseconds 800
    $gfx = (Invoke-Adb shell dumpsys gfxinfo $app) -join "`n"
    $memAfter = (Invoke-Adb shell dumpsys meminfo $app) -join "`n"

    Set-Content -LiteralPath (Join-Path $OutDir "v0815-gfxinfo-long.txt") -Value $gfx -Encoding UTF8
    Set-Content -LiteralPath (Join-Path $OutDir "v0815-meminfo-after-scroll.txt") -Value $memAfter -Encoding UTF8

    function Get-Num([string]$Text, [string]$Pattern) {
        $m = [regex]::Match($Text, $Pattern)
        if ($m.Success) { return $m.Groups[1].Value }
        return ""
    }
    function Get-Int([string]$Text, [string]$Pattern) {
        $v = Get-Num $Text $Pattern
        if (-not $v) { return $null }
        return [int]$v
    }
    function Get-Mem([string]$Text) {
        return [ordered]@{
            totalPssKb = Get-Int $Text 'TOTAL PSS:\s*(\d+)'
            totalRssKb = Get-Int $Text 'TOTAL RSS:\s*(\d+)'
            totalSwapPssKb = Get-Int $Text 'TOTAL SWAP PSS:\s*(\d+)'
            javaHeapPssKb = Get-Int $Text 'Java Heap:\s*(\d+)'
            nativeHeapPssKb = Get-Int $Text 'Native Heap:\s*(\d+)'
            graphicsPssKb = Get-Int $Text 'Graphics:\s*(\d+)'
        }
    }
    $gfxInfo = [ordered]@{
        elapsedMs = $swipeEnd - $swipeStart
        swipes = 12
        totalFrames = Get-Int $gfx 'Total frames rendered:\s*(\d+)'
        jankyFrames = Get-Int $gfx 'Janky frames:\s*(\d+)'
        jankyPct = [double](Get-Num $gfx 'Janky frames:\s*\d+\s*\(([0-9.]+)%\)')
        p50Ms = Get-Int $gfx '(?m)^50th percentile:\s*(\d+)ms'
        p90Ms = Get-Int $gfx '(?m)^90th percentile:\s*(\d+)ms'
        p95Ms = Get-Int $gfx '(?m)^95th percentile:\s*(\d+)ms'
        p99Ms = Get-Int $gfx '(?m)^99th percentile:\s*(\d+)ms'
        missedVsync = Get-Int $gfx 'Number Missed Vsync:\s*(\d+)'
        slowUiThread = Get-Int $gfx 'Number Slow UI thread:\s*(\d+)'
        slowIssueDrawCommands = Get-Int $gfx 'Number Slow issue draw commands:\s*(\d+)'
        frameDeadlineMissed = Get-Int $gfx 'Number Frame deadline missed:\s*(\d+)'
    }
    if ($gfxInfo.totalFrames) {
        $gfxInfo["fps"] = [Math]::Round([double]$gfxInfo.totalFrames / ([double]$gfxInfo.elapsedMs / 1000.0), 1)
    }
    $longList = [ordered]@{
        fixture = "tools/mock-bridge.mjs 8788 long (16 QA long-list chats + 1 seed chat)"
        gfxinfo = $gfxInfo
        memoryBeforeScroll = Get-Mem $memBefore
        memoryAfterScroll = Get-Mem $memAfter
    }

    $anrAfter = @(Get-AnrFiles)
    $newAnr = @($anrAfter | Where-Object { $anrBefore -notcontains $_ })
    $result = [ordered]@{
        schema = "ctomall-perf-baseline/v1"
        baseline = "v0.8.15-compose (Haze 1.7.3)"
        environment = $envInfo
        app = $appInfo
        startup = [ordered]@{
            freshData = $fresh
            warmCold = $warm
            warmMedianTotalTimeMs = [int]((@($warm | Sort-Object totalTimeMs)[1]).totalTimeMs)
            warmMaxSkippedFrames = [int](($warm | ForEach-Object { [int]$_.skippedFrames } | Measure-Object -Maximum).Maximum)
            warmMaxDaveyMs = [int](($warm | ForEach-Object { [int]$_.maxDaveyMs } | Measure-Object -Maximum).Maximum)
        }
        longList = $longList
        anr = [ordered]@{
            before = $anrBefore.Count
            after = $anrAfter.Count
            newDuringRun = $newAnr.Count
            newFiles = $newAnr
        }
        caveats = @(
            "Emulator: swiftshader_indirect software GPU; results are relative gate evidence, not real-device GPU performance.",
            "freshData means pm clear followed by first launch (APK already installed); not a cold boot or a new APK install.",
            "Battery/energy not measured: AVD was on AC and reported 0mAh discharge in this setup.",
            "gfxinfo percentiles cover the 12-swipe long-list scroll only and include software-rendered frames."
        )
    }
    $json = $result | ConvertTo-Json -Depth 8
    Set-Content -LiteralPath (Join-Path $OutDir "v0815-baseline.json") -Value $json -Encoding UTF8
    Write-Host "[LONG] frames=$($gfxInfo.totalFrames) janky=$($gfxInfo.jankyFrames) ($($gfxInfo.jankyPct)%) p50=$($gfxInfo.p50Ms)ms p90=$($gfxInfo.p90Ms)ms p95=$($gfxInfo.p95Ms)ms p99=$($gfxInfo.p99Ms)ms fps=$($gfxInfo.fps)"
    Write-Host "[MEM] before=$(Get-Mem $memBefore | ConvertTo-Json -Compress) after=$(Get-Mem $memAfter | ConvertTo-Json -Compress)"
    Write-Host "[ANR] new=$($newAnr.Count) total=$($anrAfter.Count)"
    Write-Host "[OUT] $(Join-Path $OutDir 'v0815-baseline.json')"
} finally {
    $ErrorActionPreference = $oldPref
    if ($mockProc -and -not $mockProc.HasExited) { Stop-Process -Id $mockProc.Id -Force -ErrorAction SilentlyContinue }
    try { Invoke-Adb reverse --remove tcp:8788 | Out-Null } catch {}
    try { Invoke-Adb forward --remove "tcp:$ForwardPort" | Out-Null } catch {}
}
