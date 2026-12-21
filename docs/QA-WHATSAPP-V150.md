# Ctomall AI v1.5.0-compose QA（通知直达会话 + 自动更新 App 内闭环）

- 包：`com.ctomall.ai` · code **67** · `1.5.0-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.5.0-compose.apk` · **69,440,126 bytes** · SHA-256 `d5029eb98bb2cf06ad37cad23143e0997ef8060b328c80bc547b65a43ae40dc6`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.4.0-compose（code66）。

## 本版改动（日常使用闭环）

### A. 通知点击直达会话
- `BridgeNotifier.contentIntent(...)` 支持 `chatId` / `openUpdates`；incoming 通知（id 按 msg hash）与 read_receipts 通知（id 按 chat hash）的 PendingIntent 现在带 `AppIntents.EXTRA_OPEN_CHAT = chatId`（MainActivity, SINGLE_TOP|CLEAR_TOP, UPDATE_CURRENT|IMMUTABLE）；keepalive 常驻通知仍回主页。
- 新增 `AppIntents`（`com.ctomall.waweb`）：`EXTRA_OPEN_CHAT="com.ctomall.waweb.OPEN_CHAT"`、`EXTRA_OPEN_UPDATES="com.ctomall.waweb.OPEN_UPDATES"`，`MutableStateFlow<String?> openChat` / `MutableStateFlow<Boolean> openUpdates`，`handle(intent)` 解析并 removeExtra（一次性），`consumeChat/consumeUpdates` 清除。
- `MainActivity`：`onCreate` 与 `onNewIntent`（`setIntent(intent)` 后）都 `AppIntents.handle(intent)`（singleTop）。
- `WaWebApp`：`LaunchedEffect(pendingChatId, isLinked, chats, archivedChats)`；已登录且目标会话在 chats/archivedChats 中 → `store.openChat(target)` + `consumeChat`；chats 已加载但找不到（已删除/旧通知）→ 清除深链，不永久挂起；未登录/未加载 → 等状态就绪后再处理。

### B. 自动更新 App 内闭环
- `AutoUpdateScheduler` 新增 `availableVersion: StateFlow<String?>`；`maybeCheck` 开始即 `refreshAvailable(app)` 从 `ctomall_auto_update` prefs 恢复 `availableVersionName`；Available 时更新 StateFlow、Latest 时清空。
- `WaWebApp` 收集 `availableVersion` 传给 `HomeSurface`；`ChatListPane` 新增可选 `updateAvailableVersion` + `onOpenUpdates`，在搜索框下方显示 **`UpdateAvailableBanner`**：“发现新版本 X · 查看更新”（复用 demoBanner 配色/箭头，role=Button；demo 模式不显示）。
- 点击横幅或点击更新通知（`OPEN_UPDATES=true`）→ `HomeSurface` 打开 `RealAccountSheet`，`updateCheckToken += 1`，`onOpenUpdatesHandled()` 清除请求；`RealAccountSheet` 新增 `autoCheckToken`，`LaunchedEffect(autoCheckToken)` 自动 `PreviewUpdater.check(...)`，显示“发现新版本 X / 下载并安装 X”，仍需用户确认安装（不静默安装）。
- 手动“检查更新”按钮不变；自动检查节流 6h 不变。更新通知仍为 `app_updates` id9001、标题/正文/私密可见性不变，只是点击从“回首页”升级为“直达更新面板”。

### 测试
- 未新增纯函数（UI/Intent wiring 由实机/模拟器验证）；单测仍 **25/25**（OtaUrlTest 3 + BridgeRecoveryTest 2 + LocalSecretCodecTest 4 + MediaPlaceholderTest 4 + ReceiptRulesTest 4 + WebClientStoreTest 5 + AutoUpdatePolicyTest 3）。
- release 构建成功；aapt2 确认 code67 / 1.5.0-compose。

## 验证

