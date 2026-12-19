# Ctomall AI · 24 轮结束状态 / 待用户输入

## 当前交付（线上 latest）

- **v0.4.1-compose (code 25)** · applicationId `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v0.4.1-compose.apk` · 32,855,668 bytes · SHA-256 `50d4812520900860ef79d619592cbea6d350a00d05a33417f01d9d2c9fb07a3e`
- GitHub Release：`v0.4.1-compose`（latest，非预发布；APK + update.json）；`update.json` = versionCode 25 / 0.4.1-compose / size 32,855,668 / sha256 `50d48125…`
- 主 OTA 已由 WebView v0.3.6 切到 Compose 原生主客户端；旧 v0.3.6 已真实经 GitHub latest → 下载 → 系统 installer → App installed 升级到 v0.4.0-compose（截图 90–92）；v0.4.1 在此基础收紧 cleartext 仅 loopback + allowBackup=false，并回归 AI QA Mock / GitHub OTA。
- 总截图 95；最新文档：`docs/V0.4.1-COMPOSE-HARDENING.md`、`docs/V0.4.0-COMPOSE-RELEASE.md`、`docs/V0.4.0-COMPOSE-OTA-UPGRADE.md`。
- 当前无 mock / relay / adb forward / reverse 残留；主包已 force-stop。

## 已完成的工程项

- 消息 / 线程 / 发送 / 本地缓存回退 / outbox 自动退避（15/30/60/120/300s，attempts≥5 停）/ 手动重试 / 移除 / ACK→outbox delivered→read 映射 / 发送回执。
- AI 审阅：OpenAI 兼容网关、上下文 last 10 messages / last 3 incoming sources、证据校验 / risk、可编辑草稿、拒绝 / 批准并发送（AI 无发送权限）、AI 运行回执 pending/approved/rejected/error + outboxId；仅 QA Mock 模型验证。
- Android Keystore AES-GCM API key；预览 / 旧 main alias 迁移；旧 ai_gateway / DomainStore cache / outbox 一次性迁移（best-effort）。
- 内嵌 whatsapp-rust 0.9.0（glassbridge 0.2.0）两 ABI `.so` + BridgeService + WaNative / StoreKey；可手动启动桥；真实 QR 生成并在 Compose 中显示（QA-only relay + NAT）；**未扫码**。
- Compose 主客户端与 GitHub 主 OTA：同包名/同签名/versionCode 递增；旧 WebView→主 latest→installer→Compose 端到端补测通过。
- 安全：cleartext 仅 `127.0.0.1`/`localhost`，其余明文 HTTP 默认禁止；`allowBackup=false`；Android Keystore 保存 AI key。

## 仍未完成 / 需要用户提供

1. **v0.4 真实账号验证（blocked）**：需要用户提供**专用测试 WhatsApp 号**，并在 `v0.4.1-compose` 的我的页启动内嵌桥后用手机 WhatsApp 扫描真实二维码（`linked=true`）。尚未验证：真实历史同步、真实文本收发、真实 ACK、断线重连、失败项记录。当前 `linked=false`，3 个会话是旧 bridge seed / 回放，不是真实 WhatsApp；QR 只在 QA relay 下生成过、未扫码。
2. **真实 AI 闭环（real-ai blocked）**：需要真实 provider key（DeepSeek 或 OpenAI 兼容 endpoint + model + key）；无可用环境 key。尚未验证真实模型质量 / 超时 / 成本 / 证据引用。现有 QA Mock 结果不等于真实推理。
3. 真实账号通过后仍需：真实历史 / 收发 / ACK / 断线重连的回归与失败记录；arm64 真机运行；QR relay 以外的正常网络直连验证；外部明文 HTTP 拒绝实测（配置已写但未测）。

## 不要误读

- `v0.4.0-compose` / `v0.4.1-compose` 上线主 OTA 只是**客户端替换完成**，不是 v0.4 真实账号验证通过。
- seed / 回放 / QA Mock 的 delivered/read、AI 草稿、运行回执都不是真实 WhatsApp / 真实模型证据。
- 旧数据迁移为 best-effort：失败仍置 flag 不重试；Compose 仍用 SharedPreferences 投影而非统一 DomainStore；旧 outbox 全是 read 回执，无 queued 迁移。
