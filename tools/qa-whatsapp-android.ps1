param(
    [string]$Serial = "emulator-5554",
    [string]$Adb = "E:\dev\android-sdk\platform-tools\adb.exe",
    [string]$ScreenshotDir = "",
    [switch]$Fresh
)

$ErrorActionPreference = "Stop"
$repo = Split-Path -Parent $PSScriptRoot
if (-not $ScreenshotDir) { $ScreenshotDir = Join-Path $repo "screenshots" }
if (-not (Test-Path $Adb)) { throw "adb not found: $Adb" }
$app = "com.ctomall.ai"
$component = "com.ctomall.ai/com.ctomall.ai.compose.MainActivity"
$uiPath = Join-Path ([IO.Path]::GetTempPath()) "wa-bridge-ui.xml"
$script:Pass = 0
$script:Checks = New-Object System.Collections.Generic.List[string]

function Adb {
    $previous = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    try {
        & $Adb -s $Serial @args 2>$null
    } finally {
        $ErrorActionPreference = $previous
    }
}

function Get-UiNodes {
    Adb shell uiautomator dump /sdcard/window.xml *> $null
    Adb shell cat /sdcard/window.xml > $uiPath
    $raw = Get-Content -LiteralPath $uiPath -Raw -Encoding UTF8
    return ([xml]$raw).SelectNodes("//node")
}

function Get-AllText {
    return @(Get-UiNodes | ForEach-Object { if ($_.text) { $_.text }; if ($_.'content-desc') { $_.'content-desc' } })
}

function Has-Text([string]$Text) {
    return @(Get-UiNodes | Where-Object { $_.text -eq $Text }).Count -gt 0
}

function Has-Desc([string]$Desc) {
    return @(Get-UiNodes | Where-Object { $_.'content-desc' -eq $Desc }).Count -gt 0
}

function Wait-Text([string]$Text, [int]$Seconds = 10) {
    $deadline = (Get-Date).AddSeconds($Seconds)
    do {
        $n = Get-UiNodes | Where-Object { $_.text -eq $Text } | Select-Object -First 1
        if ($n) { return $n }
        Start-Sleep -Milliseconds 350
    } while ((Get-Date) -lt $deadline)
    throw "Timed out waiting for text: $Text"
}

function Wait-Desc([string]$Desc, [int]$Seconds = 10) {
    $deadline = (Get-Date).AddSeconds($Seconds)
    do {
        $n = Get-UiNodes | Where-Object { $_.'content-desc' -eq $Desc } | Select-Object -First 1
        if ($n) { return $n }
        Start-Sleep -Milliseconds 350
    } while ((Get-Date) -lt $deadline)
    throw "Timed out waiting for content-desc: $Desc"
}

function Get-Center($Node) {
    $m = [regex]::Match($Node.bounds, "\[(\d+),(\d+)\]\[(\d+),(\d+)\]")
    if (-not $m.Success) { throw "Node has no bounds: $($Node.text)" }
    return @(
        [int](([int]$m.Groups[1].Value + [int]$m.Groups[3].Value) / 2),
        [int](([int]$m.Groups[2].Value + [int]$m.Groups[4].Value) / 2)
    )
}

function Tap-Node($Node) {
    $p = Get-Center $Node
    Adb shell input tap $p[0] $p[1] | Out-Null
    Start-Sleep -Milliseconds 500
}

function Tap-Text([string]$Text, [int]$Seconds = 8) {
    Tap-Node (Wait-Text $Text $Seconds)
}

function Tap-Desc([string]$Desc, [int]$Seconds = 8) {
    Tap-Node (Wait-Desc $Desc $Seconds)
}

function Assert-Check([string]$Name, [bool]$Ok, [string]$Evidence = "") {
    if (-not $Ok) { throw "ASSERT FAILED: $Name $Evidence" }
    $script:Pass += 1
    $line = "[PASS $script:Pass] $Name" + $(if ($Evidence) { " | $Evidence" } else { "" })
    $script:Checks.Add($line)
    Write-Output $line
}

function Assert-Text([string]$Text) {
    $node = Wait-Text $Text 10
    Assert-Check "可见文本: $Text" $true "bounds=$($node.bounds)"
}

