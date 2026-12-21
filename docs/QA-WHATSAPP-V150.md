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

## 验证（发布后追加）

- 待测：5554 v1.4.0→v1.5.0 真实 OTA；`am start --es com.ctomall.waweb.OPEN_CHAT <chatId>` 直达 QA 会话；`--ez OPEN_UPDATES true` 打开更新面板并自动检查；mock auto update（1.4.1-mock/code67）→ 通知出现 + 横幅出现 → 点击更新通知打开更新面板且显示“发现新版本 1.4.1-mock / 下载并安装” → 清理 mock 后默认源 Latest、横幅消失；FGS/密文/cache 回归。

## 已知限制

- 通知深链聊天 ID 来自真实 cache；未知/已删除会话会丢弃深链（不报错）；通知权限被拒则无法从通知进入；无 BOOT/WorkManager 定时唤醒；更新面板自动检查失败只显示原 result（无特殊提示，可手动重试）；QR terminal 重置仍需用户真机验证；旧 seed/协议 DB/ring log 未加密；媒体仅占位；环境项 arm64/TalkBack 音频/真机性能未验。
