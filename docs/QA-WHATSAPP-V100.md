# Ctomall AI v1.0.0-compose QA 与已知限制（2026-12-21）

- 包：`com.ctomall.ai` · `versionCode 52` · `versionName 1.0.0-compose` · label `Ctomall AI`
- APK：`release/CtomallAI-v1.0.0-compose.apk` · **50,237,527 bytes** · SHA-256 `3b2fee4b1c810bad628683685b2204fcb04d37aaec1ade8d3a9ecfcb5919b1f9`
- 签名：与 v0.8.17-compose 相同 release 证书 SHA-256 `f6163de8add6e07da70f95dd6f187d0ad96a2a81285f1825fb6cc1c91d6a78a3`（同包覆盖升级前提）
- 双 ABI：zip 内含 `lib/x86_64/libwhatsbridge_rs.so`（19,410,552B）与 `lib/arm64-v8a/libwhatsbridge_rs.so`（16,797,040B）；MIT whatsbridge_rs（Wupp `731dc646…` 快照）+ whatsapp-rust rev `d1e0791…`，许可/补丁见 `third_party/wupp-rustbridge-MIT/`。
- 设备：隔离 AVD `glassx-smoke`（emulator-5564，x86_64，1080×2400/420dpi/Android 16）。5554 真实账号在发布后升级；测试期间未清 5554 数据。

## 自动/单元验证

- `gradlew :waweb:testDebugUnitTest`：**5 tests, 0 failures, 0 errors**（WebClientStore：发送 accepted 不等于送达、回执单调、发送拒绝→Failed、未读/已读、删除重算等）。
- 原型 demo QA（前序原型构建）：`qa-waweb-v010.ps1` 25/25（演示桥，非真实账号；记录在 `docs/WEBPROTO-QA-V010.md`）。
- 未重跑旧 Ctomall v0.8.17 的 36 项 iOS 风格 QA（v1.0.0 UI 已切换为 WA Web 原生界面，旧 UI 的断言不适用）；最终 release 进行下列真实桥/迁移/OTA 验证。

## 最终 release 实测

### 1) Fresh 安装：真实 QR（最终 APK b4027295…f2ea）

`adb install release/CtomallAI-v1.0.0-compose.apk` → `pm clear` → 启动 `com.ctomall.ai/com.ctomall.waweb.MainActivity`：
- 日志：`WuppBridge: fresh install: companion config created for QR pairing` → `ENGINE_READY` → `native event QR len=250`（约 1s）
- UI：`Ctomall AI | Link Ctomall AI | Link this device to sync your chats. | Scan this QR code with WhatsApp → Linked devices | Refresh QR | 1 Open WhatsApp on your phone …`
- 截图：`screenshots/v100-release-final-qr.png`（真实二维码已显示，不再是 “Waiting…”）
- 说明：companion 模式下成功出 QR；**未实际用手机扫描该 QR 完成新设备配对**。

### 2) 旧数据迁移（release com.ctomall.ai，隔离 5564）

只注入旧 v0.8.17 的 `wa_mobile.db` + `phone_id` + 迁移 seed（不放 `wa_rust.db`/companion config）；首次需删除测试中先启动产生的空 `wa_rust.db*` 后重启（真实同包升级旧 app 无 wa_rust.db，不走这一步）：
- 日志：`migrated legacy wa_mobile.db to wa_rust.db + companion config` → `cache loaded from=ctomall_seed_v1.json chats=7 messages=43` → `ENGINE_READY`
- UI：`Ctomall AI` 首页显示 `ctomall-well`、`Ctomall 测试群`、`Ctomall`、`阿哲`、`妈妈`、`设计组`（+自测）与历史摘要；截图 `screenshots/v100-release-migrated.png`
- 迁移后未重新扫码即恢复真实登录（旧 DB 快照）。

### 3) 真实发送 → Delivered（真实测试群）

- 在隔离 5564 真实 UI 打开已有测试群 `120363432714286222@g.us`（历史含 “Phase 0 real group message test 2026-12-20”/“1111”），发送 `Ctomall bridge test 08-12`：
  - 修复 companion 模式 `isConnected()` 常为 false 的 gate（loggedIn 后最多等 8s，仍 false 继续尝试 native send）。
  - cache 中该消息 `status=delivered`；UI 绿色气泡 **双勾**；截图 `screenshots/waweb-group-test-sent-round35.png`。
  - 未观察到 READ；未向陌生联系人群发（仅该已有测试群 + own-JID 自测）。
- 5554 旧 glassbridge 与新桥同设备身份会争抢 socket；测试期间临时 force-stop 5554，测试后重启 14 秒恢复 `linked/open`、6 会话/43 条、v0.8.17、数据未变。

### 4) 持久化/重启

- 真实 UI 发送 `Persist test 08-02` → cache 43→46→修空正文 stub 后 `cache loaded ... messages=44`；force-stop 重启后首页摘要仍显示 `Persist test 08-02 · 07:54`；截图 `screenshots/waweb-persisted-round33.png`。
- cache 文件 app-private `filesDir/ctomall_cache_v1.json`；启动优先于 seed。

## 已知限制 / 未验证（重要）

