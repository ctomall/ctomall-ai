# Ctomall AI · Android v0.3.6 · whatsapp-rust 0.9.0 升级、Keystore key 与 AI 回执

> 当前可安装 APK：**Android 原生外壳 + whatsapp-rust 0.9.0 内嵌桥（glassbridge 0.2.0）+ 桥内消息读路径 + 本机 SQLite 缓存 / 持久 outbox + OpenAI 兼容 AI 网关 / 人工审核草稿 + Keystore 加密 key / 本地 AI 运行回执 + GitHub 在线一键升级**。
>
> 发布仓库：<https://github.com/ctomall/ctomall-ai> · Release：<https://github.com/ctomall/ctomall-ai/releases/tag/v0.3.6>
> 本轮验证：[V0.3.6-BRIDGE-090.md](./V0.3.6-BRIDGE-090.md) · AI 安全：[V0.3.5-AI-TRUST.md](./V0.3.5-AI-TRUST.md) · AI 网关：[V0.3.4-REAL-AI.md](./V0.3.4-REAL-AI.md) · outbox：[V0.3.3-OUTBOX-ACK.md](./V0.3.3-OUTBOX-ACK.md)

| 项 | 值 |
|---|---|
| 应用名 / 包名 | Ctomall AI / `com.ctomall.ai` |
| versionName / versionCode | `0.3.6` / `10` |
| APK 文件 | `release/CtomallAI-v0.3.6.apk`（不提交进 git；本地保留并作为 Release 资产上传） |
| 大小 | 9,688,386 bytes（约 9.2 MiB；含两套 ABI 的真实桥 .so） |
| SHA-256 | `777a13468aaf3a637a5a98b05c6f93f744e33973081a691df2c36cdc7ccce472` |
| 下载 | <https://github.com/ctomall/ctomall-ai/releases/download/v0.3.6/CtomallAI-v0.3.6.apk> |
| 更新清单 | <https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json> |
| minSdk / targetSdk | 26 (Android 8.0) / 35 (Android 15) |
| 签名 | APK Signature Scheme v2 + v3；RSA 3072；证书 SHA-256 `f6163de8add6e07da70f95dd6f187d0ad96a2a81285f1825fb6cc1c91d6a78a3`（与 v0.1.0–v0.3.5 相同） |
| 实测设备 | Android 模拟器 sdk_gphone64_x86_64，Android 16 (API 36)，1170×2532（override） |

## 1. 这个 APK 是什么（以及不是什么）

**是什么：**

