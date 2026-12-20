param(
    [string]$Serial = "emulator-5556",
    [string]$Adb = "E:\dev\android-sdk\platform-tools\adb.exe",
    [string]$ScreenshotDir = "",
    [int]$ForwardPort = 18789,
    [switch]$Fresh
)

$ErrorActionPreference = "Stop"
$repo = Split-Path -Parent $PSScriptRoot
if (-not $ScreenshotDir) { $ScreenshotDir = Join-Path $repo "screenshots" }
if (-not (Test-Path $Adb)) { throw "adb not found: $Adb" }
$app = "com.ctomall.ai"
$component = "com.ctomall.ai/com.ctomall.ai.compose.MainActivity"
$uiPath = Join-Path ([IO.Path]::GetTempPath()) "wa-ios-ui.xml"
$script:Pass = 0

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

function Tap-Text([string]$Text, [int]$Seconds = 8) { Tap-Node (Wait-Text $Text $Seconds) }
function Tap-Desc([string]$Desc, [int]$Seconds = 8) { Tap-Node (Wait-Desc $Desc $Seconds) }

function Tap-TextLast([string]$Text, [int]$Seconds = 8) {
    $deadline = (Get-Date).AddSeconds($Seconds)
    do {
        $matches = @(Get-UiNodes | Where-Object { $_.text -eq $Text })
        if ($matches.Count -gt 0) { Tap-Node $matches[$matches.Count - 1]; return }
        Start-Sleep -Milliseconds 350
    } while ((Get-Date) -lt $deadline)
    throw "Timed out waiting for text: $Text"
}

function Tap-Edit([int]$Seconds = 8) {
    $deadline = (Get-Date).AddSeconds($Seconds)
    do {
        $node = Get-UiNodes | Where-Object { $_.class -eq "android.widget.EditText" } | Select-Object -First 1
        if ($node) { Tap-Node $node; return }
        Start-Sleep -Milliseconds 350
    } while ((Get-Date) -lt $deadline)
    throw "Timed out waiting for an EditText"
}

function Assert-Check([string]$Name, [bool]$Ok, [string]$Evidence = "") {
    if (-not $Ok) { throw "ASSERT FAILED: $Name $Evidence" }
    $script:Pass += 1
    $line = "[PASS $script:Pass] $Name" + $(if ($Evidence) { " | $Evidence" } else { "" })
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
        if ((Has-Text "聊天") -and (Has-Desc "更多选项")) { return }
        Start-Sleep -Milliseconds 300
    } while ((Get-Date) -lt $deadline)
    throw "Not on iOS-style chats home"
}

if (-not (Test-Path $ScreenshotDir)) { New-Item -ItemType Directory -Force -Path $ScreenshotDir | Out-Null }
if ($Fresh) {
    Adb shell pm clear $app | Out-Null
    Write-Output "[SETUP] app data cleared on $Serial"
}
Adb shell am force-stop $app | Out-Null
Adb shell am start -n $component | Out-Null
Adb forward "tcp:$ForwardPort" tcp:8788 | Out-Null

# Let the auto-started bridge settle (it may go idle or qr on this emulator),
# then inject the QA-only fixture via the host-side adb forward.
$sessionReady = $false
for ($i = 0; $i -lt 35 -and -not $sessionReady; $i++) {
    try {
        $sessionJson = (Invoke-WebRequest -Uri "http://127.0.0.1:$ForwardPort/api/session" -UseBasicParsing -TimeoutSec 3).Content | ConvertFrom-Json
        if ($sessionJson.session.status -eq "idle" -or $sessionJson.session.status -eq "qr") {
            $sessionReady = $true
            break
        }
    } catch { }
    Start-Sleep -Milliseconds 700
}
if (-not $sessionReady) { throw "Bridge /api/session did not become ready on port $ForwardPort" }
Start-Sleep -Seconds 2
$hasChats = (Has-Text "阿哲")
if (-not $hasChats) {
    $seeded = $false
    for ($i = 0; $i -lt 8 -and -not $seeded; $i++) {
        try {
            $r = Invoke-WebRequest -Uri "http://127.0.0.1:$ForwardPort/api/demo/seed" -Method Post -ContentType "application/json" -Body "{}" -TimeoutSec 4 -UseBasicParsing
            if ($r.StatusCode -eq 200) { $seeded = $true }
        } catch { Start-Sleep -Milliseconds 800 }
    }
    if (-not $seeded) { throw "Could not seed QA bridge via forward $ForwardPort -> 8788" }
    Write-Output "[SETUP] QA seed POST /api/demo/seed -> $($r.Content)"
    $null = Wait-Text "阿哲" 15
    Start-Sleep -Seconds 2
    if (-not (Has-Text "阿哲")) { throw "QA seed disappeared after bridge startup settled" }
}
$appPid = (Adb shell pidof $app).Trim()
Assert-Check "主包进程存在" ($appPid -match "^\d+$") "pid=$appPid"

