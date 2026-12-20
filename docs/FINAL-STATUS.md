# Ctomall AI · 当前状态 / 待用户输入（v0.5.0-compose，2026-12-20）

> 当前本地版本为 v0.5.0-compose（code 29），**未发布 GitHub Release**；线上 latest 仍是 v0.4.4-compose。
> 本轮回答「WhatsApp 1:1 还原 + 接入 whatsapp-rust 桥」：主界面换成 WhatsApp 风格外壳，内嵌桥保留并增加冷启动自动启动/关联设备流程。
> 真实账号 / 真实 AI 仍 blocked；本轮只验证了未登录的 QA seed、发送失败入队、重试/移除与导航。

## 当前本地交付

- **v0.5.0-compose (code 29)** · applicationId `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v0.5.0-compose.apk` · 32,971,904 bytes · SHA-256 `71fc7f950435bba41df8bf62e1c3df90e78ccb5c57de834753cade43a6a10f57`（release 目录 gitignore；未上传）
- `update.json`：已写 v0.5.0 待发布草稿（versionCode 29 / size / sha / v0.5.0-compose URL），**不是已发布清单**。
- 主代码：`compose-preview/app/src/main/java/com/ctomall/ai/compose/WhatsAppBridgeUi.kt`；`MainActivity.kt` 的 `CtomallComposePreview()` 调 `WhatsAppBridgeShell()`，`BridgeApi` 改 internal，追加 `LegacyAiPreviewScreen` / `LegacyProfileScreen` wrapper。
- 版本：`compose-preview/app/build.gradle.kts` composeMain 29 / `0.5.0-compose`。
- 新资源：`res/mipmap-anydpi-v26/ic_launcher*.xml`、`res/drawable/ic_wa_launcher_foreground.xml`、`res/values/colors.xml`；manifest 加 `android:icon` / `roundIcon`。
- 证据：`docs/V0.5.0-WHATSAPP-BRIDGE.md`、`docs/QA-WHATSAPP-ANDROID.md`、`tools/qa-whatsapp-android.ps1`、截图 `screenshots/107…128-apk-v050-wa-*.png`。

## 本轮实际完成

- 聊天首页 WhatsApp 浅色风格：白底顶栏 `WhatsApp`、搜索、更多菜单；`全部/未读/群组`（真实筛选）；渐变头像、时间、绿色未读 badge、FAB 新聊天；底部 `聊天/更新/社群/通话` 四 tab 与浅绿选中胶囊。
- 未读为本地 `WaSeenStore` 的 unseen 差值（`seen:<jid>`，打开会话写回 count），**不是 WhatsApp 官方未读数**；群组按 `@g.us` JID。
- 线程：手绘浅米色涂鸦背景、白 incoming / 浅绿 outgoing 气泡、日期 chip、圆角、桥 status 映射单勾/灰双/蓝双；输入栏表情/附件/相机/语音-发送；新消息自动滚底。
- 失败/待发：`/api/send` 失败（linked=false 时 HTTP 400 `not connected`）→ outbox、输入框清空、琥珀待发气泡，不显示已发送勾；点气泡可立即重试/移除/关闭；重试 attempts+1、显示下次自动重试；linked=true 时保留自动退避与 ACK reconcile。
- 桥：冷启动若 8788 不可达且 `WaNative` 已加载则自动 `BridgeService.start()`，4.5s 后刷新；若 8788 已有服务（如 QA Mock）不抢占。设置 → 关联设备显示真实 native `glassbridge 0.2.0 (android x86_64)`、在线/linked/status、QR 轮询 `/api/qr.png`。保留桥版本/端点/网络配置不变。
- 更新/社群/通话 tab：WhatsApp 风格诚实空状态（桥无对应接口，不伪造）；旧 AI 审阅、更新诊断、OTA、Keystore、缓存/outbox 保留可达。
- 验收：模拟器 `emulator-5554`（Android 16 x86_64，1170×2532）`qa-whatsapp-android.ps1 -Fresh` → **41/41 断言通过**，当前 App 进程无 FATAL；aapt2 code29 / 0.5.0-compose，apksigner 同签名。

## 仍未完成 / 需要用户输入

1. **真实账号验证（blocked）**：需要专用测试 WhatsApp 号在「关联设备」页启动桥并扫描真实二维码（`linked=true`）。本轮 `linked=false`，3 个会话是 `/api/demo/seed`（QA 回放），不是真实聊天；未验证本轮 QR 生成（只保留已有 `hasQr` / `loadQrPng` 路径）、真实历史同步、真实发送成功、真实 ACK、断线重连。
2. **真实 AI 闭环（blocked）**：需真实 provider key/endpoint/model；本轮没有重跑 AI 生成/审批（旧入口在，仍是 QA Mock 证据）。
3. **未重跑 GitHub OTA 实际升级**；未发布 v0.5.0 Release、未推送远程。若发布，需按 `tools/publish-android.ps1` 流程上传 APK / update.json 并验证 latest。
4. **arm64 真机未跑**：本轮只有 x86_64 模拟器；APK 仍带 arm64-v8a `libglassbridge.so`（及 armeabi-v7a/x86 native-code 条目）。
5. **功能边界**：更新/社群/通话/媒体/语音/联系人/建聊未接桥；对应 UI 为诚实空态或提示；「1:1」为高保真视觉还原，不是像素级/官方素材复制。

## 不要误读

- v0.5.0 外观像 WhatsApp 不代表它是官方客户端，也不代表登录/真实收发已验证；设置/关于页已标注非官方、与 Meta 无关联。
- 未读 badge、蓝双勾、seed 会话来自本地派生或 QA seed；它们不是官方服务器未读数/真实已读/真实联系人消息。
- `update.json` 已改但远程未更新；线上 latest 仍是 v0.4.4-compose，不要对外宣称 v0.5.0 已发布。
- 旧 v0.4.4 H5 搜索功能代码仍在（旧函数未删除），但主入口已由 `WhatsAppBridgeShell()` 接管。