- 真正可安装的 Android 原生外壳（`MainActivity` 继承 `Activity`）；`assets/www` 内置完整 **Ctomall AI 可交互 H5 原型**（`index.html` / `app.js` / `data.js` / `styles.css` / 字体）。
- **whatsapp-rust 0.9.0 内嵌桥（v0.3.6 起）**：打包 `libglassbridge.so`（arm64-v8a + x86_64，glassbridge 0.2.0，依赖 crates.io 精确 `=0.9.0`）+ JNI `com.glass.chat.WaNative`、`StoreKey`、`BridgeApi`；`com.ctomall.ai.BridgeService` 是 `dataSync` 前台服务，桥 HTTP 只监听 `127.0.0.1:8788`。实测 0.9.0 可装载并读旧加密 store（[57](../screenshots/57-apk-v036-bridge-090.png) · [58](../screenshots/58-apk-v036-real-inbox.png)）；**0.9.0 真实 QR 生成已重验（QA-only relay，[59](../screenshots/59-apk-v036-qr-090.png)，未扫码）**。
- **「我的 → 连接真实 WhatsApp」**：真实桥版本（0.2.0）、状态 / 网络 / SQLite 加密存储 / 原生回包；`/api/qr.png` 在旧基线 0.1.0 上是**真实配对二维码**，约每 1.6 秒刷新（QR 轮换自动换图）。v0.3.6 升级后尚未重做 QR（截图 [31](../screenshots/31-apk-v020-me-entry.png) · [32](../screenshots/32-apk-v020-real-qr.png) 属旧桥）。
- **v0.3 新增「我的 → 真实消息（桥内）」**：直接读真实桥的 `/api/chats` 与 `/api/messages?chat=…`；会话列表 + 线程 + 每 2 秒轮询；显示桥状态、`linked` 徽标、桥时间戳与 `status` 字段。截图 [35](../screenshots/35-apk-v030-real-chats.png) · [36](../screenshots/36-apk-v030-real-thread.png)。
- **v0.3 新增真实发送入口**：线程里的输入框走 `POST /api/send`；`linked=false` 时真实返回 `HTTP 400 {"error":"not connected"}`，页面如实显示并保留草稿，**不伪造“已发送”气泡**。截图 [37](../screenshots/37-apk-v030-send-error.png)。
- **v0.3.1 新增 DomainStore + 持久 outbox**：`DomainStore.java`（SQLite：chats / messages / outbox）；桥 `/api/chats`、`/api/messages` 成功读取时保存快照，桥回环失败且本地有快照时返回 `cached:true` 并显示「显示本地缓存 · 同步于 …」。`/api/send` 失败后自动把消息写入 outbox、显示「待发队列 / 未发送 · 本机持久保存」、尝试次数与最后错误；可手动重试，重启后仍在。相同 jid+text 只保留一条 queued。截图 [38](../screenshots/38-apk-v031-list-outbox.png) · [39](../screenshots/39-apk-v031-outbox.png) · [40](../screenshots/40-apk-v031-outbox-retry.png) · [41](../screenshots/41-apk-v031-local-cache.png) · [42](../screenshots/42-apk-v031-outbox-persisted.png)。
- **v0.3.2 修复双层顶部**：有 `CtcomallNative` 时给 HTML 根加 `native-shell`，隐藏 H5 模拟状态栏（15:40 / 5G / 电池）；只保留 Android 系统状态栏。`--status-h: env(safe-area-inset-top)`；inbox 的 topbar `top:0` 并在自身 `padding-top` 加一次安全区；其余 tab 的 `.view` 加 `padding-top: env(safe-area-inset-top)`；浏览器 H5 / `?preview` 不变。截图 [43](../screenshots/43-apk-v032-single-top.png)。
- **v0.3.3 outbox 状态机**：DomainStore schema v2（`next_retry_at`、`bridge_msg_id`）；`linked:true` 时消息页轮询调用 `realOutboxAutoFlush`，到期 queued 自动重试，失败退避 15/30/60/120/300s、attempts≥5 停自动（手动仍可）；`saveMessages` 按 fromMe+text+时间窗口把 outbox 从 sent→delivered→read 并写 bridge_msg_id；queued 可「移除」。**这轮发送成功 / ACK 来自 `tools/mock-bridge.mjs` 的 QA Mock 桥（不入 APK），UI 显示「QA Mock · 非真实账号」；不是真实 WhatsApp ACK。** 截图 [44](../screenshots/44-apk-v033-mock-open.png)–[48](../screenshots/48-apk-v033-cancelled.png)。
- **v0.3.4 真实 AI 网关 / 草稿审核**：`ModelGateway.java`（OpenAI 兼容 chat/completions；配置存 App 私有 SharedPreferences，`aiConfigGet` 不回显 key）；「我的 → 真实 AI 网关」配置 endpoint / model / API key；真实线程「用真实 AI 起草回复」→ 草稿卡可修改 / 拒绝 / 批准并发送；证据只接受本对话 sources id；AI 无 /api/send 路径。**本轮用 `tools/mock-model.mjs` 的 QA Mock 模型（qa-mock）验证，不配置真实 LLM key，不代表真实 DeepSeek 推理。** 截图 [49](../screenshots/49-apk-v034-ai-config.png)–[53](../screenshots/53-apk-v034-ai-edited.png)。
- **v0.3.5 Keystore 加密 key + AI 运行回执**：`ModelGateway` 用 AndroidKeyStore AES-256-GCM 加密 API key，prefs 只存 `apiKeyCipher` / `apiKeyIv`（旧明文自动迁移删除）；`aiConfigGet` 返回 hasKey / `keyStorage: android-keystore-aes-gcm`。新 `AiReceiptStore.java`（`ctomall_ai.db` / `ai_receipts`）记录每次生成 / 批准 / 拒绝 / 错误的模型、source ids、草稿、证据、risk、耗时、decision、outbox_id；「我的 → AI 运行回执」查看最近 30 条。**仍用 QA Mock 模型验证，非真实 DeepSeek；真实账号未登录。** 截图 [54](../screenshots/54-apk-v035-ai-config-keystore.png)–[56](../screenshots/56-apk-v035-ai-error.png)。
- **v0.3.6 whatsapp-rust 0.9.0**：依赖精确 `=0.9.0`（Cargo.lock 0.9.0 全套），glassbridge 0.2.0；新 .so arm64 8,599,752 bytes / x86_64 10,565,768 bytes；`getBridgeVersion()` → `glassbridge 0.2.0 (android x86_64)`；`realBridgeSession()` → `status=idle, linked=false, storeMode=encrypted, chats=3, messages=6, net=tcp ok`；旧 0.1.0 加密 store 可读，`/api/chats` 3 会话、线程 4 条、`/api/send` 未登录 not connected。QA-only relay 下约 1s 后 `status=qr, hasQr=true`，`realBridgeQr()` 229,206 字符；**未扫码登录 / 真实收发 / ACK 未验**。
- **v0.3.7-compose-preview（独立预览包）**：新 Gradle + Kotlin 2.3.21 + Jetpack Compose 工程 `compose-preview/`，applicationId `com.ctomall.ai.compose`（与主 App 并存），同签名证书；消息列表 / 线程只读主 App 本机桥 `/api/session`、`/api/chats`、`/api/messages`；AI 审阅仅占位；**没有替换 WebView / OTA / BridgeService / 发送 / AI 回执**。详见 [V0.3.7-COMPOSE-PREVIEW.md](./V0.3.7-COMPOSE-PREVIEW.md)。截图 [60](../screenshots/60-apk-compose-preview-inbox.png)–[63](../screenshots/63-apk-compose-preview-me.png)。
- **v0.3.8-compose-preview（独立预览包）**：Compose 线程新增发送（`POST /api/send`）与 2s `/api/messages` 轮询；失败入 `SharedPreferences` outbox（按 jid+body 去重、attempts / lastError），线程内手动重试；实测未登录主桥 not connected → outbox → 重启保留；QA Mock 桥下重试/直接发送成功并出现 `delivered` 气泡。`session.mock=true` 显示「QA Mock · 非真实账号 · linked=true」。**仍未替换 WebView / OTA / BridgeService / AI / 回执**，无自动退避 / ACK 映射。详见 [V0.3.8-COMPOSE-SEND.md](./V0.3.8-COMPOSE-SEND.md)。截图 [64](../screenshots/64-apk-compose38-outbox.png)–[67](../screenshots/67-apk-compose38-direct-success.png)。
- **v0.3.9-compose-preview（独立预览包）**：`PreviewCache.kt` + SharedPreferences `compose_preview_cache` 缓存 chats / messages 快照（含时间 / mock / linked）；主 App force-stop 后 Compose 线程仍显示 4 条缓存消息 +「桥暂不可用，显示本地缓存 · 同步于 00:41」，列表刷新显示缓存条 + 3 个缓存会话；outbox 新增「移除」。仍未替换 WebView / OTA，未打包 BridgeService/JNI、AI、回执、Keystore；缓存未加密、无 TTL。详见 [V0.3.9-COMPOSE-CACHE.md](./V0.3.9-COMPOSE-CACHE.md)。截图 [70](../screenshots/70-apk-compose39-cache-thread.png)–[71](../screenshots/71-apk-compose39-cache-list.png)。
- **v0.3.10-compose-preview（独立预览包）**：Outbox 增 `nextRetryAt` 与 15/30/60/120/300s 退避（attempts<5）；线程页 `autoFlush = snapshot.online && snapshot.linked` 时到期自动 `POST /api/send`，成功删行；实测 QA Mock linked=true 下 `FAIL auto test` attempts1→2→3（无手动操作，约 16s 一档）；仍可手动重试 / 移除。仍未替换 WebView / OTA，自动 flush 只在进入线程页时。详见 [V0.3.10-COMPOSE-RETRY.md](./V0.3.10-COMPOSE-RETRY.md)。截图 [72](../screenshots/72-apk-compose310-auto1.png)–[73](../screenshots/73-apk-compose310-auto2.png)。
- **v0.3.11-compose-preview（独立预览包）**：Compose outbox 增 `state`（queued/sent/delivered/read）与 `bridgeMsgId`；成功发送后保留「发送回执 · ACK 映射」卡，每次 `/api/messages` 成功后按 fromMe+同 text+`ts>=createdAt−2000ms` 匹配 delivered→read；自动退避 / 手动重试只处理 queued。实测 QA Mock 发送 `QA compose ack` → delivered 回执（截图 74）→ 6s 后 read 回执（截图 75），SharedPreferences `state=read`。仍未替换 WebView / OTA，未打包 BridgeService/JNI、AI、Keystore、OTA updater；ACK 来自 QA Mock 不是真实账号。详见 [V0.3.11-COMPOSE-ACK.md](./V0.3.11-COMPOSE-ACK.md)。
- **v0.3.12-compose-preview（独立预览包）**：Compose AI 审阅从占位变为可用：AI 网关配置（endpoint/model/key，明文 prefs）、上下文卡、用 AI 起草（最近 10 条消息 + 最后 3 条 incoming sources；`withContext(Dispatchers.IO)`）、可编辑草稿 / 证据 / risk、拒绝不发送、批准并发送才走 `/api/send`。**只用 QA Mock 模型验证**；首次测试发现 NetworkOnMainThreadException 已修复；无 Keystore / AI 回执落盘 / OTA，仍未替换 WebView。详见 [V0.3.12-COMPOSE-AI.md](./V0.3.12-COMPOSE-AI.md)。截图 [76](../screenshots/76-apk-compose312-ai-draft.png)–[77](../screenshots/77-apk-compose312-ai-approved.png)。
- **v0.3.13-compose-preview（独立预览包）**：`PreviewAiReceiptStore`（SharedPreferences `compose_preview_ai_receipts`，最多 50 条）保存 AI 运行回执：生成 pending、失败 error、拒绝 rejected、批准 approved + outboxId。AI 审阅页底部「AI 运行回执 · 最近 N 条」显示最近 10 条 pill / model / 时间 / 草稿摘要 / 引用数 / host / outbox 短 id。实测 QA Mock：pending → approved（outboxId 5bce735a…）→ 再生成 rejected（截图 78）。仍未替换 WebView / OTA，无 Keystore / BridgeService；详见 [V0.3.13-COMPOSE-AI-RECEIPTS.md](./V0.3.13-COMPOSE-AI-RECEIPTS.md)。
- **v0.3.14-compose-preview（独立预览包）**：`PreviewSecretStore` 用 Android Keystore AES-256-GCM 保存 AI API key（alias `ctomall.compose.ai.api_key.v1`，AAD，cipher+IV 存 prefs，移除明文 `apiKey`）；旧明文自动迁移；AI 网关卡显示 Keystore 已保存。实测安装前 `apiKey=qa-key` → 打开 AI 审阅后无明文有 cipher/iv，生成草稿成功；force-stop 重启仍可解密（截图 79）。仍未替换 WebView / OTA；endpoint/model、AI 回执、outbox、cache 仍未加密。详见 [V0.3.14-COMPOSE-KEYSTORE.md](./V0.3.14-COMPOSE-KEYSTORE.md)。
- **v0.3.15-compose-preview（独立预览包）**：`PreviewUpdater` + `PreviewApkProvider` + 我的页 OTA 卡：读 update.json → versionCode 比较 → 下载 filesDir/ota → SHA-256 + size 校验 → 系统 installer 交接。QA localhost manifest（声明 code99）→ `update-99.apk` 13,664,733 bytes sha 一致（截图 80）→ appops 授权后 Installer 确认（截图 81）→ App installed.；实际仍是 v0.3.15 code19 同版本重装。默认 URL 为主 App latest（0.3.6 code10 → Latest），尚无 Compose 正式更新渠道；仍未替换 WebView；详见 [V0.3.15-COMPOSE-OTA.md](./V0.3.15-COMPOSE-OTA.md)。
- **v0.3.16-compose-preview（独立预览包）**：Compose 工程带入 `WaNative` / `StoreKey` / `BridgeService` 和两个 ABI 的 libglassbridge.so（APK 32,838,704 bytes）；我的页内嵌桥卡 `native: glassbridge 0.2.0 (android x86_64)` / lib loaded true，「启动本机桥」→ `BridgeService.start` → 4.5s 后刷新 → `在线 · status=idle · linked=false · 0 个会话`；adb forward 8788 GET `/api/session` HTTP200（sqlite/encrypted/tcp ok/hasQr false）、`/api/chats` 0（截图 82）。**无 QR 展示 / 扫码 / 历史 / 真实 ACK**；新 package 空 store；与主 App/QA Mock 共用 8788 二选一；无停止按钮；仍未替换 WebView / 主 OTA。详见 [V0.3.16-COMPOSE-EMBEDDED-BRIDGE.md](./V0.3.16-COMPOSE-EMBEDDED-BRIDGE.md)。
- **v0.3.17-compose-preview（独立预览包）**：`BridgeSnapshot.hasQr`（session + native status）；`BridgeApi.loadQrPng()` GET `/api/qr.png`；我的页每 1.6s 刷新 snapshot / QR，`status=qr` 时显示真实配对二维码（BitmapFactory + Image，contentDescription「WhatsApp 配对二维码」）。QA-only relay + NAT 后 `status=qr hasQr=true linked=false 0 chats`；`/api/qr.png` 200 image/png 171,888 bytes（截图 83）；约 25s 后再取 hash 未变（未观察轮换）。**未扫码**、未登录 / 历史 / ACK；仍独立预览。详见 [V0.3.17-COMPOSE-QR.md](./V0.3.17-COMPOSE-QR.md)。
- **v0.4.0-compose-candidate（Compose 主客户端候选，未 promote）**：`-PcomposeMain=true` 构建 applicationId `com.ctomall.ai` / code22 / versionName `0.4.0-compose-candidate` / label Ctomall AI / 同签名；安装覆盖原主 App v0.3.6 code10 → Compose 主界面；我的页 com.ctomall.ai / code22（截图 84）；启动内嵌桥 → 旧 main app glass.db 读出 3 seed 会话 + 4 条消息（截图 85–86，linked=false）。修复在线 0 chats 的 demo 回退（仅代码审阅）。**update.json / latest 仍 v0.3.6 未改；未真实扫码 / 历史 / ACK；未在候选包重跑全量 AI/OTA/Keystore/QR 回归**。详见 [V0.4.0-COMPOSE-MAIN-CANDIDATE.md](./V0.4.0-COMPOSE-MAIN-CANDIDATE.md)。
- **v0.4.0-compose-candidate.2（未 promote）**：`LegacyUpgradeImport` 在 onCreate 一次性迁移（仅 com.ctomall.ai）：旧 `ai_gateway` endpoint/model + 旧 Keystore AES-GCM key → Compose `compose_preview_ai`（新 alias 重加密）；旧 `ctomall_domain.db` 3 chats / 4 messages → PreviewCache，5 outbox read 回执 → OutboxStore；flag `compose_preview_migration.legacy_main_v1`；旧文件保留。实测清 Compose prefs 后 code23 覆盖 → 未启动桥显示本地缓存 3 会话（截图 87）；AI 页 endpoint qa-mock + API key Keystore 已保存（截图 88）；prefs 3 chats/4 messages、5 read outbox。**update.json/latest 仍 v0.3.6 未改**，无真实扫码/历史/ACK；best-effort 失败不重试。详见 [V0.4.0-COMPOSE-MAIN-MIGRATION.md](./V0.4.0-COMPOSE-MAIN-MIGRATION.md)。
- **v0.4.0-compose（正式主 OTA · code24 · 同一签名）**：Compose 原生主客户端上线；GitHub Release `v0.4.0-compose` latest（非预发布）附 APK + update.json；`update.json` versionCode24 / 0.4.0-compose / 32,855,072 / sha 0223c8a1…；candidate.2(code23) 覆盖安装成功，迁移缓存 3 会话保留，我的页显示 `0.4.0-compose · code 24 · Compose 原生主客户端`（截图 89）。继承 candidate.2 与 preview 所有 Compose 功能；**v0.4 真实账号验证仍 blocked**（linked=false，无真实扫码 / 历史 / ACK / 断线重连）；QR 仅 QA relay 下验证；未在正式包重跑全量 AI/OTA/Keystore/QR；旧 WebView→真实 GitHub 主 latest→系统安装→code24 完整 OTA 链路已于后续 QA 实测通过（截图 90–92，见 [V0.4.0-COMPOSE-OTA-UPGRADE.md](./V0.4.0-COMPOSE-OTA-UPGRADE.md)）。详见 [V0.4.0-COMPOSE-RELEASE.md](./V0.4.0-COMPOSE-RELEASE.md)。
- **v0.4.1-compose（上一版 · code25 · 同一签名）**：安全收紧：新 `res/xml/network_security_config.xml` base-config cleartext=false，仅 127.0.0.1 / localhost domain-config 允许 cleartext；Manifest `usesCleartextTraffic=false` / `networkSecurityConfig` / `allowBackup=false`；Profile 版本文案动态（final 0.4.1-compose code25）。v0.4.0 code24 → adb install -r code25 Success，迁移缓存 3 会话保留；我的页截图 93；启动本机桥 → `在线 · status=idle · linked=false · 3 个会话`（loopback HTTP 仍可用）；aapt xmltree 确认三属性，apksigner 同证书。**真实账号仍 blocked**（linked=false / 未扫码 / 无真实历史 ACK）；未重跑 AI / OTA / QR 全量回归。详见 [V0.4.1-COMPOSE-HARDENING.md](./V0.4.1-COMPOSE-HARDENING.md)。
- **v0.4.1-compose 后续回归**：QA Mock model 8791 + adb reverse → AI 审阅草稿成功（qa-mock / 引用依据 / risk；截图94）；我的 → 在线更新检查真实 GitHub HTTPS → `已是最新：清单 0.4.1-compose (code 25) ≤ 当前 code`（截图95）；强制停止、移除 reverse、停 mock，无残留。loopback HTTP 与 HTTPS 均仍可用；QR relay 未重跑。
- **v0.4.2-compose（上一版 · code26 · 同一签名 · H5 视觉还原）**：用户确认 A（保留 Compose、恢复 H5 视觉）。H5 design tokens 回填；底部 Material NavigationBar → H5 悬浮 5-tab dock（消息/通话/AI/客户/我的；选中墨绿 pill；线程隐藏 dock）；消息首页 brand/hero（`N 条 AI 草稿，等你过目。`）/滤镜 chips/紧凑桥状态/渐变头像扁平行；ScreenTitle 34sp + H5 标题/副文；我的账号卡；线程 ArrowBack/渐变头像/5-16dp 气泡/圆发送。`通话`/`客户` 为诚实占位页。实测 v0.4.1→adb install -r code26 成功，截图 96–99；logcat 无 FATAL。非像素级（woff2 字体未迁、背景涂鸦 pattern 未复刻、chips/搜索为视觉）。**真实账号 / 真实 AI 仍 blocked**；未重跑 AI/OTA/QR 全量回归。详见 [V0.4.2-COMPOSE-H5-VISUAL.md](./V0.4.2-COMPOSE-H5-VISUAL.md)。
- **v0.4.3-compose（上一版 · code27 · 同一签名 · H5 视觉收尾）**：线程消息区 Compose `drawBehind` H5 160dp 涂鸦 pattern（#007A60 8% / 1.4dp）；H5BottomDock AI tab pending badge（本机 pending 回执数；本轮=1）；`查看 N 个会话 →` 可点滚到会话区；账号卡副标题单行。实测 v0.4.2→adb install -r code27 Success；截图 100（主屏 badge）/101（线程 pattern）/102（滚动后）；aapt2 code27/0.4.3-compose；logcat 无 FATAL。**真实账号 / 真实 AI 仍 blocked**；仅视觉 polish，未重跑 AI/OTA/QR 全量回归。详见 [V0.4.3-COMPOSE-VISUAL-POLISH.md](./V0.4.3-COMPOSE-VISUAL-POLISH.md)。 后续功能回归：`打开审阅台 →` 进 AI、QA Mock 8791 生成草稿（截图103）、真实 GitHub HTTPS OTA → `已是最新：清单 0.4.3-compose (code 27) ≤ 当前 code`（截图104）；AI badge 切 tab 后 1→2；清理 reverse/force-stop/停 mock；未点批准/拒绝、未重跑 QR relay。
- **v0.4.4-compose（最新 · code28 · 同一签名 · H5 搜索页）**：搜索 icon 可点 → H5 风格 ChatSearchScreen（返回图标 + 圆角搜索框 + 会话结果计数 + 空/无结果提示）；按 name / lastText / jid 本地子串过滤；系统返回：搜索页回消息首页（键盘显示时先收）、线程页回列表（BackHandler）。实测 v0.4.3→code28 install Success；截图 105 空态、106 `8613912` → 1 个结果 阿哲；系统返回测过；aapt2/apksigner 校验；logcat 无 FATAL；无 forward/reverse；总截图 106。**真实账号 / 真实 AI 仍 blocked**；未重跑 AI/OTA/QR 全量回归。详见 [V0.4.4-COMPOSE-H5-SEARCH.md](./V0.4.4-COMPOSE-H5-SEARCH.md)。
- 顶部 banner：「**真实桥接 v0.3.6 · 扫码 / 桥内消息为真；主消息页仍为演示**」。
- 原生返回键接入 H5 状态机（先关 sheet → 退 screen → 回消息 tab → 再退出 App）。真实消息线程里按系统返回先回桥内会话列表。
- 原生 **GitHub OTA**：启动自动检查 +「我的 → 检查更新」→ 更新说明与大小 →「立即更新」→ 下载进度 → SHA-256 校验 → 系统安装器 → 覆盖升级。
- 版本号动态读自 `PackageManager`，显示在「我的 → 检查更新」与 update.json 中。