# 1. Latest iOS Liquid Glass chat-list shell.
$null = Wait-Text "聊天" 12
Assert-Check "顶部居中标题 + 更多/新聊天按钮" ((Has-Desc "更多选项") -and (Has-Desc "新聊天"))
Assert-Check "iOS 状态行：我的状态 / 本机桥" ((Has-Text "我的状态") -and (Has-Text "本机桥"))
Assert-Check "iOS 搜索胶囊" (Has-Text "搜索或向 AI 提问")
Assert-Check "筛选只有 全部 / 未读 两个 chip + 筛选按钮" ((Has-Text "全部") -and (Has-Text "未读") -and (Has-Desc "筛选") -and -not (Has-Text "群组"))
Assert-Check "白色胶囊五栏 Dock：聊天/通话/AI助手/联系人/我" ((Has-Text "聊天") -and (Has-Text "通话") -and (Has-Desc "AI 助手") -and (Has-Text "联系人") -and (Has-Text "我"))
Assert-Check "seed 来源在列表中被明确标注" ((Has-Text "未关联设备 · 以下为桥内测试数据，不是真实 WhatsApp 消息") -and (Has-Text "seed"))
Assert-Check "列表底部端到端加密提示" ((Has-Text "端到端加密") -and (Has-Text "你的个人消息已进行"))
Screenshot "730-apk-v0816-ios-inbox.png"

# 2. Filter sheet with 全部 / 未读 / 群组.
Tap-Desc "筛选"
Assert-Check "筛选动作表有 全部 / 未读 / 群组 / 取消" ((Has-Text "全部") -and (Has-Text "未读") -and (Has-Text "群组") -and (Has-Text "取消"))
Screenshot "731-apk-v0816-ios-filter-sheet.png"
Tap-Text "群组"
Start-Sleep -Milliseconds 450
Assert-Check "群组筛选只剩 设计组" ((Has-Text "设计组") -and -not (Has-Text "阿哲") -and -not (Has-Text "妈妈"))
Tap-Desc "筛选"
Tap-TextLast "全部"
Start-Sleep -Milliseconds 450
Tap-Text "未读"
Start-Sleep -Milliseconds 450
Assert-Check "未读筛选包含 3 个初始会话" ((Has-Text "阿哲") -and (Has-Text "妈妈") -and (Has-Text "设计组"))
Tap-Text "全部"
Start-Sleep -Milliseconds 450

# 3. iOS action sheet from the ellipsis.
Tap-Desc "更多选项"
Assert-Check "更多动作表包含搜索/AI/关联设备/刷新/取消" ((Has-Text "搜索聊天") -and (Has-Text "AI 审阅") -and (Has-Text "关联设备") -and (Has-Text "刷新聊天") -and (Has-Text "取消"))
Screenshot "732-apk-v0816-ios-actionsheet.png"
Tap-Text "搜索聊天"
Assert-Check "搜索页提示" (Has-Text "搜索联系人、会话摘要或 JID")
Screenshot "733a-apk-v0816-ios-search-empty.png"
Tap-Edit
Start-Sleep -Milliseconds 350
Adb shell input text "861" | Out-Null
Start-Sleep -Milliseconds 700
Assert-Check "搜索 861 命中 2 个会话" ((Has-Text "阿哲") -and (Has-Text "妈妈") -and -not (Has-Text "设计组"))
Screenshot "733b-apk-v0816-ios-search-results.png"
Press-Back
Assert-Check "第一次返回只收键盘，搜索仍停留" (Has-Text "阿哲")
Press-Back
Assert-Home

# 4. Thread: Liquid Glass header over wallpaper, round bubbles, seed provenance + new bar.
Tap-Text "阿哲"
$null = Wait-Text "周五的票买好了" 10
Assert-Check "线程原文来自 /api/messages" ((Has-Text "周五的票买好了") -and (Has-Text "几点场？") -and (Has-Text "19:40，万达 6 号厅") -and (Has-Text "行，我提前半小时到"))
Assert-Check "线程状态栏标注 QA seed" ((Has-Text "QA seed · 非真实消息") -and (Has-Text "QA seed 回放 · 不是真实 WhatsApp 消息"))
Assert-Check "iOS 统一输入栏空态有 加号/贴纸/相机/麦克风" ((Has-Desc "更多输入") -and (Has-Desc "贴纸") -and (Has-Desc "相机") -and (Has-Desc "语音消息") -and (Has-Text "输入消息"))
Assert-Check "线程浮层有返回/视频/语音" ((Has-Desc "返回聊天列表") -and (Has-Desc "视频通话") -and (Has-Desc "语音通话"))
Screenshot "734-apk-v0816-ios-thread.png"
Press-Back
Assert-Home
Tap-Text "未读"
Start-Sleep -Milliseconds 450
Assert-Check "打开线程后未读不再包含阿哲" (-not (Has-Text "阿哲"))
Screenshot "735-apk-v0816-ios-unread-filter.png"
Tap-Text "全部"

