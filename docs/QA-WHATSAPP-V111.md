# Ctomall AI v1.1.1-compose QA（READ_SELF 回执语义修复）

- 包：`com.ctomall.ai` · code **57** · `1.1.1-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.1.1-compose.apk` · **69,423,650 bytes** · SHA-256 `afbb3b3e76dba43300cee926dca293aaf016ee202e53213a6257f7516d105931`
- 签名：与 v1.1.0/v1.0.3/v1.0.2/v1.0.1/v1.0.0/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.1.0-compose（code56）。

## 真实事件驱动的发现

- 5554 升级到 v1.1.0 后，app-private `bridge_events_ring.log` 真实出现（904B）：
  - `RECEIPT type=READ_SELF chat=8613370968882@s.whatsapp.net ids=[…25个id…] sender=256766432426@s.whatsapp.net`
  - `RECEIPT type=READ_SELF chat=8615315799789@s.whatsapp.net ids=["AC425DB0E7EC27F49D3FE05FE135376C"] sender=256766432426@s.whatsapp.net`
- `READ_SELF` 由 Wupp MIT `events.rs` 生成：`is_primary_active = matches!(receipt.r#type, ReceiptType::ReadSelf | ReceiptType::PlayedSelf)`；即**本账号主设备已读同步**，不是对方读了我方消息。
- 修复前 `onReceipt` 把 `READ_SELF` 与 `READ` 都映射为 `MessageStatus.Read`，可能把本账号其他设备读到（含自己/主设备）误当“对方已读”；另外只按 `chatJid` 匹配会话，未利用 `altChatJid/chatForAlt`，DM 的 READ 可能匹配不到。

## v1.1.1 改动

1. `onReceipt` 状态映射：`SENDER→Sent`、`DELIVERED→Delivered`、`READ→Read`；**`READ_SELF`/`PLAYED_SELF` 等不再升级为 Read（忽略）**。
2. 回执会话定位增强（仍只处理 `SENDER/DELIVERED/READ`）：
   - 优先 `chatJid`（若在 chats 或该会话消息含 local/server id）
   - 其次 `chatForAlt[chatJid]`、`altChatJid`、`chatForAlt[altChatJid]`
   - 再次 `pendingChatForServer[serverId]`
   - 最后遍历所有 chats 的消息 id（localId 或 serverId）查找
3. `bridge_events_ring.log` 的 RECEIPT 摘要增加 `altChat` 与 `isPrimaryActive`，便于区分 READ_SELF/READ。
4. `versionCode 57 / versionName 1.1.1-compose`；其余保持 v1.1.0。
5. 源码审查（v1.1.0 延续）：`MESSAGE_UPSERT` 字段与 `onMessage` 完全一致；15 条旧跳过更可能为空 body/已见，但无 payload 不能确认。

## 验证

- `:waweb:assembleRelease` 成功；`:waweb:testDebugUnitTest` **5/5**；`aapt2` 确认 code57 / 1.1.1-compose。
- 5554：真实 `READ_SELF` 回执已被 ring log 捕获（证明事件/环形日志通道工作）；修复后这些主设备已读同步不再被当作对方 READ。
- 发布后真实应用内 OTA：5554 v1.1.0 code56 → 检查更新 → `1.1.1-compose` → 下载/校验 → 系统安装器 Update → Open → code57、cache、native CONNECTED（见下，发布后追加）。
- **真实应用内 OTA 结果**：5554 真实 UI More options → 检查更新（真实 GitHub latest）→ `发现新版本 1.1.1-compose` + release notes → 下载并安装 → 大小/SHA 校验 → 系统安装器 `Do you want to update this app? Cancel / Update` → Update → 安装 code57 → Open → 启动后 `versionName=1.1.1-compose`、`cache loaded from=ctomall_cache_v1.json chats=6 messages=44`、native `CONNECTED loggedIn=true deviceSlot=35`；首页 6 会话保留。截图 `screenshots/v111-updater-available-real.png`、`screenshots/v111-ota-after-upgrade.png`。
- READ_SELF ring log 两条事件仍在 app-private `bridge_events_ring.log`（v1.1.0 期间生成，904B）；修复后仅 READ 才会升 Read，READ_SELF 被忽略。

## 仍未验证 / 限制（不声称完成）

- **真实对方已读（READ）回执仍未验证**：本轮只抓到 `READ_SELF`（本账号主设备），不是对方 READ；也没有真实对方新入站文本到达。`bridge_events_ring.log` 已就绪，等待自然入站/READ。
- 新用户真实 QR 实际扫码配对未完成；TalkBack 实际音频未监听；arm64 无镜像未真机；性能仅模拟器基线；自动旧历史导出仅旧 app 升级且含旧 QA seed；少量 demo 仅 proto；独立第三方客户端，非 WhatsApp 官方产品。