**不是什么（必须说清楚）：**

- **没有扫码登录真实账号**：`linked=false`。v0.3 / v0.3.1 截图中的 3 个会话 / 6 条消息是桥自带 QA 端点 `POST /api/demo/seed` 写入的**桥内回放数据**（阿哲 / 妈妈 / 设计组是固定测试数据，不是真实联系人），页面明确标「未登录 · 桥内回放」。
- 没有真实历史同步、成功发送、实时 ACK 或真实 AI 的验收。`status:"read"` 只是 seed 里的字符串；`/api/send` 只验证了 `not connected` 失败路径。v0.3.1 当时只验证失败入队 / 手动重试 / 重启保留；v0.3.3 已用 **QA Mock 桥**补齐自动 flush、退避、ACK→outbox 映射（sent→delivered→read）与移除，**仍不是真实 WhatsApp 账号验证**。
- 主消息 tab 的 6 个会话、客户、通话、AI 草稿与依据仍是演示数据；**没有**把真实桥消息混进它们。
- v0.3.1 有独立的 `DomainStore`（原生 SQLite 缓存 / outbox），但不是 Room，也没有完整 Relation 投影；读取仍是 H5 → NativeBridge → BridgeApi → bridge，轮询而非 WebSocket；桥自己的 SQLite 仍加密保存。
- 仍不是 Compose 原生 UI；是 Java 原生外壳 + WebView H5。
- v0.3.6 已把协议库升到 **whatsapp-rust 0.9.0**（glassbridge 0.2.0，crates.io 精确 `=0.9.0`），x86_64 模拟器实测可装载并读旧加密 store；**真实 QR 生成已重验（QA relay）但未扫码**；**扫码登录 / 真实收发 / ACK 未验**，v0.4 仍 blocked。
- arm64 库已打进 APK，但本轮只在 x86_64 模拟器实测；没有实体手机验证。
- 权限仍为：`INTERNET`、`ACCESS_NETWORK_STATE`、`REQUEST_INSTALL_PACKAGES`、`FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_DATA_SYNC`、`POST_NOTIFICATIONS`。没有存储 / 相机 / 麦克风权限；前台服务只在用户点真实桥入口后启动。Android 13+ 首次会询问通知权限（拒绝不影响桥接本身）。
- 明文 HTTP 只对 `127.0.0.1` / `localhost` 放行（`res/xml/network_security_config.xml`）；其余仍 HTTPS。OTA 下载只认 HTTPS GitHub Release。

