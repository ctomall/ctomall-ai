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
- 发布后 v1.2.0→v1.2.1 真实应用内 OTA、FGS/权限/后台连接/通知验证结果发布后追加。

## 已知限制（计划关注）

- Android 13+ 通知权限若被用户拒绝，FGS 仍可运行但通知不可见；需用户允许通知。
- 进程被强行 force-stop/划掉时 FGS 与桥可能被系统停止（HOME/锁屏后台属本次验证范围）；后续可评估重启自恢复。
- arm64 真机、TalkBack 实际音频、真机性能仍为环境限制；自动旧历史导出仅旧 app 升级、含旧 QA seed；独立第三方客户端。