function Screenshot([string]$Name) {
    $path = Join-Path $ScreenshotDir $Name
    Adb shell screencap -p /sdcard/wa-shot.png | Out-Null
    Adb pull /sdcard/wa-shot.png $path *> $null
    Write-Output "[SHOT] $Name"
}

function Press-Back {
    Adb shell input keyevent 4 | Out-Null
    Start-Sleep -Milliseconds 550
}

function Assert-Home {
    $deadline = (Get-Date).AddSeconds(8)
    do {
        if (Has-Text "WhatsApp" -and (Has-Desc "更多选项")) { return }
        Start-Sleep -Milliseconds 300
    } while ((Get-Date) -lt $deadline)
    throw "Not on home screen"
}

if (-not (Test-Path $ScreenshotDir)) { New-Item -ItemType Directory -Force -Path $ScreenshotDir | Out-Null }
if ($Fresh) {
    Adb shell pm clear $app | Out-Null
    Write-Output "[SETUP] app data cleared on $Serial"
}
Adb shell am force-stop $app | Out-Null
Adb shell am start -n $component | Out-Null

# Cold launch auto-starts the embedded bridge when 8788 is not already served.
$deadline = (Get-Date).AddSeconds(22)
do {
    $nodes = Get-UiNodes
    $offline = @($nodes | Where-Object { $_.text -like "*本机桥未启动*" }).Count -gt 0
    $onlineEmpty = @($nodes | Where-Object { $_.text -eq "没有聊天" }).Count -gt 0
    $hasChats = @($nodes | Where-Object { $_.text -eq "阿哲" }).Count -gt 0
    if ((-not $offline) -and ($onlineEmpty -or $hasChats)) { break }
    Start-Sleep -Milliseconds 500
} while ((Get-Date) -lt $deadline)
if (@($nodes | Where-Object { $_.text -like "*本机桥未启动*" }).Count -gt 0) { throw "Bridge did not come online" }

if (-not $hasChats) {
    Adb forward tcp:18788 tcp:8788 | Out-Null
    # The auto-started native bridge is reachable before its session has
    # finished coming up. Seeding during that window can be wiped when startup
    # settles, so wait for the real /api/session to report idle + tcp ok first.
    $sessionReady = $false
    for ($i = 0; $i -lt 30 -and -not $sessionReady; $i++) {
        try {
            $sessionJson = (Invoke-WebRequest -Uri "http://127.0.0.1:18788/api/session" -UseBasicParsing -TimeoutSec 3).Content | ConvertFrom-Json
            if ($sessionJson.session.status -eq "idle" -and $sessionJson.session.net -like "tcp ok*") {
                $sessionReady = $true
                break
            }
        } catch { }
        Start-Sleep -Milliseconds 700
    }
    if (-not $sessionReady) { throw "Bridge /api/session did not settle to idle + tcp ok" }
    Start-Sleep -Seconds 2
    $seeded = $false
    for ($i = 0; $i -lt 8 -and -not $seeded; $i++) {
        try {
            $r = Invoke-WebRequest -Uri "http://127.0.0.1:18788/api/demo/seed" -Method Post -ContentType "application/json" -Body "{}" -TimeoutSec 4 -UseBasicParsing
            if ($r.StatusCode -eq 200) { $seeded = $true }
        } catch { Start-Sleep -Milliseconds 800 }
    }
    if (-not $seeded) { throw "Could not seed QA bridge via adb forward 18788 -> 8788" }
    Write-Output "[SETUP] QA seed POST /api/demo/seed -> $($r.Content)"
    $null = Wait-Text "阿哲" 12
    Start-Sleep -Seconds 2
    if (-not (Has-Text "阿哲")) { throw "QA seed disappeared after bridge startup settled" }
    Start-Sleep -Milliseconds 500
}
$appPid = (Adb shell pidof $app).Trim()
Assert-Check "主包进程存在" ($appPid -match "^\d+$") "pid=$appPid"

# 1. Inbox: WhatsApp visual shell, filters, unread badges and bridge disclosure.
Assert-Text "WhatsApp"
Assert-Check "三个 filter chips" ((Has-Text "全部") -and (Has-Text "未读") -and (Has-Text "群组"))
Assert-Check "底部四个 WhatsApp tab" ((Has-Desc "聊天") -and (Has-Desc "更新") -and (Has-Desc "社群") -and (Has-Desc "通话"))
Assert-Check "未登录时明确标注桥内测试数据" (Has-Text "未关联设备 · 以下为桥内测试数据，不是真实 WhatsApp 消息")
Assert-Check "FAB 可访问" (Has-Desc "新聊天")
Screenshot "107-apk-v050-wa-inbox.png"