# 5. Unified glass composer: typing expands field above actions; send failure -> queued bubble.
Tap-Text "阿哲"
Tap-Text "输入消息"
Start-Sleep -Milliseconds 450
Adb shell input text "8619001" | Out-Null
Start-Sleep -Milliseconds 650
Assert-Check "输入后发送按钮替换麦克风" ((Has-Desc "发送消息") -and -not (Has-Desc "语音消息") -and (Has-Desc "更多输入") -and (Has-Desc "贴纸"))
Screenshot "736-apk-v0816-ios-composer-typing.png"
Tap-Desc "发送消息"
$null = Wait-Text "等待发送 · 点击重试或移除" 10
Screenshot "737-apk-v0816-ios-queued.png"
$nodes = Get-UiNodes
$bubbleCount = @($nodes | Where-Object { $_.text -eq "8619001" }).Count
Assert-Check "失败后仅一个待发气泡且输入框清空" ($bubbleCount -eq 1) "text node count=$bubbleCount"
Tap-Text "8619001"
Assert-Check "待发对话框显示桥真实 not connected 错误" ((Has-Text "待发送消息") -and (@((Get-UiNodes | ForEach-Object { $_.text }) | Where-Object { $_ -like "尚未发送。尝试 0 次*not connected*" }).Count -eq 1))
Screenshot "738-apk-v0816-ios-queued-dialog.png"
Tap-Text "立即重试"
Start-Sleep -Seconds 2
Tap-Text "8619001"
$dlg = @(Get-UiNodes | ForEach-Object { $_.text } | Where-Object { $_ -like "尚未发送。尝试 1 次*not connected*" })
Assert-Check "重试后 attempts 递增到 1 并有下次重试时间" ($dlg.Count -eq 1) $(if ($dlg.Count) { $dlg[0] } else { "" })
Tap-Text "移除"
Start-Sleep -Milliseconds 500
Assert-Check "移除后待发气泡消失" (-not (Has-Text "等待发送 · 点击重试或移除"))
Press-Back
if (Has-Desc "语音消息") { Press-Back }
Assert-Home

# 6. iOS tab screens + 我 tab (settings).
Tap-Text "我的状态"
Assert-Check "状态入口：我的状态 + 空状态" ((Has-Text "我的状态") -and (Has-Text "还没有状态更新"))
Screenshot "739-apk-v0816-ios-updates.png"
Press-Back
Assert-Home
Tap-Text "通话"
Assert-Check "通话 tab：空状态诚实" (Has-Text "还没有通话记录")
Screenshot "740-apk-v0816-ios-calls.png"
Tap-Text "联系人"
Assert-Check "联系人 tab：空状态诚实" (Has-Text "还没有同步联系人")
Screenshot "741-apk-v0816-ios-contacts.png"
Tap-Text "我"
Assert-Check "设置 tab：桥 / AI / 诊断 / 版本" ((Has-Text "设置") -and (Has-Text "WhatsApp 本机桥") -and (Has-Text "关联设备") -and (Has-Text "AI 草稿与运行回执") -and (Has-Text "更新、缓存与诊断") -and (Has-Text "0.8.16-compose · code 50"))
Screenshot "742-apk-v0816-ios-settings.png"

# 7. Bridge setup + legacy AI/diagnostics still reachable.
Tap-Text "关联设备"
Assert-Check "关联设备页有真实 native 版本与桥状态" ((Has-Text "关联 WhatsApp 到本机桥") -and (@((Get-UiNodes | ForEach-Object { $_.text }) | Where-Object { $_ -like "native: glassbridge*127.0.0.1:8788" }).Count -eq 1))
Screenshot "743-apk-v0816-ios-bridge-setup.png"
Press-Back
Tap-Text "AI 草稿与运行回执"
Assert-Check "AI 审阅仍可达" (Has-Text "你点头，才算数。")
Screenshot "744-apk-v0816-ios-ai-review.png"
Press-Back
Tap-Text "更新、缓存与诊断"
Assert-Check "在线升级页可达" ((Has-Text "在线升级") -and (Has-Text "GitHub 在线升级") -and (Has-Text "当前 0.8.16-compose · code 50"))
Screenshot "745-apk-v0816-ios-update.png"
Tap-Text "旧版诊断"
Assert-Check "旧版诊断仍可达" ((Has-Text "信任，要看得见。") -and (Has-Text "com.ctomall.ai · 0.8.16 · code 50"))
Screenshot "746-apk-v0816-ios-diagnostics.png"
Press-Back
Press-Back
Tap-Desc "AI 助手"
Assert-Check "Dock 中央 AI 助手打开 AI 审阅" ((Has-Text "AI 审阅") -and (Has-Text "你点头，才算数。"))
Screenshot "747-apk-v0816-ios-ai-dock.png"
Press-Back
Tap-Text "聊天"
Assert-Home
Tap-Desc "新聊天"
Assert-Text "最近聊天"
Screenshot "748-apk-v0816-ios-new-chat.png"
Press-Back
Assert-Home

# 8. Crash check for this app's process only.
$crashes = @(Adb logcat -d --pid=$appPid | Select-String "FATAL EXCEPTION")
Assert-Check "当前 App 进程无 FATAL EXCEPTION" ($crashes.Count -eq 0) "pid=$appPid"

Write-Output ""
Write-Output "QA SUMMARY: $script:Pass assertions passed, screenshots in $ScreenshotDir"