## 2. 安装与体验

1. 在 Android 手机（Android 8.0+）上打开下载链接，或把 `release/CtomallAI-v0.3.6.apk` 发送到手机；覆盖安装自 v0.3.5（同一签名）即可。
2. 启动 **Ctomall AI**；`我的 → 检查更新` 在安装版里会访问 GitHub，在浏览器原型里只给出一句「浏览器原型不联网」的 toast。
3. 点底部「**我的**」→「**连接真实 WhatsApp**」：Android 13+ 同意通知权限后进入「真实桥接」页面；这里显示真实状态与真实二维码。
4. 回到「我的」→「**真实消息（桥内）**」：读取本机桥 `/api/chats`。未登录时显示「未登录 · 桥内回放」；有桥内数据（QA seed）时列出会话，点开看线程。
5. 在线程里发送会先走 `/api/send`；失败时消息进入「待发队列」（仍显示未发送），可点「重试」。**强杀后重进**，队列仍在；发送成功前不会出现已发送气泡。
6. 若桥回环 API 暂不可用，页面会回退本机 SQLite 快照并显示「显示本地缓存 · 同步于 …」；桥恢复后下一次轮询回到实时。

adb 覆盖安装：

```powershell
adb install -r release\CtomallAI-v0.3.6.apk
adb shell pm grant com.ctomall.ai android.permission.POST_NOTIFICATIONS   # Android 13+，可选；也可在系统弹窗里允许
adb shell am start -n com.ctomall.ai/.MainActivity
```