# 2. Unread filter only shows locally unseen conversations.
Adb shell input tap 325 390 | Out-Null
Start-Sleep -Milliseconds 450
Assert-Check "未读过滤含 阿哲" (Has-Text "阿哲")
Assert-Check "未读过滤含 妈妈" (Has-Text "妈妈")
Assert-Check "未读过滤含 设计组" (Has-Text "设计组")
Adb shell input tap 125 390 | Out-Null
Start-Sleep -Milliseconds 450

# 3. Group filter uses the bridge's @g.us JID.
Adb shell input tap 525 390 | Out-Null
Start-Sleep -Milliseconds 450
Assert-Check "群组过滤只有 设计组" ((Has-Text "设计组") -and -not (Has-Text "阿哲") -and -not (Has-Text "妈妈"))
Adb shell input tap 125 390 | Out-Null
Start-Sleep -Milliseconds 450

# 4. Thread: real /api/messages, bubbles, composer; back clears local unseen count.
Tap-Text "阿哲"
$voiceEntry = Wait-Desc "语音消息"
Assert-Check "线程底部有 WhatsApp 风格输入栏" $true "bounds=$($voiceEntry.bounds)"
Assert-Check "线程显示桥内 incoming/outgoing 原文" ((Has-Text "周五的票买好了") -and (Has-Text "几点场？") -and (Has-Text "19:40，万达 6 号厅"))
Assert-Check "线程显示未登录桥内数据" (Has-Text "未登录 · 桥内数据")
Screenshot "115-apk-v050-wa-thread-online.png"
Press-Back
$null = Wait-Text "WhatsApp" 8
Adb shell input tap 325 390 | Out-Null
Start-Sleep -Milliseconds 450
Assert-Check "打开线程后该会话不再出现在未读" (-not (Has-Text "阿哲"))
Screenshot "125-apk-v050-wa-unread-filter.png"
Adb shell input tap 125 390 | Out-Null
Start-Sleep -Milliseconds 450

# 5. Search: empty state, JID digit query, opened from home, two results.
Tap-Desc "搜索"
Assert-Text "搜索联系人、会话摘要或 JID"
Screenshot "108-apk-v050-wa-search-empty.png"
Adb shell input tap 520 215 | Out-Null
Start-Sleep -Milliseconds 350
Adb shell input text "861" | Out-Null
Start-Sleep -Milliseconds 650
Assert-Check "搜索 861 显示 2 个结果" ((Has-Text "聊天 · 2 个结果") -and (Has-Text "阿哲") -and (Has-Text "妈妈") -and -not (Has-Text "设计组"))
Screenshot "109-apk-v050-wa-search-results.png"
Press-Back
Assert-Check "第一次返回只收键盘，仍停留搜索" (Has-Text "聊天 · 2 个结果")
Press-Back
Assert-Home

# 6. New chat picker.
Tap-Desc "新聊天"
Assert-Text "最近聊天"
Assert-Check "新聊天说明边界" (Has-Text "新建陌生对话需桥暴露联系人或建聊接口；当前先从已有会话选择。")
Screenshot "126-apk-v050-wa-new-chat.png"
Press-Back
Assert-Home

# 7. Settings and bridge setup are reachable from WhatsApp overflow.
Tap-Desc "更多选项"
Tap-Text "设置"
Assert-Text "桥接与设备"
Assert-Check "设置页桥接状态在线" (Has-Text "在线 · linked=false · 3 个会话")
Assert-Check "设置页有 AI 与关于入口" ((Has-Text "AI 草稿与运行回执") -and (Has-Text "更新、缓存与诊断"))
Screenshot "121-apk-v050-wa-settings.png"
Tap-Text "关联设备"
Assert-Text "关联 WhatsApp 到本机桥"
Assert-Check "桥接页显示真实 native 版本和本地 API" ((@(Get-AllText | Where-Object { $_ -like "native: glassbridge*127.0.0.1:8788" }).Count -gt 0))
Assert-Check "桥接页显示在线与 linked=false" (Has-Text "桥在线 · linked=false · status=idle")
Screenshot "112-apk-v050-wa-bridge-setup.png"
Press-Back
Start-Sleep -Milliseconds 400
Press-Back
Assert-Home