1. **真实对方实时入站文本**进 UI 未完成端到端验证（原生日志有实时 RECEIPT、retry receipt、MESSAGE_UPSERT，但未确认一条可显示的新入站文本由对方发出并进入 UI）。
2. **READ（已读）回执**未观察到；已实测 Delivered。
3. **新用户 QR 实际扫描配对**未完成；仅验证真实 QR 生成/显示与 captions（companion 模式）。
4. 少量原型文案/演示控件（DemoControlsSheet、Explore demo chats 等在真实模式仍可能存在，Banner 已隐藏）；中英文品牌标题已改为 Ctomall AI。
5. 旧 v0.8.17 的 iOS 风格 UI 在 v1.0.0 被 WA Web 原生界面替换；无旧 iOS 风格 QA 矩阵重跑。
6. 不支持/未验证：TalkBack 逐句朗读、性能基准、真机 GPU/耗电/Android 8–11/arm64 真机运行（arm64 仅构建+ELF 校验），媒体/语音/通话等原型未实现。
7. 真实账号测试只针对已有测试群与 own-JID；真实联系人/群未发送。旧 `glassbridge .so` 仍不在新 APK 中。
8. 独立第三方客户端，不是 WhatsApp 官方产品；MIT 许可文本/补丁见 `third_party/wupp-rustbridge-MIT/`。

## OTA （发布后填写）

### 2026-12-21 最终 OTA / 5554 升级实测

- **v1.0.0-compose 已发布为 GitHub latest**；`update.json`（versionCode 52 / size 50,237,527 / SHA `3b2fee4b1c810bad628683685b2204fcb04d37aaec1ade8d3a9ecfcb5919b1f9`）线上可读。release 资产经多次修复重传（最初 b402…，加 WAL 迁移修复 d56b…，加 skipped-message 诊断日志 3b2f…）；最终安装与线上资产均为 **3b2fee4b…19b1f9**。
- **隔离 5564 OTA 安装链**：装官方 v0.8.17-compose → 旧 app「我 → 更新、缓存与诊断 → 在线升级」显示 `发现新版本 1.0.0-compose / 当前 0.8.17-compose · code 51` → 一键升级 → 系统安装器 Update → 安装 code52。截图 `screenshots/v100-ota-old-available.png`、`v100-ota-installer.png`、`v100-ota-after-upgrade.png`。该次首次升级后因测试注入的 legacy DB 只有主文件/不一致，迁移后 native 出 QR 未登录；随后用 **5554 停止状态的一致 `wa_mobile.db`+`-wal`+`-shm`** 重测 release 迁移成功（`ENGINE_READY len=97`、`CONNECTED loggedIn=true deviceSlot=35`、UI 真实会话）。已修复 `ensureSessionMigration` 同时复制 `-wal`/`-shm` 为 `wa_rust.db-wal/-shm`（修复前只复制 4KB 主文件会丢整个链接会话）。
- **5554 真实在线 OTA**：旧 v0.8.17 → 旧 app OTA 页发现 1.0.0 → 一键升级 → 安装器 → code52 安装成功 → 新 app 启动；native 日志 `CONNECTED loggedIn=true deviceSlot=35 version=2.26.48.5`、`CONNECTION_STATE`、`LID_PN_MAPPINGS`。**注意**：5554 没有 `ctomall_seed_v1.json`，首次打开新 app 因旧桥不重放历史、UI 显示 “No chats found”；以 root 注入从旧 app `/api/chats`+`/api/messages` 导出的干净 seed（6 会话/43 条）后，首页正常显示 `ctomall-well`、`Ctomall` 群、`Ctomall`、`阿哲`、`妈妈`、`设计组`；截图 `screenshots/v100-5554-final-home.png`。**协议会话自动迁移成功；UI 历史不是自动迁移的，需要 seed 导出/导入或后续实现自动导出。**
- 5554 安装的最终版本：`versionCode 52 / versionName 1.0.0-compose`；当前 UI 正常、真实桥 `CONNECTED loggedIn=true`；旧 `/api/session` glassbridge server 已随旧 app 替换消失（预期）。
- 最终 release 同签名证书与 v0.8.17 相同（`f6163de8…d6a78a3`）；同包升级/数据保留已验证。
- **仍存在/未验证**：①首次 5554 升级连接时 15 条 `MESSAGE_UPSERT len=799` 被适配器跳过（当时无诊断日志，怀疑空 body/协议 stub；之后重启不再重放，未确认字段）；真实对方新入站文本进 UI 仍未验证；②READ 未观察（已到 Delivered）；③新用户实际扫码完成配对未验证（真实 QR 显示已验）；④UI 历史 seed 非自动；⑤少量 demo 控件/文案/边缘界面；⑥arm64 未真机运行、未跑旧 iOS 风格 QA/矩阵/性能/TalkBack；独立第三方客户端。

### 2026-12-21 Round38：5554 v1.0.0 release 发送 + 重启持久化

- 5554 已运行 **v1.0.0-compose (code52)** release；在真实 UI 打开既有测试群（`120363432714286222@g.us`，历史 “1111”/“Phase 0 real group message test 2026-12-20”），输入并发送 `Release test 0827`（注意 5554 为 1170×2532 override；等键盘出现 `content-desc=Send` 后点击）。
- 发送后 cache `chats=6 messages=44`，该消息 `chat=120363432714286222@g.us`、`status=delivered`；logcat `native event RECEIPT len=248` ×2；截图 `screenshots/v100-5554-group-sent.png`。
- **force-stop 后重启**：`cache loaded from=ctomall_cache_v1.json chats=6 messages=44` → `ENGINE_READY` → `CONNECTED loggedIn=true deviceSlot=35` → `CONNECTION_STATE`；首页顶部显示 `Ctomall | 08:27 | Release test 0827`（截图 `screenshots/v100-5554-restart.png`），其余会话保留。说明 5554 release 上**发送、Delivered、落盘、重启恢复、重连**全链路工作。
- 仍未观察 READ / 新的真实对方入站文本；未实际扫描新用户 QR；未重跑旧 iOS 风格 UI 的矩阵/性能/TalkBack。
