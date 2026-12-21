# Ctomall AI v1.0.2-compose QA（真实模式 UI 清理 + 在线更新入口 + 事件环形日志）

- 包：`com.ctomall.ai` · code **54** · `1.0.2-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.0.2-compose.apk` · **69,423,654 bytes** · SHA-256 `bc96aceebccc470ffdd6a417655ba5566d8c66c692e3b861efd2e5b2d87b6790`
- 签名：与 v1.0.1/v1.0.0/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.0.1-compose（code53）；本版尚未验证的入站/READ 仍不声称完成。

## 本版改动

- **真实模式 UI 清理**：`showDemoControls` 在 `state.isDemoTransport` 才打开 `DemoControlsSheet`；真实模式改为 `RealAccountSheet`（`Ctomall AI`、版本 chip `v1.0.2-compose`、MIT `whatsbridge_rs` 桥信息、`检查更新`、`关闭`、MIT 许可文案）。真实模式不再出现 “Demo controls / Simulate an incoming message / Demo session closed”。
- **内置在线更新入口**（从旧 app 移植 `PreviewUpdater`/`PreviewApkProvider` 到 `com.ctomall.ai.compose`）：
  - `PreviewOtaConfig.manifestUrl(context)` = GitHub latest `update.json`（HTTPS 重定向、清单字段/大小/SHA-256 校验）
  - `PreviewUpdater.check` → `Available` 时显示新版本 + notes → `download` 到 app-private `filesDir/ota` 并校验 → `canInstall`/`openInstallPermission`/`install`（`content://${applicationId}.apk` provider、`REQUEST_INSTALL_PACKAGES`）
  - 真实模式与 demo 模式共用 `RealAccountSheet`/`DemoControlsSheet` 分支，不破坏 proto QA 构建。
- **bridge-stability 诊断**：新增 `WuppWhatsAppBridge.appendBridgeRing()`，把 `MESSAGE_UPSERT`/`RECEIPT` 摘要（id/chat/fromMe/bodyLen/msgType/status/keys/type/ids）追加到 app-private `filesDir/bridge_events_ring.log`（>256KB 删除重建；不写正文全文），供下次自然入站时抓取被跳过的原因。
- `BridgeProbeActivity` 增加 `olderChatJid/olderMsgId/olderFromMe/olderTimestampMs/olderCount` 诊断 extras（`requestOlderMessages`），v1.0.2 仅是诊断入口。
- 版本：`versionCode 54 / versionName 1.0.2-compose`；`-Pproto=true` 仍保留 `com.ctomall.waweb` 0.1.0-webproto。

## 实测

- `:waweb:testDebugUnitTest`：**5/5**；`:waweb:assembleRelease` 成功。
- 5554（已装 v1.0.1 code53 → 同签名安装 code54，保留数据/seed/cache）：启动后 `cache loaded from=ctomall_cache_v1.json chats=6 messages=44`，native `CONNECTED`，UI 正常 6 会话。
- 5554 点首页“More options”：弹窗内容 `Ctomall AI | v1.0.2-compose | 真实协议桥：MIT whatsbridge_rs（whatsapp-rust）· x86_64 + arm64 | 检查更新 | 关闭 | Real bridge powered by MIT-licensed whatsbridge_rs (whatsapp-rust).`；**无 Demo controls**。截图 `screenshots/v102-account-update-sheet.png`。
- 点“检查更新”：网络读取 GitHub latest `update.json`（当时 latest v1.0.1 code53，当前 dev code54 > 53）→ 显示 `已是最新版本（当前 1.0.2-compose）`；无崩溃/FATAL。
- `bridge_events_ring.log` 在无新 MESSAGE_UPSERT/RECEIPT 的窗口尚未生成（预期；有事件即写）。
- v1.0.1 的自动旧历史导出逻辑保留（v1.0.2 只增加上述功能；5554 已具 seed/cache 不再触发）。

## 尚未验证 / 已知限制