### QA：写入桥内回放（正常用户无需）

「真实消息（桥内）」的截图数据来自桥自带测试端点（**不是** App UI 的按钮，也不是从 WhatsApp 同步）：

```powershell
# 先在 App 里打开一次「真实消息（桥内）」以启动 BridgeService；或打开真实桥页面
adb forward tcp:18788 tcp:8788
curl.exe -sS -X POST -H "Content-Type: application/json" -d "{}" http://127.0.0.1:18788/api/demo/seed
# 期望：{"chats":3,"messages":6,"ok":true}
curl.exe -sS http://127.0.0.1:18788/api/chats
curl.exe -sS "http://127.0.0.1:18788/api/messages?chat=8613912345678%40s.whatsapp.net"
```

**真实二维码**需要设备能访问 WhatsApp 网关（`g.whatsapp.net:443`）。V0.2 的 emulator QR 验收用了 host 代理 relay（`tools/whatsapp-relay.mjs`）+ `adb reverse tcp:9443 tcp:9443` + iptables DNAT；完整步骤见 [V0.2-BRIDGE.md](./V0.2-BRIDGE.md)。V0.3 的桥内 seed 读路径不需要 relay（本轮 `/api/session` 为 `idle`）。**relay 不编进 APK**；测试后清理规则、reverse 与进程。

## 3. 真实桥怎么接的

```
H5 livebridge / realinbox 页面（WebView）
  ↓ window.CtomallNative.*  (JavascriptInterface，调用在 WebView JS 线程)
MainActivity.NativeBridge
├─ WaNative.version()              → "glassbridge 0.2.0 (android x86_64)"（v0.3.6 起）
  ├─ WaNative.status()               → {"status":"qr","hasQr":true,"net":"tcp ok …","messages":0}
  ├─ WaNative.start(dir, 8788)        → 由 BridgeService 的后台线程调用
  ├─ realBridgeStatus / Session / Qr  → 状态、/api/session、/api/qr.png
  └─ realBridgeChats / Messages / Send → /api/chats、/api/messages?chat=…、POST /api/send
      ↕ DomainStore（ctomall_domain.db：chats / messages 快照 + outbox）
      realOutboxAdd / List / Retry   → 失败入队（幂等）、读取 queued、重试 /api/send
      ↓
BridgeService（前台 dataSync 服务）
  ├─ StoreKey.hex(context)             Android Keystore AES-GCM 包裹数据密钥
  └─ WaNative.start(filesDir, 8788)    libglassbridge.so → whatsapp-rust + SQLite + HTTP
```

- `android/java/com/glass/chat/{WaNative,StoreKey}.java` 与 `ui/BridgeApi.java` 来自既有 Ctomall 工程，包名保持 `com.glass.chat` 因为 JNI 符号名固定为 `Java_com_glass_chat_WaNative_*`。
- 页面用 `REAL_BRIDGE = Boolean(NATIVE && typeof NATIVE.startRealBridge === "function")` 判定原生能力；浏览器 H5 点真实入口只得到「只在 Android APK 内可用」的 toast。
- **真实桥接页**：`status` / `/api/session` / `/api/qr.png` 约每 1.6 秒刷新。只有状态签名变化时才重绘；签名包含**完整 QR data URL**（不是长度），因为二维码轮换后 PNG 字节数可能相同。
- **真实消息页**：`realBridgeChats()` 每 2 秒轮询；点开会话后读取 `/api/messages?chat=…`；发送时 POST `/api/send`。`linked=false` 时页面文案明确写桥内回放 / `not connected`，并显示桥返回的错误。
- **缓存与 outbox**：`realBridgeChats/Messages` 成功时写 `DomainStore` 快照；桥回环失败而本地有快照时返回 `cached:true` 与 `syncedAt`。发送失败后 H5 调 `realOutboxAdd`（相同 jid+body queued 只留一条）；`realOutboxRetry` 重新 POST `/api/send`，失败则 attempts+1 并保留 queued；成功才 sent。**只有手动重试，尚无自动 flush / ACK 映射。**
- 启动方式：用户在「我的」点真实入口 → `NATIVE.startRealBridge()` → `BridgeService.start()` → 前台通知 → `WaNative.setStoreKey` → `WaNative.start`。**不会在 App 冷启动时自动启动桥。**

### v0.3.2 验收摘要（详细：[V0.3.2-TOPBAR.md](./V0.3.2-TOPBAR.md)）

- 从 v0.3.1 (code 5) 覆盖到 v0.3.2 (code 6)；`dumpsys package` 显示 `versionCode=6 versionName=0.3.2`；同签名；logcat 无 FATAL。
- WebView CDP 实测：`html=native-shell`、`.status` computed `display:none`、`env=45`、`topbarTop=0 / bottom=107`、`bannerTop=112`（不重叠）；切换 Me tab 后 `paddingTop=45px`。
- 截图 [43](../screenshots/43-apk-v032-single-top.png) 顶部不再有 15:40 / 5G 模拟状态栏；只剩（模拟器隐藏的）系统状态栏安全区 45px。真机由系统状态栏占据该区。
- H5 QA 56 条断言通过；截图总数 45。

### v0.3.1 验收摘要（详细：[V0.3.1-DOMAIN-STORE.md](./V0.3.1-DOMAIN-STORE.md)）

