# Ctomall AI · 当前状态 / 待用户输入（v0.4.4-compose，2026-12-20）

> 本文件替代 v0.4.1 时的 handoff；当前 latest 为 v0.4.4-compose。真实账号 / 真实 AI 仍 blocked。
> 用户确认选择 A（保留 Compose、按 H5 原稿恢复视觉）后，连续发布了 v0.4.2 / v0.4.3 / v0.4.4 三个视觉系列版本。

## 当前交付（线上 latest）

- **v0.4.4-compose (code 28)** · applicationId `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v0.4.4-compose.apk` · 32,872,052 bytes · SHA-256 `db2f9fded44b29e06fd64d9077ee3d339f5f6b0942c1208a58efc9237af239b3`
- GitHub Release：`v0.4.4-compose`（latest，非预发布；APK + update.json）；`update.json` = versionCode 28 / 0.4.4-compose / size 32,872,052 / sha256 `db2f9fde…`
- 主 OTA 已由 WebView v0.3.6 切到 Compose 原生主客户端；旧 v0.3.6 已真实经 GitHub latest → 下载 → 系统 installer → App installed 升级到 v0.4.0-compose（截图 90–92）。
- v0.4.1 安全：cleartext 仅 127.0.0.1/localhost，`allowBackup=false`；v0.4.2 H5 原稿视觉还原；v0.4.3 H5 涂鸦背景 / AI pending badge / 查看会话滚动；v0.4.4 H5 搜索页 + 系统返回键。
- 总截图 **106**（APK 80）；最新文档：
  - `docs/V0.4.4-COMPOSE-H5-SEARCH.md`
  - `docs/V0.4.3-COMPOSE-VISUAL-POLISH.md`
  - `docs/V0.4.2-COMPOSE-H5-VISUAL.md`
  - `docs/V0.4.1-COMPOSE-HARDENING.md`
  - `docs/V0.4.0-COMPOSE-RELEASE.md`、`docs/V0.4.0-COMPOSE-OTA-UPGRADE.md`
- 当前无 mock / relay / adb forward / reverse 残留；主包 force-stop。

## 视觉系列（用户 A 后）

- **v0.4.2 code26**：H5 design tokens；悬浮 5-tab dock（消息/通话/AI/客户/我的，选中墨绿 pill；线程隐藏）；消息首页 brand topbar + `N 条 AI 草稿，等你过目。` hero + CTA + chips；渐变头像扁平会话行；AI `你点头，才算数。`；我的 `信任，要看得见。` + H5 账号卡；线程气泡圆角 / 圆发送。
- **v0.4.3 code27**：线程 H5 160dp 涂鸦背景 pattern（Compose drawBehind）；AI dock 橙色 pending badge（按真实 pending 回执数；实测 1→2）；`查看 N 个会话 →` 可点滚动；账号卡副标题单行。
- **v0.4.4 code28**：搜索 icon 可点 → H5 风格搜索页；本地 name/lastText/jid 过滤；空 / 无结果提示；BackHandler：搜索回首页、线程回列表（键盘显示时返回先收键盘）。
- 已回归：v0.4.3 上 QA Mock 8791 草稿生成（截图 103）与真实 GitHub HTTPS OTA 已是最新（截图 104）；v0.4.4 搜索 `8613912` → 1 个结果 阿哲（截图 106）。
- **视觉仍未完整**：H5 woff2 字体未迁；通话 / 客户为诚实占位页；filter chips 仅视觉；搜索只匹配已加载 chats 的 name/lastText/jid，不是全部历史全文，且搜索页仍显示 dock；非像素级复刻。

## 已完成的工程项（v0.3.x / v0.4.x 累计）

- 消息 / 线程 / 发送 / 本地缓存回退 / outbox 自动退避（15/30/60/120/300s，attempts≥5 停）/ 手动重试 / 移除 / ACK→outbox delivered→read 映射 / 发送回执。
- AI 审阅：OpenAI 兼容网关、上下文 last 10 messages / last 3 incoming sources、证据校验 / risk、可编辑草稿、拒绝 / 批准并发送（AI 无发送权限）、AI 运行回执 pending/approved/rejected/error + outboxId；仅 QA Mock 模型验证。
- Android Keystore AES-GCM API key；预览 / 旧 main alias 迁移；旧 ai_gateway / DomainStore cache / outbox 一次性迁移（best-effort）。
- 内嵌 whatsapp-rust 0.9.0（glassbridge 0.2.0）两 ABI `.so` + BridgeService + WaNative / StoreKey；可手动启动桥；真实 QR 生成并在 Compose 中显示（QA-only relay + NAT）；**未扫码**。
- Compose 主客户端与 GitHub 主 OTA：同包名/同签名/versionCode 递增；旧 WebView→主 latest→installer→Compose 端到端补测通过。
- 安全：cleartext 仅 `127.0.0.1`/`localhost`，其余明文 HTTP 默认禁止；`allowBackup=false`；Android Keystore 保存 AI key。

## 仍未完成 / 需要用户提供

1. **v0.4 真实账号验证（blocked）**：需要用户提供**专用测试 WhatsApp 号**，并在 `v0.4.4-compose` 的我的页启动内嵌桥后用手机 WhatsApp 扫描真实二维码（`linked=true`）。尚未验证：真实历史同步、真实文本收发、真实 ACK、断线重连、失败项记录。当前 `linked=false`，3 个会话是旧 bridge seed / 回放，不是真实 WhatsApp；QR 只在 QA relay 下生成过、未扫码。
2. **真实 AI 闭环（real-ai blocked）**：需要真实 provider key（DeepSeek 或 OpenAI 兼容 endpoint + model + key）；无可用环境 key。尚未验证真实模型质量 / 超时 / 成本 / 证据引用。QA Mock 结果不等于真实推理。
3. 真实账号通过后仍需：真实历史 / 收发 / ACK / 断线重连的回归与失败记录；arm64 真机运行；正常网络直连 QR / 桥验证；外部明文 HTTP 拒绝实测（配置已写但未测）。

## 不要误读

- `v0.4.0`–`v0.4.4` 上线主 OTA 只是**客户端替换 / 视觉与体验完善**，不是 v0.4 真实账号验证通过。
- seed / 回放 / QA Mock 的 delivered/read、AI 草稿、运行回执都不是真实 WhatsApp / 真实模型证据。
- 旧数据迁移为 best-effort：失败仍置 flag 不重试；Compose 仍用 SharedPreferences 投影而非统一 DomainStore；旧 outbox 全是 read 回执，无 queued 迁移。
