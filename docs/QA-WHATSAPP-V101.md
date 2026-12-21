# Ctomall AI v1.0.1-compose QA（自动旧历史迁移）

- 包：`com.ctomall.ai` · code **53** · `1.0.1-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.0.1-compose.apk` · **69,407,154 bytes** · SHA-256 `21bbb4038d061cc7c9c9202ef0301b8abdee6b17297cede71794ae841e052ab2`
- 签名：与 v1.0.0/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.0.0-compose（code52）；本版只解决升级历史迁移，不把未验证的入站/READ 当完成。

## v1.0.1 改动

- APK 内嵌 MIT 旧 whatsbridge（真实新桥）外，再加入旧 `libglassbridge.so`（x86_64 10,565,768B + arm64 8,599,752B）与 `com.glass.chat.WaNative/StoreKey`，**仅用于首次升级从旧本地 API 导出历史**。
- 新增 `com.ctomall.ai.LegacyExportService`，独立进程 `:legacyexport`：
  - 仅当无 `ctomall_seed_v1.json`/`ctomall_cache_v1.json` 且存在旧 `glass.db` 时触发一次；
  - `StoreKey.hex(context)` 从 Android Keystore 解包旧数据密钥 → `WaNative.start(filesDir, 8791)` → 轮询本机 `http://127.0.0.1:8791/api/chats`、`/api/messages`（15s 内）→ 读取 `compose_chat_names` 补会话名 → 组装 `ctomall_seed_v1.json`（6 chats/43 msgs 实测）→ 写临时文件 rename → **杀 helper 进程停止旧桥**。
  - Manifest 加 `usesCleartextTraffic=true`（仅本机旧 API）及 `FOREGROUND_SERVICE`/`FOREGROUND_SERVICE_DATA_SYNC` 权限、`:legacyexport` service。
- 主桥 `WuppWhatsAppBridge.start()`：
  - `ensureLegacyExportAndWait()` 现只启动 helper 并在后台 `CoroutineScope` 轮询 seed（最长 180s），**不阻塞** MIT 桥启动；
  - `loadSeedIfPresent()` 支持合并：即使实时事件已产生 chats，也能把 seed 中尚未见到的会话/消息加入，再发 `ChatsReplaced`/`MessagesReplaced`；避免旧桥慢时首启 UI 空白。
  - `ensureSessionMigration()` 保持 v1.0.0 修复（`wa_mobile.db` + WAL/SHM → `wa_rust.db`）。
- 版本号：`versionCode 53 / versionName 1.0.1-compose`（`-Pproto=true` 仍保留 0.1.0-webproto 原型包）。

## 实测（5554 真实账号，已安装 code52/v1.0.0）

1. 备份并从 5554 删除 `ctomall_seed_v1.json`、`ctomall_cache_v1.json`、`.legacy_export_attempted`；**保留** `glass.db`+WAL/SHM、`wa_mobile.db`+WAL/SHM、`shared_prefs/shell.xml`、Android Keystore。安装 v1.0.1 code53（同签名覆盖，未清数据）。
2. 首启自动流程日志（2026-12-21 09:22）：
   - `WuppBridge: starting legacy export helper`
   - `LegacyExport: starting legacy native bridge on port 8791` → `legacy start=started:8791` → `legacy export OK chats=6 messages=43`
   - `WuppBridge: legacy export seed appeared bytes=7849; loading` → `cache loaded from=ctomall_seed_v1.json chats=6 messages=43`
   - MIT 桥 `ENGINE_READY len=97` → `CONNECTED loggedIn=true deviceSlot=35` → `CONNECTION_STATE`
   - **UI 自动显示 6 个会话**：`ctomall-well`、`Ctomall`（含 1111）、`Ctomall`（你好测试）、阿哲、妈妈、设计组。无 root seed 注入。
   - 旧桥 helper native start 时间不稳定（observed 0.8s–36s）；异步 watcher 避免了阻塞首启。
3. 发送回归：打开测试群，输入并发送 `v1.0.1 test 0925` → cache `chats=6 messages=44`、该消息 `status=delivered`，logcat `RECEIPT len=248/244`；force-stop 重启 → `cache loaded chats=6 messages=44`、首页顶部 `Ctomall · 09:23 · v1.0.1 test 0925`、native 再次 `CONNECTED loggedIn=true`。截图 `screenshots/v101-5554-after-autoexport.png`。
4. `:waweb:testDebugUnitTest`：**5/5** 通过。

## 已知限制 / 尚未验证

- **真实对方新入站文本进 UI、READ 回执仍未验证**；首启 5554 的 15 条被跳过的 `MESSAGE_UPSERT` payload 原因未取到（之后未重放）。本版未声称修复。
- 自动历史导出只适用于**从含 `glass.db`+旧 Keystore 的旧 app 直接升级**；v1.0.0 用户已无旧桥/无旧导出，仍依赖已有 seed/cache 或此机制只在首次升级触发。如果旧桥 helper 启动失败/超时，marker `.legacy_export_attempted` 会阻止后续自动重试（需清 marker 或后续改进重试）。
- 自动导出包含旧 app 本地所有会话（包括旧 QA seed 阿哲/妈妈/设计组）；不筛除演示会话。
- 新用户真实 QR 实际扫描配对仍未完整验证；少量原型 demo 控件/文案仍可能露出；arm64 未真机运行；未重跑旧 iOS 风格 UI 的 36 项/矩阵/性能/TalkBack；独立第三方客户端。
- v1.0.0→v1.0.1 没有内置 OTA 更新器（v1.0.0 WA Web UI 未实现更新页）；v0.8.17 旧 app 的 OTA 页可升级到 latest（v1.0.1）——发布后实测补记。v1.0.1 已发布的用户后续版本需要下载/安装（或后续补 OTA）。

## 发布后 OTA 实测（5564，2026-12-21）

- GitHub latest：`v1.0.1-compose`（code53，69,407,154 bytes，SHA `21bbb4038d061cc7c9c9202ef0301b8abdee6b17297cede71794ae841e052ab2`）；线上 update.json 已核对一致。
- 隔离 5564（glass-smoke，fresh）安装官方 `CtomallAI-v0.8.17-compose.apk` → 旧 app OTA 页显示 `发现新版本 1.0.1-compose / 当前 0.8.17-compose · code 51` → 一键升级 → 系统安装器 Update → 安装 code53 → Open。
- 新 app（`com.ctomall.ai/com.ctomall.waweb.MainActivity`）显示 `Ctomall AI | Link Ctomall AI | … | Scan this QR code with WhatsApp → Linked devices`，日志 `migrated legacy wa_mobile.db…`（旧 app 测试中产生的空库）、`starting legacy export helper`、`ENGINE_READY`、`QR`；无旧真实账号数据故进入真实 QR 关联页（预期）。截图 `screenshots/v101-ota-after-upgrade.png`。
- 说明：v1.0.0 的 WA Web UI 没有内置更新页，v1.0.0→v1.0.1 需手动安装；旧 v0.8.17 的 OTA 页可直达 latest v1.0.1（已实测）。自动历史导出需真实旧 `glass.db`+Keystore，在 5554 已实测（此处 5564 fresh 无旧数据）。