- 从 v0.3.0 (code 4) 覆盖到 v0.3.1 (code 5)；`dumpsys package` 显示 `versionCode=5 versionName=0.3.1`；同签名；logcat 无 FATAL。
- `ctomall_domain.db` 经 `adb pull` + `node:sqlite` 查询：`chats=3`、`messages=4`（2 条 status=read、2 条空）；`outbox` 发送 `QA outbox test` 后 1 行 queued attempts=0；点重试后 attempts=1；强杀重启后仍 1 行 attempts=1。
- 阻断回环 8788 后点刷新，页面显示「桥暂不可用，正在显示本地缓存 · 同步于 …」并仍显示消息与待发队列（截图 41）；移除规则后恢复实时。
- 重复发送同一文本（仍 `not connected`），outbox 仍为 1 行、attempts 仍 1（幂等入队）。
- 仍未扫码登录；没有成功发送 / ACK / 历史同步 / 真实 AI；截图 38–42。

### v0.3 验收摘要（详细：[V0.3-BRIDGE-INBOX.md](./V0.3-BRIDGE-INBOX.md)）

- 从 v0.2.0 (code 3) 覆盖到 v0.3.0 (code 4)；`dumpsys package` 显示 `versionCode=4 versionName=0.3.0`；同签名；logcat 无 FATAL。
- `POST /api/demo/seed` → `{"chats":3,"messages":6,"ok":true}`；App「真实消息（桥内）」显示 3 个会话（阿哲 4 条 / 妈妈 1 条 / 设计组 1 条）；线程显示四条交替气泡，时间来自桥时间戳。
- 在线程里发送 `QA bridge test` → `发送失败：HTTP 400: {"error":"not connected"}`；草稿保留，没有假气泡。成功发送尚待扫码登录。
- `/api/session`：`status=idle, hasQr=false, linked=false, storeKind=sqlite, storeMode=encrypted`（本轮未开 relay）。

### v0.2 验收摘要（详细：[V0.2-BRIDGE.md](./V0.2-BRIDGE.md)）

- Android 16 x86_64 模拟器；真实桥版本 `glassbridge 0.1.0 (android x86_64)`；桥日志 `companion session ready` → `qr received (239 chars)`。
- `/api/session` → `status=qr, hasQr=true, linked=false, storeKind=sqlite, storeMode=encrypted`；`/api/qr.png` 的真实二维码显示在 App（截图 32）。
- 约 28 秒后 `/api/qr.png` 字节 hash 变化，App 重绘；截图 32 是最终一次构建的二维码（已轮换失效）。
- **没有扫码**：没有可用的真实测试账号，故 `linked=false`；不宣称已登录或已接通真实会话。

## 4. 在线更新（GitHub OTA）

### 用户侧

- **自动检查**：App 启动约 2.2 秒后后台静默请求 `update.json`；发现 `versionCode > 当前` 时弹「发现新版本」。
- **手动检查**：底部「我的」→ 应用 →「检查更新」。已是最新版时 toast「已是最新版本 v…」；网络不可达时有错误对话框，不假装成功。
- **更新对话框**：标题「发现新版本 v…」，正文是 release notes、当前 → 最新版本、安装包大小，按钮「立即更新 / 稍后」。
- **下载**：ProgressDialog 显示进度；只允许 HTTPS，最多 6 次重定向；下载到 app-specific 外部目录 `Android/data/com.ctomall.ai/files/update-<versionCode>.apk`。**必须**通过清单的 SHA-256 校验；不一致会删除临时文件并报错。
- **安装**：`ApkProvider`（无 AndroidX 的 ContentProvider，仅提供私有更新目录的 `update*.apk`）通过 `content://com.ctomall.ai.apk/...` 交给系统安装器，`grantUriPermissions` + `ClipData`。
- **未知来源授权**：Android 8+ 若未允许「安装未知应用」，会先打开系统授权页；授权完成回到 App 时 `onResume` 会自动继续安装已下载的包。
- **清单地址**已烧录在 `Updater.UPDATE_URL`：`https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json`。`latest` 指向 GitHub 最新非草稿、非预发布 Release；清单与 APK 都是 Release 资产。

### 清单格式（v0.3.6）

```json
{
  "versionCode": 10,
  "versionName": "0.3.6",
  "size": 9688386,
  "sha256": "777a13468aaf3a637a5a98b05c6f93f744e33973081a691df2c36cdc7ccce472",
  "apkUrl": "https://github.com/ctomall/ctomall-ai/releases/download/v0.3.6/CtomallAI-v0.3.6.apk",
  "notes": "v0.3.6：whatsapp-rust 从旧 git 基线升级并锁定 0.9.0（glassbridge 0.2.0）；重新构建 arm64/x86_64 .so；未登录真实验证。",
  "publishedAt": "…"
}
```

### 已验证的 OTA

- v0.1.0 检查线上 latest → toast「已是最新版本 v0.1.0」；之后临时发布 v0.1.1（versionCode 2，内容同 v0.1.0）→ 发现更新 → 立即更新 → 下载 → 校验 → 系统安装器 → Update → `dumpsys` 显示 versionCode 2 / 0.1.1 → 重开 banner。临时 Release / tag 验证后撤下（截图 28 / 29 / 30）。
- 测试期间新 Release 资产刚替换时曾出现一次短暂 HTTP 404，手动重试即成功；自动检查失败时静默不打扰。
- v0.2.0、v0.3.0、v0.3.1、v0.3.2、v0.3.3、v0.3.4、v0.3.5、v0.3.6 依次通过 GitHub Release 发布；Latest 清单与 APK 均从 `releases/latest/download/...` 实际下载校验过。

### 发布下一个版本（一步一版本）

1. 更新 H5 / Android 代码与 `CHANGELOG.md`，`VersionCode` +1、`VersionName` 按语义化版本递增；**current=10 / 0.3.6**；
2. 构建：
   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File android\build.ps1 -VersionCode 11 -VersionName 0.3.7 -Notes "这一版改了什么"
   ```
3. 产物 `release/CtomallAI-v0.3.7.apk` 与 `android/build/last-build.json`（version / size / sha256）会产生；
4. 运行 `powershell -NoProfile -ExecutionPolicy Bypass -File tools\publish-android.ps1 -Tag v0.3.7`：脚本写 `update.json` 并提交推送，创建 / 更新 GitHub Release，上传 APK 与 update.json；
5. 旧版 App 下次启动（或手动点检查更新）读取 latest 清单 → 下载校验 → 安装。**签名密钥必须保持不变**：`android/signing/ctomall-ai-release.jks` 与 `keystore.properties` 不进 git（`.gitignore`），请单独保管并备份；丢失后无法对已安装用户做覆盖升级。

## 5. 从源码构建

不需要 Gradle / AndroidX / npm；只需要 Windows PowerShell、JDK 17（`JAVA_HOME`）、Android SDK（`ANDROID_HOME`，build-tools 36.0.0 与 platforms/android-36）。

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File android\build.ps1 -VersionCode 10 -VersionName 0.3.6 -Notes "v0.3.6…"
```

工程结构：

