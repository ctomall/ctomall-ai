# Ctomall AI v1.4.0-compose QA（不出二维码修复：失效会话重置 + 自动检查更新）

- 包：`com.ctomall.ai` · code **66** · `1.4.0-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.4.0-compose.apk` · **69,440,126 bytes** · SHA-256 `475dcc30925c5a54add80d873de566be2a8cc546e4eebde1880d3739b3bba815`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.3.2-compose（code65）。
- 来源：用户反馈“不出二维码，增加自动检查更新功能”。

## A. “不出二维码”修复：失效会话真正重置为 fresh pairing

- 背景：用户真机截图显示 server verdict `session halted by server verdict — re-link or update client`。v1.2.2 的 `requestQr` 只重新 `initClient` 并用本地仍保存的失效凭据 `connectClient`；若服务端已终止该会话，旧 `wa_rust.db` 凭据会被再次拒绝（LoggedOut/terminal），界面仍停在“正在准备二维码…”，**不会生成 QR**。
- v1.4.0 的 `requestQr()` terminal 分支（`isTerminalBridgeConnectError` 命中 `session halted / runner exited / not initialized`）：
  1. `linked=false; selfJid=null`；先 `emit` 错误走原路径；
  2. `runCatching { Whatsbridge.logoutClient() }`（best-effort deregister + client.logout → shutdown）；
  3. `runCatching { Whatsbridge.shutdownClient() }`（清 runtime/client/shared_db，复位状态）；
  4. 仅删除本地失效协议凭据：`wa_rust.db`、`wa_rust.db-wal`、`wa_rust.db-shm`、`android_companion_mode.json`；
  5. 用 `writeCompanionConfig(dir)` 重建 fresh companion profile（不复制旧 `wa_mobile.db`，避免把旧失效会话迁移回来）；
  6. `Whatsbridge.initClient(dir, callback)` → `Whatsbridge.connectClient()`，由原生桥走全新未登录会话→生成新 QR。
- **保留**：`ctomall_cache_v1.json`、`ctomall_seed_v1.json`、`ctomall_server_ids_v1.json`、`bridge_events_ring.log`（本地消息历史与映射不清除；只清失效的协议配对会话）。
- 限制/未验：需要在用户那台报错真机（或能复现 terminal 状态的环境）上实测“重启/点刷新二维码后出 QR 并重新扫码”。本机 5554 一直是已登录且 CONNECTED，未复现 terminal 状态；该路径主要由源码逻辑/构建验证。若服务端原因为 `ClientOutdated code=405`，重置会话后仍可能被拒，需要升级 `android_companion_mode.json.appVersion`（当前 2.26.48.5）/桥（未取得用户 logcat，未盲改）。若为 TemporaryBan，需等封禁期结束。

## B. 自动检查更新

- 新增 `AutoUpdateScheduler`（`com.ctomall.waweb`）：
  - 触发：`BridgeKeepAliveService.onCreate()`（FGS 启动）与 `MainActivity.onCreate()`（打开应用）都调用 `maybeCheck(this)`；内部 `Dispatchers.IO` 异步执行。
  - 节流：SharedPreferences `ctomall_auto_update.lastCheckAt`，默认 **6 小时**（`shouldAutoCheck(now,last,interval)` 纯函数；首次 last<=0 或达到间隔才检查；时钟回拨不循环检查）。
  - 检查：`PreviewUpdater.check(app, PreviewOtaConfig.manifestUrl(app))`（沿用 `?cb=<timestamp>` cache-bust；默认 GitHub latest update.json；如设置了 manifest 覆盖则用覆盖 URL）。
  - 结果：
    - `Available` → 存 `availableVersionName/availableVersionCode`，调用 `BridgeNotifier.notifyUpdateAvailable(app, versionName)` 发通知（**不依赖 App 前后台**；有通知权限即可见）。
    - `Latest` → 清除存储的 available 信息，不发通知。
    - `Failed` → 仅日志，不打扰。
  - 手动 `检查更新 → 下载并安装` 流程不变；自动检查只负责发现/提醒，不自动下载安装。