- **5554 v1.4.0→v1.5.0 真实应用内 OTA 通过**：v1.4.0 含 cb，首次检查即发现 `1.5.0-compose`（iterations=0）→ 安装器 Update → **code67**；`server id map loaded mappings=1`、`cache loaded 10 chats/57`、CONNECTED、FGS `isForeground=true foregroundId=41`。截图 `screenshots/v150-updater-available-real.png`。
- **通知深链 `OPEN_CHAT` 实测**：`am start -n com.ctomall.ai/com.ctomall.waweb.MainActivity --es com.ctomall.waweb.OPEN_CHAT 120363432714286222@g.us`（与通知 PendingIntent 相同 extras）→ 直接把当前 top 实例带到前台并打开 QA 群会话；UI 文本 `Ctomall | Group chat | … | Phase 0 real group message test… | 测试 | 安排`。截图 `screenshots/v150-deeplink-chat.png`（仅 QA 测试群；不是从真实入站通知点击，而是等价 Intent extras）。
- **`OPEN_UPDATES` 更新面板实测**：`--ez com.ctomall.waweb.OPEN_UPDATES true` → 打开 RealAccountSheet 并自动检查默认 GitHub 源：`Ctomall AI | v1.5.0-compose | … | 检查更新 | 已是最新版本（当前 1.5.0-compose） | 关闭`。截图 `screenshots/v150-update-panel-latest.png`。
- **mock 自动更新端到端（code68 / 1.5.1-mock；本地 Node HTTP + adb reverse + override + 清 auto prefs）**：
  - 启动 16s 内 `AutoUpdate: auto check result=Available`；prefs `availableVersionName=1.5.1-mock`、`availableVersionCode=68`、`lastCheckAt=1797827770467`；NotificationRecord id9001 channel app_updates；**App 内横幅真实显示**：`发现新版本 1.5.1-mock · 查看更新`（bounds [144,498][1053,550]）。
  - 点击横幅 → 更新面板自动检查并显示：`v1.5.0-compose | 检查更新 | 发现新版本 1.5.1-mock | Auto-update mock only (no real release) - v1.5.0 UI test. | 下载并安装 1.5.1-mock`。截图 `screenshots/v150-update-panel-mock.png`（含背景会话列表，未提交公开仓库）。
  - 关闭面板 → 展开通知栏点击更新通知（文本 `发现新版本 1.5.1-mock，点击检查更新`）→ `mCurrentFocus=MainActivity`，面板自动显示 `发现新版本 1.5.1-mock … 下载并安装 1.5.1-mock`；通知 AUTO_CANCEL 消失（仅余 keepalive id41）。截图 `screenshots/v150-update-panel-from-notification.png`（同上，未提交）。
- **清理与默认源回归**：删除 `compose_preview_ota.xml`/`ctomall_auto_update.xml`、移除 adb reverse、关闭 mock server；强停重启后 `AutoUpdate: auto check result=Latest`、prefs 仅 `lastCheckAt=1797827847370`、**横幅消失**、无更新通知（仅 keepalive）、无 adb reverse；cache 10 chats/57、mapping=1、CONNECTED、FGS、两文件 `CTENC1:dAkJysg…`/`CTENC1:fRmsmtl…` 密文保持；app 回 HOME/FGS。
- 结论：通知/Intent 深链、App 内更新横幅、点击横幅/更新通知→更新面板自动检查→下载并安装入口、Latest 无横幅/无通知清理路径均实测通过。未真实执行 mock APK 下载/安装（避免安装假版本；下载/安装沿用 v1.2.0+ 已实测的 PreviewUpdater 路径）。

## 已知限制

- 通知深链聊天 ID 来自真实 cache；未知/已删除会话会丢弃深链（不报错）；通知权限被拒则无法从通知进入；无 BOOT/WorkManager 定时唤醒；更新面板自动检查失败只显示原 result（无特殊提示，可手动重试）；QR terminal 重置仍需用户真机验证；旧 seed/协议 DB/ring log 未加密；媒体仅占位；环境项 arm64/TalkBack 音频/真机性能未验。