```
android/
├── AndroidManifest.xml            包名 / 版本 / 权限 / networkSecurityConfig / BridgeService
├── build.ps1                      aapt2 → javac → d8 → 打 zip（含 jniLibs）→ zip 路径修正 → zipalign → apksigner
├── java/com/ctomall/ai/
│   ├── MainActivity.java          WebView、沉浸式全屏、返回键桥、更新、NativeBridge（JNI / 回环 API）
│   ├── BridgeService.java         v0.2 真实桥前台服务（dataSync）
│   ├── DomainStore.java           v0.3.1 SQLite：chats / messages 缓存 + 持久 outbox
│   ├── Updater.java               HTTPS 清单获取、重定向、下载、SHA-256、未知来源授权、install intent
│   └── ApkProvider.java           仅提供私有更新目录 update*.apk 的 ContentProvider
├── java/com/glass/chat/           JNI 原包名：WaNative.java / StoreKey.java / ui/BridgeApi.java
├── jniLibs/arm64-v8a/libglassbridge.so  真实 whatsapp-rust 内嵌桥（7.93 MB）
├── jniLibs/x86_64/libglassbridge.so      同上 x86_64（9.66 MB；模拟器用）
├── res/xml/network_security_config.xml 只对 127.0.0.1 / localhost 放行明文 HTTP
├── res/                           strings / colors / style / mipmap-xxxhdpi 图标
├── assets/www/                    build 时从仓库根 index.html + assets 复制（gitignore）
├── signing/                       本地发布签名密钥（gitignore；勿上传）
└── build/                         构建中间产物（gitignore）
```

构建脚本的细节（都是踩过的坑）：

- **aapt2 在 Windows 上会把 assets 的路径写成反斜杠**（例如 `assets/www\index.html`）；WebView 的 `file:///android_asset/www/index.html` 因此得到 `ERR_FILE_NOT_FOUND`。`tools/fix-zip-paths.mjs` 在 APK 打好之后只改 local / central header 的文件名字节（反斜杠 → 正斜杠，长度不变），保留原有压缩方式与 `resources.arsc` 的 stored + 4 字节对齐，再 zipalign。**不要用 .NET ZipArchive 解压重压全部条目**——那会把 `resources.arsc` 压缩，Android 15 安装会报 `requires resources.arsc ... stored uncompressed`。
- **JNI 库必须用 `android:extractNativeLibs="true"`**；本轮从 `jniLibs/<abi>/libglassbridge.so` 以 `lib/<abi>/…` 压入；`d8` 只编译 Java，不打包 .so，别忘在 `classes.dex` 后追加 zip entry。
- **Android 9+ 默认禁明文 HTTP**，`BridgeApi` 访问 `http://127.0.0.1:8788` 会报 `Cleartext HTTP traffic to 127.0.0.1 not permitted`。不要全局打开 `usesCleartextTraffic`；用 `networkSecurityConfig` 只放行 loopback。
- 真实桥首次握手在模拟器上需要网络可达 `g.whatsapp.net:443`；若 native socket 无法直连，见第 2 节 QA relay（不编进 APK）。
- 沉浸式必须在 `setContentView` 之后调用 `getWindow().getInsetsController()`；在 `onCreate` 最开头调用会在 Android 16 触发 `DecorView` NPE。
- 构建脚本包含中文，必须保存为 **UTF-8 with BOM**，否则 Windows PowerShell 5 会按 ANSI 解析而报语法错误。文档 / H5 非 BOM UTF-8 请用 Node fs / apply_patch 编辑，别用 PowerShell 5 的 Get-Content/Set-Content 重写。
- 目前只带一个 xxxhdpi mipmap 图标；launcher 会缩放。

## 6. 验收记录

### v0.3.6（当前）

- `aapt2 dump badging`：`versionCode='10' versionName='0.3.6'`，minSdk 26 / targetSdk 35；`apksigner verify` v2/v3 true，签名证书与 v0.3.5 相同。
- 覆盖安装自 v0.3.5（code 9）；logcat 无 FATAL；H5 QA 56 条断言通过；总截图 106（APK 80，含 Compose 预览 22 张 + 主包候选 5 张 + 正式 1 张 + old-updater QA 3 张 + v0.4.1 3 张 + v0.4.2 视觉还原 4 张 + v0.4.3 视觉收尾 5 张 + v0.4.4 搜索 2 张）。
- 依赖：`whatsapp-rust` / sqlite-storage / tokio-transport / ureq-http-client 全为 crates.io 0.9.0；`cargo ndk -t x86_64 check` 通过（4m17s）；release 双 ABI 构建 exit 0（glassbridge 0.2.0）。新 .so：arm64 8,599,752 `fc88c9d8…`；x86_64 10,565,768 `e43e67b3…`。
- 运行时：`getBridgeVersion()` → `glassbridge 0.2.0 (android x86_64)`；`realBridgeSession()` status=idle, linked=false, hasQr=false, storeMode=encrypted, storeBytes=4096, chats=3, messages=6, net=tcp ok；旧 0.1.0 加密 store 仍可读。
- 真实消息页 3 个 seed 会话；阿哲线程 4 条消息无报错；未登录 `/api/send` 仍返回 not connected。截图 57–58。
- **0.9.0 真实 QR 生成已重验（状态 qr, hasQr=true, QR 229,206 字符，截图 59），但未扫码登录 / 无真实历史 / 收发 / ACK**；arm64 只编译未真机运行；真实账号仍 blocked。

### v0.3.5（上一版）

- `aapt2 dump badging`：`versionCode='9' versionName='0.3.5'`，minSdk 26 / targetSdk 35；`apksigner verify` v2/v3 true，签名证书与 v0.3.4 相同。
- 覆盖安装自 v0.3.4（code 8）；logcat 无 FATAL；H5 QA 56 条断言通过；总截图 58（APK 32）。
- 升级前 prefs（v0.3.4）有明文 `apiKey`、无 cipher；启动后调用 `aiConfigGet` 自动迁移，再拉 XML：`hasPlainApiKey=false`、`hasCipher=true`、`hasIv=true`、`plaintextPresent=false`；`keyStorage=android-keystore-aes-gcm`。
- Mock model 加 Bearer 校验后：日志 `auth=Bearer present` → `source=m:mock-in-2`；生成回执 pending（`ai-1797695513954-400844`，qa-mock，127.0.0.1:8791，阿哲，evidence 1，duration 87ms）。
- 拒绝 → DB `decision=rejected`；批准 → `decision=approved, outbox_id=c325fed5…`，outbox 最终 `read, bridge_msg_id=mock-out-1-1797695532455`。
- QA 注入 `BADJSON` → mock model 返回 `not valid json` → 错误卡 + `decision=error` 回执；DB 共 4 条。强杀重启后 `aiConfigGet` 仍 hasKey=true、`aiReceiptList(10).count=4`。截图 54–56。
- **仍无真实模型 provider key；qa-mock 不是 DeepSeek 推理；真实账号未登录（linked=false）。**

### v0.3.4（上一版）