- 新通知渠道 **`app_updates`**（应用更新，IMPORTANCE_DEFAULT）；通知 id 9001，标题 `Ctomall AI 更新`，正文 `发现新版本 <versionName>，点击检查更新`，点击 PendingIntent 回 MainActivity；`VISIBILITY_PRIVATE` + 通用 publicVersion“有新版本可用”。
- 单测 `AutoUpdatePolicyTest` 3 项（首次必查、6h 内节流/到点检查、时钟回拨不循环）→ 总单测 **25/25**。
- 限制：Android 13+ 若通知权限被拒，自动检查仍执行并保存状态但通知不可见；无系统 BOOT_COMPLETED/WorkManager，进程被完全杀掉后不会定时唤醒（仅在 FGS/打开 App 时检查）；未单独提供开关 UI（6h 节流）。

## 验证

- release 构建成功；`:waweb:testDebugUnitTest` **25/25**（新增 AutoUpdatePolicyTest 3；原有 22）；aapt2 确认 code66 / 1.4.0-compose。
- **5554 v1.3.2→v1.4.0 真实应用内 OTA 通过**：v1.3.2 含 cb，首次检查即发现 `1.4.0-compose`（iterations=0）→ 下载/校验 → 安装器 Update → **code66**。截图 `screenshots/v140-updater-available-real.png`。
- **默认 GitHub 源自动检查**（安装后启动）：`12:14:48` mapping loaded=1、cache loaded 10 chats/57、`12:14:49 AutoUpdate: auto check result=Latest`、`12:14:52 CONNECTED deviceSlot=35`；FGS `isForeground=true foregroundId=41`；prefs `ctomall_auto_update.xml` 仅 `lastCheckAt=1797826486641`；无 app_updates 通知（仅 keepalive id41）；两文件 `CTENC1:dAkJysg…`/`CTENC1:fRmsmtl…` 密文保持。
- **mock 自动更新通知实测（code67 / 1.4.1-mock）**：本地 Node HTTP server 127.0.0.1:8765 + `adb reverse`；强停 5554 后写入 `compose_preview_ota` override（manifestUrl→mock）并清 `ctomall_auto_update.xml`；启动 App 16s 内：`AutoUpdate: auto check result=Available`；prefs 写入 `availableVersionName=1.4.1-mock`、`availableVersionCode=67`、`lastCheckAt=1797826527157`；`dumpsys notification --noredact` 出现 **NotificationRecord id=9001 channel=app_updates importance=3**，`android.title=Ctomall AI 更新`、`android.text=发现新版本 1.4.1-mock，点击检查更新`，contentIntent 存在；渠道 `app_updates`（应用更新 DEFAULT）已创建。点击通知 → `mCurrentFocus=...com.ctomall.waweb.MainActivity`，通知自动消失（仅余 keepalive id41）。
- **清理与回默认源**：删除 `compose_preview_ota.xml`/`ctomall_auto_update.xml`、移除 adb reverse、取消 mock server；重启 App 后 `AutoUpdate: auto check result=Latest`，prefs 仅 `lastCheckAt=1797826560403`；cache 10 chats/57、mapping=1、CONNECTED、FGS 正常，版本 `1.4.0-compose`。最终 app 在后台/FGS 运行。
- **QR 重置**：未在 5554 上复现 terminal 状态（5554 始终已登录 CONNECTED），未实测“点刷新后出 QR”；该路径由源码逻辑/构建/25 项单测背书，**需在用户报错真机上验证**。
- 通知权重/渠道、点击回 App、Latest 清除/无通知、Available 存储/通知、6h 节流逻辑均已实测；无遗留 mock override/reverse。

## 已知限制（沿用 v1.3.x）

- 旧 seed/协议 DB/ring log 未加密；媒体仅占位未下载/播放真实媒体；通知权限拒绝/force-stop 恢复未验；arm64 真机、TalkBack 实际音频、真机性能环境限制；独立第三方客户端，非 WhatsApp 官方产品。