- **新更新器的 Available→下载→校验→安装器完整分支未实测**：需更新版本发布后才能对旧安装点触发；本轮只验证“检查更新→已是最新”。旧 app 的 PreviewUpdater 下载/安装路径此前测试过，但 waweb 接入后仍需在 v1.0.3 发布时实测。
- 真实对方新入站文本、READ 仍未验证；`bridge_events_ring.log` 已准备，等待真实入站抓取；之前 15 条 MESSAGE_UPSERT 跳过原因仍未取到。
- 新用户真实 QR 扫码配对实际扫码未完成；本轮未重跑 fresh QR（路径同 v1.0.1）。
- 自动旧历史导出仅从含 glass.db+旧 Keystore 的旧 app 升级有效；包含旧 QA seed；helper 失败 marker 不重试。
- 少量 demo 文案/控件仍存在于 proto 构建/字符串资源，但真实模式已不可达；arm64 未真机运行；未重跑旧 iOS 风格 QA/矩阵/性能/TalkBack；独立第三方客户端。
- v1.0.0/v1.0.1 无内置更新页；本版起有 `检查更新`。旧 v0.8.17 的 OTA 页可升级 latest（v1.0.2 发布后补测）。

## 发布后 OTA 实测（5564，2026-12-21）

- GitHub latest：`v1.0.2-compose`（code54，69,423,654 bytes，SHA `bc96aceebccc470ffdd6a417655ba5566d8c66c692e3b861efd2e5b2d87b6790`）；线上 update.json 已核对一致。
- 隔离 5564（glassx-smoke，fresh）安装官方 `CtomallAI-v0.8.17-compose.apk` → 旧 OTA 页 `发现新版本 1.0.2-compose / 当前 0.8.17-compose · code 51` → 一键升级 → 系统安装器 Update → 安装 code54 → Open。
- 新 app `Ctomall AI` 真实 QR 关联页（`Scan this QR code with WhatsApp → Linked devices`），日志 `ENGINE_READY`、`QR len=250`；无旧真实数据故为 fresh QR（预期）。截图 `screenshots/v102-ota-after-upgrade.png`。
- 5554 已装 code54 同版本开发/最终包（保留数据，cache 6/44、CONNECTED）；检查更新→已是最新已验。新更新器的可用版本下载/安装分支需用 mock manifest 或下一版本实测。

## 更新器 Available → 下载 → 校验 → 系统安装器实测（5554，mock manifest）

- 本机 mock 服务 `http://127.0.0.1:8799` 提供 `update.json`（versionCode **55**，versionName `1.0.3-mock`，APK 指向真实 v1.0.2 code54 包，size 69,423,654 / SHA `bc96acee…b6790`）；通过 `adb reverse tcp:8799 tcp:8799` 给 5554；root 临时写入 app prefs `compose_preview_ota.xml → manifestUrl=http://127.0.0.1:8799/update.json`（cleartext localhost 允许）。
- 5554 真实 UI → More options → 检查更新：显示 `发现新版本 1.0.3-mock` + notes + `下载并安装 1.0.3-mock`（截图 `screenshots/v102-updater-available-mock.png`）。
- 点下载安装：下载到 app-private `filesDir/ota/update-55.apk`（**69,423,654 bytes**），大小/SHA 校验通过；自动打开系统安装器 `com.google.android.packageinstaller.PackageInstallerActivity`，界面 `Ctomall AI | Do you want to update this app? | Cancel | Update`（截图 `screenshots/v102-updater-installer-mock.png`）；未点击 Update（mock manifest 的 APK 实际仍是 code54，避免无意义覆盖）。
- 测试后已取消安装器、删除 override prefs 与 mock 服务/reverse、删除 `update-55.apk`，恢复默认 GitHub 更新源并重启 app。
- 结论：新更新器的检查→Available→下载→size/SHA 校验→系统安装器路径实测通过；真实新版本“安装完成并升级到新 code”将在下一版发布时再实测。