- `aapt2 dump badging`：`versionCode='8' versionName='0.3.4'`，minSdk 26 / targetSdk 35；`apksigner verify` v2/v3 true，签名证书与 v0.3.3 相同。
- 覆盖安装自 v0.3.3（code 7）；logcat 无 FATAL；H5 QA 56 条断言通过，总截图 55（APK 29）。
- QA 配置：通过「真实 AI 网关」sheet 保存 endpoint `http://127.0.0.1:8791/v1/chat/completions` / model `qa-mock` / key；`aiConfigGet` 只回 hasKey=true，不回 key 原文。
- QA Mock 模型（`tools/mock-model.mjs`，host-only，不入 APK）生成草稿：日志 `POST /v1/chat/completions` / `answered with source=m:mock-in-2`；UI 草稿卡含 reply、原文引用 `m:mock-in-2`、risk、qa-mock。
- 批准：mock bridge `/api/send` 成功 → outbox delivered attempts=1 bridge_msg_id=mock-out-1-1797695072062 → 5s 后 read。截图 51。
- 拒绝：messages 仍 5 条，无新 outbox 行；notice 已拒绝未发送。截图 52。
- 修改后批准：textarea 改正文 → 批准，mock `/api/messages` 收到改后文本；outbox delivered bridge_msg_id=mock-out-2-1797695133056 → 之后 read。截图 53。
- **所有 AI 响应来自 qa-mock，不是实际 DeepSeek 推理；没有真实模型 key，真实账号仍未登录。**

### v0.3.3（上一版）

- `aapt2 dump badging`：`versionCode='7' versionName='0.3.3'`，minSdk 26 / targetSdk 35；`apksigner verify` v2/v3 true，签名证书与 v0.3.2 相同。
- 覆盖安装自 v0.3.2（code 6）；DomainStore schema v1→v2 迁移成功（旧 outbox 保留）；logcat 无 FATAL。
- QA Mock 桥（`tools/mock-bridge.mjs`，host only，不入 APK）`linked:true, mock:true`/open：旧 `QA outbox test` 自动 flush 成功 → outbox sent attempts=2 → 开聊天 `/api/messages` 后 → read, bridge_msg_id=mock-out-1-…。
- 新发 `QA ack flow`：1.2s 时 DB `delivered attempts=1 bridge_msg_id=mock-out-2-…`；7.2s 时 `read`（同一 bridge_msg_id）。
- `FAIL cancel test`：mock 400 → queued attempts=1 next_retry≈+15s；约 17.6s 后无手动操作 attempts=2；点移除后 queued 行删除，已 sent/read 行保留。截图 44–48。
- H5 QA 56 条断言全部通过、0 console error；总截图数 50。
- **所有 delivered/read 都来自 QA Mock 桥；真实账号未登录（linked=false），不是真实 WhatsApp 发送 / ACK。**

### v0.3.2（上一版）

- `aapt2 dump badging`：`versionCode='6' versionName='0.3.2'`，minSdk 26 / targetSdk 35；`apksigner verify` v2/v3 true，签名证书与 v0.3.1 相同。
- 覆盖安装自 v0.3.1（code 5）；启动首页、Me tab、真实消息路径均正常；logcat 无 FATAL。
- WebView CDP：`statusDisplay=none`、`env=45`、`topbarTop=0 / bottom=107`、`bannerTop=112`；Me view padding-top=45px。
- 截图 43（单层顶部）；H5 QA 56 条断言通过；总截图数 45。
- 未改真实账号登录 / 发送 / ACK / AI；相关边界同 v0.3.1。

### v0.3.1（上一版）

- `aapt2 dump badging`：`versionCode='5' versionName='0.3.1'`，minSdk 26 / targetSdk 35；`apksigner verify` v2/v3 true，签名证书与 v0.3.0 相同。
- 覆盖安装自 v0.3.0（code 4）；启动、真实消息读路径、失败入队 → 重试 → 强杀重启 → 缓存回退均通过；logcat 无 FATAL。
- `ctomall_domain.db` 经 `adb pull` + `node:sqlite`：`chats=3`、`messages=4`、发送后 `outbox` 1 行 queued attempts=0 → 重试 attempts=1 → 重启仍 1 行 attempts=1；重复发送同文本仍 1 行。
- 阻断回环 8788 后点刷新，页面显示本地缓存提示与 4 条缓存消息（截图 41）；移除规则后恢复实时。
- H5 QA 56 条断言全部通过、0 console error；截图 38–42；总截图数 44。
- 未做：真实登录 / history sync / 成功发送 / 实时 ACK / 自动 flush / ACK 映射 / 真实 AI / 实体 arm64 手机；无 Compose。

### v0.3.0（上一版）

- `aapt2 dump badging`：`versionCode='4' versionName='0.3.0'`，minSdk 26 / targetSdk 35；`apksigner verify` v2/v3 true，签名证书与 v0.2.0 相同。
- 覆盖安装自 v0.2.0（code 3）；启动、Me tab、真实消息空状态 → 桥内 seed 列表 → 线程 → send 错误提示流程通过；logcat 无 FATAL。
- `/api/demo/seed` → `{"chats":3,"messages":6,"ok":true}`；App 读到 `/api/chats` 的 3 个会话与 `/api/messages` 的 4 条线程消息（截图 34–36）。
- 发送 `QA bridge test` → UI 显示 `发送失败：HTTP 400: {"error":"not connected"}`（截图 37）；没有伪造气泡。**未扫码登录，无实时 ACK 验证。**
- 浏览器 H5：56 条断言全部通过（`docs/QA.md`），0 console error，390×844 与 375×667 无横向溢出。
- 未做：真实登录 / history sync / 成功发送 / ACK / outbox / Domain Store / 真实 AI / 实体 arm64 手机；无 Compose。

### v0.2.0

- 真实桥版本 `glassbridge 0.1.0 (android x86_64)`；`/api/session` 从 `idle` 到 `qr, hasQr=true, linked=false`；`companion session ready` → `qr received (239 chars)`；真实 QR 显示并在约 28 秒后随轮换变化（截图 32，旧设备）。详见 [V0.2-BRIDGE.md](./V0.2-BRIDGE.md)。
- 覆盖安装自 v0.1.1 (code 2) 到 v0.2.0 (code 3)；同签名；无 FATAL。

### v0.1.0 / OTA 历史验证

- `0.1.0 (1)`，349,274 bytes；`aapt2` / `apksigner` 通过；模拟器启动、截图、AI tab、返回键、手动检查更新均通过。
- v0.1.0 → 临时 v0.1.1 的完整 OTA 链路（发现 → 下载 → 校验 → 系统安装器 → 升级）通过；截图 28 / 29 / 30。

## 7. 下一版（路线）

`v0.3.6` 已将 whatsapp-rust 升到 0.9.0（glassbridge 0.2.0），并验证可装载 / 读旧加密 store / seed 读路径 / 真实 QR 生成（QA relay，未扫码）。接下来：

1. 用专用测试号扫码（`linked=true`）完成 0.9.0 的配对后验收：历史同步、真实收发、真实 ACK、断线恢复；目前 0.9.0 已验证 QR 生成 / 装载 / seed 读路径，未扫码。
2. 用可靠的模型网关 / key 重跑生成 → 证据 → 修改 / 拒绝 / 批准 → ACK，记录真实模型输出、JSON 合规与失败项；验证真实 401/429/超时；评估 Keystore 用户认证与回执导出 / 删除策略。
3. 处理 0.9.0 历史 / 媒体 / 回执回归与系统级网络回调 / 后台重试。
4. 接断开 / 重新配对 / 退出清理；用 Compose 原生 UI 替换 WebView；保留同一签名、versionCode 递增与 GitHub OTA 通道。

注意：真实桥的凭据 / 数据库只在本机；当前没有多坐席云端桥。发布前务必重新完成非官方协议合规与账号风险提示。
