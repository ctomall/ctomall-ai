# Ctomall AI v1.2.1-compose QA（后台保活 + 入站/READ 通知）

- 包：`com.ctomall.ai` · code **61** · `1.2.1-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.2.1-compose.apk` · **69,423,738 bytes** · SHA-256 `504d0e30af10230efb3e81c9f5861ede7307b790ee8aa6f878ab00506a6b77e4`
- 签名：与 v1.2.0/v1.1.3/…/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.2.0-compose（code60）。

## 本版改动

- 新增 `BridgeKeepAliveService`（主进程前台服务，`foregroundServiceType=dataSync`，`START_STICKY`，常驻低重要通知 `Ctomall AI · 正在保持 WhatsApp 连接`，点击回 MainActivity）；`WuppWhatsAppBridge.start()` 启动它，保持进程/真实桥在后台存活。
- 新增 `BridgeNotifier` + `AppVisibility`：
  - `AppVisibility.isForeground` 由 MainActivity `onResume/onPause` 跟踪。
  - 通知渠道：`bridge_keepalive`（LOW）、`incoming_messages`（HIGH）、`read_receipts`（DEFAULT + setSilent）。
  - **live 入站文本**：`onMessage(allowNotify=true)` 新增入站（!fromMe、非 history 批）在后台时发 HIGH 通知（标题=会话名，正文=sender: text，BigTextStyle，点击回 MainActivity）；`onHistoryBatch` 调用 `onMessage(allowNotify=false)`，避免历史同步刷屏。
  - **真实 READ**：`onReceipt` 中只有实际状态变更到 `MessageStatus.Read` 的会话，且 App 不可见时，发静默通知 `对方已读你在「会话名」发送的消息`；`READ_SELF/peer_msg/SENDER/DELIVERED` 不发已读通知。
  - Manifest 增 `POST_NOTIFICATIONS`、注册 `.BridgeKeepAliveService`、MainActivity `launchMode=singleTop`；MainActivity onCreate 在 Android 13+ 未授权时 `requestPermissions(POST_NOTIFICATIONS)`。
- `versionCode 61 / versionName 1.2.1-compose`；其余保持 v1.2.0（cache-bust、映射等）。

## 验证

- release 构建成功；`:waweb:testDebugUnitTest` **12/12**；`aapt2` 确认 code61 / 1.2.1-compose，含 `POST_NOTIFICATIONS`/`FOREGROUND_SERVICE`/`FOREGROUND_SERVICE_DATA_SYNC` 权限。
- 发布后验证（5554，真实应用内 OTA + 真实消息事件）如下。

## 发布后实测（5554）

### v1.2.0 code60 → v1.2.1 code61 真实应用内 OTA

- 5554 当时为 v1.2.0（含 cache-bust 修复）。发布 v1.2.1 后**第一次**点检查更新即发现 `1.2.1-compose`（iterations=0；对比此前 v1.1.3 旧二进制首次仍命中 CDN 旧缓存）→ 下载/校验 → 安装器 `Update` → `App installed / Open` → 打开后出现 Android 13 通知权限弹窗，点 **Allow** → `android.permission.POST_NOTIFICATIONS: granted=true`。
- 启动后：`versionName=1.2.1-compose`、`server id map loaded mappings=1`、`cache loaded … chats=6 messages=49`、`CONNECTED loggedIn=true deviceSlot=35`。截图 `screenshots/v121-updater-available-real.png`、`screenshots/v121-ota-after-upgrade.png`。

### FGS / 通知渠道

- `dumpsys activity services com.ctomall.ai`：`ServiceRecord … BridgeKeepAliveService`，`isForeground=true foregroundId=41 types=0x00000001`，`foregroundNoti=Notification(channel=bridge_keepalive …)`；`dumpsys notification --noredact` 含 app NotificationRecord id=41 channel=bridge_keepalive importance=2，正文 `正在保持 WhatsApp 连接`。
- 权限 `POST_NOTIFICATIONS: granted=true`；渠道 `bridge_keepalive`（连接保活 LOW）、`incoming_messages`（新消息通知 HIGH）、`read_receipts`（已读回执通知 DEFAULT）均已创建。

### 后台保活 + 真实入站/READ 通知

- 按 HOME 将 app 退后台；8s 后与轮询期间 `BridgeKeepAliveService isForeground=true`，app 进程存活，bridge 保持 CONNECTED（无断开日志）。
- 后台等待期间（约 150s 后）真实事件到达：cache 49→55 条、chats 6→10（多条真实入站文本）；`dumpsys notification --noredact` 的 app NotificationRecord：
  - **incoming_messages** ×2（另 1 条 aggregate；importance=4/HIGH，BigTextStyle，title=会话名，text=sender: text；contentIntent 存在）
  - **read_receipts** ×1（importance=3/DEFAULT，flags 含 SILENT/AUTO_CANCEL，title `Ctomall AI`，text `对方已读你在「…」发送的消息`）
  - **bridge_keepalive** 持续记录（ONGOING/FOREGROUND_SERVICE）
- 点击 `read_receipts` 通知：`mCurrentFocus=Window{… com.ctomall.ai/com.ctomall.waweb.MainActivity}`（打开到首页）；随后再按 HOME，`isForeground=true` 仍保持。
- 结论：**App 退后台时 FGS 保持连接、真实对方入站文本触发 HIGH 通知、真实对方 READ 触发静默通知、点击通知回 MainActivity 均已实测通过**。
- 隐私：上述真实事件来自真实账号，通知栏截图 `screenshots/v121-background-notify.png` 与原始 cache/日志包含真实联系人信息，**不提交仓库**；仅记录聚合数量/通知渠道/模板/通用文案。

### 当前限制 / 未验

- 未验证用户拒绝通知权限的分支（FGS 仍可运行但通知不可见）；未验证 force-stop/划掉应用后的自动恢复（HOME 后台已验证，FGS START_STICKY；划掉时系统可能停止服务/进程）。
- 5554 现 cache 10 chats / 55 msgs（包含后台到达的真实联系人与消息，未公开内容）；仍 v1.2.1、FGS 运行。
- arm64 真机、TalkBack 实际音频、真机性能仍为环境限制；自动旧历史导出仅旧 app 升级、含旧 QA seed；少量 demo 仅 proto；独立第三方客户端。

## 已知限制（计划关注）

- Android 13+ 通知权限若被用户拒绝，FGS 仍可运行但通知不可见；需用户允许通知。
- 进程被强行 force-stop/划掉时 FGS 与桥可能被系统停止（HOME/锁屏后台属本次验证范围）；后续可评估重启自恢复。
- arm64 真机、TalkBack 实际音频、真机性能仍为环境限制；自动旧历史导出仅旧 app 升级、含旧 QA seed；独立第三方客户端。
