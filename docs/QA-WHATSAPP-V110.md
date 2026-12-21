# Ctomall AI v1.1.0-compose QA / 最终发布记录（code56）

- 包：`com.ctomall.ai` · code **56** · `1.1.0-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.1.0-compose.apk` · **69,423,650 bytes** · SHA-256 `ba798ab46b3fcea95525d43e25e031621f7809b75cc6ea63036559515268da0f`
- 签名：与 v1.0.3/v1.0.2/v1.0.1/v1.0.0/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.0.3-compose（code55）。

## v1.1.0 改动（收尾版）

- 仅增强真实桥诊断 + 版本升级：`onMessage` 的所有跳过分支（no id / no chat / empty body / already seen）也写入 app-private `bridge_events_ring.log`（由 `appendBridgeRing` 写入，≤256KB 轮转），此前只在 ring log 写 `MESSAGE_UPSERT`/`RECEIPT` 摘要。这样下次真实入站即使被跳过也会留下字段/原因线索。
- 版本：`versionCode 56 / versionName 1.1.0-compose`；不改变 v1.0.3 已验证的功能与 UI。
- 构建前代码审查：MIT `rustbridge` 源码（`messaging.rs` / `contacts_groups.rs`）中 `MESSAGE_UPSERT` payload 字段与我们 `onMessage` 解析（`id/chatJid/altChatJid/senderJid/altSenderJid/senderName/isFromMe/isGroup/timestamp/body/caption/msgType/mimeType/deliveryStatus/quoted*`）一致；因此 5554 首次 OTA 的 15 条跳过更可能是空 body 协议 stub 或 already-seen 而非字段名不匹配，但在没有 payload 的情况下**不能确认**。

## 构建与单元测试

- `:waweb:assembleRelease` 成功；`:waweb:testDebugUnitTest` **5/5** 通过。
- APK：69,423,650 bytes，SHA-256 `ba798ab46b3fcea95525d43e25e031621f7809b75cc6ea63036559515268da0f`；`aapt2` 确认 versionCode 56 / versionName 1.1.0-compose。

## 迭代版本累计验收（v1.0.0 → v1.1.0）

| 版本 | 主要交付 | 验证 / QA |
|---|---|---|
| v1.0.0 code52 | 新 WA Web 原生 Compose UI + MIT `whatsbridge_rs` 真实桥（x86_64+arm64）；旧 `wa_mobile.db`+WAL/SHM 自动迁移；companion 真实 QR 显示 | 5554 真实账号在线 OTA 从 v0.8.17 升级；真实测试群发送 `Release test 0827` → Delivered、重启持久化/重连；fresh QR；unit 5/5；[QA-WHATSAPP-V100.md](QA-WHATSAPP-V100.md) |
| v1.0.1 code53 | 旧聊天历史自动迁移：内嵌旧 `libglassbridge`+`LegacyExportService(:legacyexport)` 只读导出旧 seed 后自杀；主桥异步 watcher 合并且不阻塞首启 | 5554 删除 seed/cache/marker（保留 glass.db/旧 Keystore）后首启自动导出 `chats=6 messages=43` 并显示 6 会话；发送 `v1.0.1 test 0925`→Delivered；重启保留；旧 v0.8.17 OTA→code53 通过；[QA-WHATSAPP-V101.md](QA-WHATSAPP-V101.md) |
| v1.0.2 code54 | 真实模式隔离 DemoControls，新增 RealAccountSheet + 内置检查更新（GitHub latest → 下载/SHA校验 → FileProvider 系统安装器）；`bridge_events_ring.log`；Probe older 诊断 | 5554 真实模式 More options 弹 RealAccountSheet（无 Demo controls）；检查更新→已是最新；mock manifest 验证 Available→下载 69.4MB→SHA/大小校验→系统安装器；旧 v0.8.17 OTA→code54 通过；unit 5/5；[QA-WHATSAPP-V102.md](QA-WHATSAPP-V102.md) |
| v1.0.3 code55 | 搜索框可访问语义修复；无障碍矩阵；性能基线；arm64 静态等效 | 5554：font_scale 1.3 首页/群聊/关于面板无截断；深色；animator=0；TalkBack 实际启用/Bound/焦点绿框；冷启 2153/2329/2529ms、TOTAL PSS 61,552KB、gfxinfo 35 帧/29 janky（仅模拟器基线）；arm64 ELF64 AArch64、符号与 NEEDED 静态通过；**真实应用内 OTA v1.0.2→v1.0.3 完整通过**；[QA-WHATSAPP-V103.md](QA-WHATSAPP-V103.md) |
| v1.1.0 code56 | 跳过分支也写 ring log；最终收尾版本 | 本文件；发布后实测 v1.0.3 code55→v1.1.0 code56 真实应用内 OTA（见下） |

