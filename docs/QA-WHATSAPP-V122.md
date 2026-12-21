# Ctomall AI v1.2.2-compose QA（媒体占位 MVP + server-verdict 恢复）

- 包：`com.ctomall.ai` · code **62** · `1.2.2-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.2.2-compose.apk` · **69,423,738 bytes** · SHA-256 `19e5226a10e30ac22fa6d9fc2e6a1b03e4c39ea2cbaf35fbc735cf9885ba806d`
- 签名：与 v1.2.1/v1.2.0/…/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.2.1-compose（code61）。

## 本版改动

### A. 媒体消息 MVP（最小可用：占位显示）
- 新增 `MediaPlaceholder.kt`：`mediaPlaceholderFor(msgType, fileName, durationSec)`：
  - IMAGE/GIF → `📷 图片[ · 文件名]`；VIDEO → `🎥 视频[ · 文件名]`
  - PTT/AUDIO → `🎤 语音[ · Ns]`；STICKER → `📌 贴纸`；DOCUMENT → `📄 文件[ · 文件名]`
  - UNKNOWN / TEXT / 其他 → null
- `onMessage`：空 body 不再一律 skip；`text = body.ifBlank { mediaPlaceholderFor(msgType,fileName,durationSec) ?: "" }`。媒体消息以占位文本作为 WebMessage 正常映射（fromMe/会话/发送人/时间/送达状态），可进入 cache/UI 与后台通知；UNKNOWN 协议 stub、空 TEXT 仍 skip（`empty_body` 不丢用户正文的结论保持）。
- 限制：占位显示不下载/不渲染实际图片/语音内容，不支持点击查看或发送媒体；有 caption 的媒体仍显示 caption。
- 单测 `MediaPlaceholderTest` 4 项。

### B. server-verdict / terminal_stop 恢复（用户截图问题）
- 背景：用户另一台真机截图 11:24 显示 Link 页 `正在准备二维码…` + 红字 `session halted by server verdict — re-link or update client`。源码 `client.rs`：`terminal_stop=true` 时 `connect_client()` 返回该错误；`terminal_stop` 由 `LoggedOut / TemporaryBan / ClientOutdated(code405) / 不可重连 ConnectFailure` 设置，仅 `initClient` 重置。此前“刷新二维码”只再次 `connectClient()`，会一直返回同一错误。
- 新增 `BridgeRecovery.kt`：`isTerminalBridgeConnectError(message)` 识别 `session halted / runner exited / not initialized`（大小写不敏感）。
- `requestQr()`：首次 `connectClient()` 失败；若为 terminal 错误则重新 `Whatsbridge.initClient(filesDir, 同 callback)`（重置 terminal_stop/runner_alive）再 `connectClient()`，生成新的 QR；非 terminal（如 rate limited/network）保持仅显示错误。
- `onNativeEvent CONNECTION_STATE` 新增 `TEMPORARY_BAN`、`CLIENT_OUTDATED` 处理：linked=false + ConnectionState.Error（error 标记 temporary-ban/client-outdated），便于 UI/诊断区分。
- 单测 `BridgeRecoveryTest` 2 项（覆盖 server verdict/runner exited/not initialized 与 rate limited/network/空串）。
- 仍未做/需证据：若服务端判定 `ClientOutdated code=405`，单纯重初始化可能仍被拒，需要更新 `android_companion_mode.json` 的 appVersion（当前硬编码 [2,26,48,5]）或升级 MIT 桥；用户设备日志未知，未盲改版本号。用户真机错误未被本机 5554 复现（5554 一直 CONNECTED）；修复以待用户真机重试/日志确认。

## 验证

- release 构建成功；`:waweb:testDebugUnitTest` **18/18**（OtaUrlTest 3 + BridgeRecoveryTest 2 + MediaPlaceholderTest 4 + ReceiptRulesTest 4 + WebClientStoreTest 5）；aapt2 确认 code62 / 1.2.2-compose。
- **5554 v1.2.1（含 cb）→ v1.2.2 真实应用内 OTA 通过**：发布后第一次检查更新即发现 `1.2.2-compose`（iterations=0）→ 下载/校验 → 安装器 Update → Open → `versionName=1.2.2-compose`（code62）。安装后：`POST_NOTIFICATIONS: granted=true`；`BridgeKeepAliveService isForeground=true foregroundId=41`；`server id map loaded mappings=1` → `cache loaded … chats=10 messages=55`；`CONNECTED loggedIn=true deviceSlot=35`。账号面板（More options）显示 `Ctomall AI | v1.2.2-compose | 真实协议桥：MIT whatsbridge_rs（whatsapp-rust）· x86_64 + arm64 | 检查更新 | 关闭`。截图 `screenshots/v122-updater-available-real.png`、`screenshots/v122-account-after-ota.png`（只含版本/许可，无真实联系人内容）。
- 真实媒体消息在 5554 尚未再次到达；本版占位逻辑由单测覆盖；后续真实 IMAGE/PTT 到达时检查 UI 占位与后台通知。5554 当前真实 cache 10 chats/55 msgs（真实账号数据不公开）。

## 已知限制

- 媒体仅占位文本，不下载/渲染/播放真实媒体；不支持发送附件。
- 用户真机 server verdict 根因未取到日志；本机未复现；重初始化恢复需在用户设备验证；ClientOutdated 405 可能需要 appVersion/桥升级。
- 5554 当前已有真实账号数据在 cache（10 chats/55 msgs，不公开内容）；通知栏截图含真实联系人内容未提交。
- arm64 真机、TalkBack 实际音频、真机性能环境限制；独立第三方客户端。
