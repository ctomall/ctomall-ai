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
- 待测：5554 v1.3.2→v1.4.0 真实应用内 OTA；默认 GitHub 源自动检查（最新应 Latest）；mock manifest（code67 / 1.4.1-mock）下自动检查→`app_updates` 通知（清 auto_update prefs 触发；测后恢复默认源）；密文 cache/映射/10 chats/FGS 回归。

## 已知限制（沿用 v1.3.x）

- 旧 seed/协议 DB/ring log 未加密；媒体仅占位未下载/播放真实媒体；通知权限拒绝/force-stop 恢复未验；arm64 真机、TalkBack 实际音频、真机性能环境限制；独立第三方客户端，非 WhatsApp 官方产品。