## 真实应用内 OTA（发布后追加）

- v1.1.0-compose 发布为 latest 后，5554 仍为 v1.0.3-compose（code55，保留 6 会话/44 消息）；通过 RealAccountSheet → 检查更新（真实 GitHub latest）→ 发现 `1.1.0-compose` + release notes → 下载/校验 → 系统安装器 `Do you want to update this app? Cancel / Update` → Update → 安装 code56 → Open。
- 结果：`versionName=1.1.0-compose`；`cache loaded from=ctomall_cache_v1.json chats=6 messages=44`；native `CONNECTED loggedIn=true deviceSlot=35`；首页 6 会话保留（`Ctomall 09:23 v1.0.1 test 0925`）。截图 `screenshots/v110-updater-available-real.png`、`screenshots/v110-ota-after-upgrade.png`。
- 观察：发布后立刻第一次检查更新时，GitHub `releases/latest/download/update.json` 的 CDN 仍有短暂旧缓存（返回 code55），app 显示“已是最新（当前 1.0.3）”；约 1 分钟后重试即返回 code56 并正常升级。后续可考虑在 manifest URL 增加 cache-bust 参数（本版未改）。

## 已知限制 / 未验证项（不声称完成）

1. **真实对方新入站文本实时进 UI 与 READ 回执仍未端到端验证**；5554 首次 v1.0.0 OTA 时 15 条 `MESSAGE_UPSERT len=799` 被跳过，当时无诊断日志且之后未重放；v1.0.2 起有 `bridge_events_ring.log`、v1.1.0 跳过分支也写 ring log，仍需自然入站事件才能定位/验证。已向服务器发 `requestOlderMessages`（PDO）未收到历史事件；重置迁移不复现。
2. **新用户真实 QR 实际扫码配对未完成**：fresh release 已验证生成并显示真实二维码，但没有第二部真实手机/账号完成扫码→配对→历史同步→发送全流程。
3. TalkBack 已实际启用并验证 Bound/焦点框/语义，但**实际音频朗读未监听**；arm64 无系统镜像/AVD，仅完成 ELF/符号/NEEDED 静态等效验证，**未真机运行**。
4. 性能数值来自 5554 软件 GPU 模拟器且含 uiautomator 开销，只是回归基线，不代表真机流畅度；未做专门性能优化。
5. 自动旧历史导出只适用于从含旧 `glass.db`+旧 Keystore 的旧 app 直接升级；会包含旧 app 的 QA seed 会话（阿哲/妈妈/设计组）；helper 失败后 `.legacy_export_attempted` 会阻止自动重试。
6. v1.0.0/v1.0.1 无内置更新页（需手动装 APK）；v1.0.2 起有内置检查更新（已验证 mock 与新版本真实 OTA）。
7. 少量 demo 控件/字符串仍存在于 proto 构建，但真实模式已不可达；媒体/语音/通话仍为原型范围；独立第三方客户端，非 WhatsApp 官方产品；非官方协议存在账号风控/条款风险。