# 8. Existing AI review and technical profile stay reachable in the new shell.
Tap-Desc "更多选项"
Tap-Text "AI 审阅"
Assert-Text "你点头，才算数。"
Screenshot "127-apk-v050-wa-ai-review.png"
Press-Back
Assert-Home
Tap-Desc "更多选项"
Tap-Text "设置"
Tap-Text "更新、缓存与诊断"
Assert-Text "信任，要看得见。"
Assert-Check "关于页显示 v0.5.0 / code 29" (Has-Text "com.ctomall.ai · 0.5.0 · code 29")
Screenshot "128-apk-v050-wa-about-diagnostics.png"
Press-Back
Start-Sleep -Milliseconds 400
Press-Back
Assert-Home

# 9. Authentic-style bottom tabs are honest about non-integrated bridge domains.
Tap-Desc "更新"
Assert-Text "我的状态"
Assert-Text "还没有状态更新"
Screenshot "122-apk-v050-wa-updates.png"
Tap-Desc "社群"
Assert-Text "还没有社群"
Screenshot "123-apk-v050-wa-communities.png"
Tap-Desc "通话"
Assert-Text "还没有通话记录"
Screenshot "124-apk-v050-wa-calls.png"
Press-Back
Assert-Home

# 10. Send while linked=false: /api/send returns not connected -> amber queued bubble,
# composer clears, bubble is scrolled into view, retry increments attempts, remove works.
Tap-Text "阿哲"
$root = Get-UiNodes | Select-Object -First 1
$m = [regex]::Match($root.bounds, "\[(\d+),(\d+)\]\[(\d+),(\d+)\]")
$w = [int]$m.Groups[3].Value
$h = [int]$m.Groups[4].Value
Adb shell input tap ([int]($w * 0.42)) ([int]($h * 0.944)) | Out-Null
Start-Sleep -Milliseconds 450
Adb shell input text "wa%stest%squeued" | Out-Null
Start-Sleep -Milliseconds 550
Assert-Check "输入文字后出现发送按钮" (Has-Desc "发送消息")
Tap-Desc "发送消息"
$null = Wait-Text "等待发送 · 点击重试或移除" 8
Assert-Check "未登录发送失败进入待发而不是伪造已发送" (Has-Text "等待发送 · 点击重试或移除")
Screenshot "120-apk-v050-wa-failed-clear.png"
$nodes = Get-UiNodes
$bubbleCount = @($nodes | Where-Object { $_.text -eq "wa test queued" }).Count
Assert-Check "失败后待发气泡可见且输入框清空" ($bubbleCount -eq 1) "text node count=$bubbleCount"
Tap-Text "wa test queued"
Assert-Text "待发送消息"
Assert-Check "待发对话框有重试/移除/关闭" ((Has-Text "立即重试") -and (Has-Text "移除") -and (Has-Text "关闭"))
$dlgTexts = Get-AllText
Assert-Check "待发对话框显示桥返回的真实 not connected 错误" (@($dlgTexts | Where-Object { $_ -like "尚未发送。尝试 0 次*not connected*" }).Count -eq 1)
Screenshot "119-apk-v050-wa-queued-dialog.png"
Tap-Text "立即重试"
Start-Sleep -Seconds 2
Tap-Text "wa test queued"
$dlg = @(Get-AllText | Where-Object { $_ -like "尚未发送。尝试 1 次*" })
Assert-Check "重试后 attempts 递增到 1 且显示下次自动重试" ($dlg.Count -eq 1) $(if ($dlg.Count) { $dlg[0] } else { "" })
Tap-Text "移除"
Start-Sleep -Milliseconds 500
Assert-Check "移除后待发气泡消失" (-not (Has-Text "等待发送 · 点击重试或移除"))
Press-Back
if (Has-Desc "语音消息") { Press-Back }
Assert-Home

# Crash check for only this app's process.
$crashes = @(Adb logcat -d --pid=$appPid | Select-String "FATAL EXCEPTION")
Assert-Check "当前 App 进程无 FATAL EXCEPTION" ($crashes.Count -eq 0) "pid=$appPid"

Write-Output ""
Write-Output "QA SUMMARY: $script:Pass assertions passed, screenshots in $ScreenshotDir"
