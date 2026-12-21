# Ctomall AI v1.1.1-compose QA（READ_SELF 回执语义修复）

> 后续用户真实手机扫描 fresh QR 的配对验证、108 条真实入站与跳过根因确认见 [QA-WHATSAPP-V111-FRESH-PAIR.md](QA-WHATSAPP-V111-FRESH-PAIR.md)（本文件为 READ_SELF 修复发布记录）。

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

### Round9 回归测试锁定（行为等同 v1.1.1，未重发）

- 抽出纯规则 `receiptStatusFor(receiptType)`：`READ→Read`、`DELIVERED→Delivered`、`SENDER→Sent`、`READ_SELF/PLAYED_SELF/peer_msg/未知→null`；`onReceipt` 使用该函数。
- 新增 `ReceiptRulesTest` 3 项（peer READ、own-device READ_SELF/PLAYED_SELF、DELIVERY/SENDER/unknown peer_msg）；`:waweb:testDebugUnitTest` 现共 **8/8 通过**（ReceiptRulesTest 3 + WebClientStoreTest 5）。
- 5554 本轮仍无实时 `RECEIPT type=READ`（DM 仍 delivered；ring 15 行含 READ_SELF/DELIVERED/SENDER/peer_msg + 空 body 协议 skips）。
- Round11 再验证：抽取后的源码 `:waweb:compileReleaseKotlin` exit 0；5554 ring 仍 21 条无 READ，`测试` 与 DM 均 delivered（cache 6/46），等待对方实际读取。

## Round7 真实 DM DELIVERED altChat 回执验证（5554，v1.1.1）

- 向既有测试直聊 `ctomall-well`（61496147103902@lid，历史均为 Phase 0/“你好测试”项目测试消息）发送 benign 测试消息 `v1.1.1 DM test 1004`；cache 消息数 44→45，状态 `delivered`，UI 显示于 10:04。
- ring log 新增真实回执（10:04:29）：
  - `RECEIPT type=DELIVERED chat=8613370968882@s.whatsapp.net altChat=61496147103902@lid isPrimaryActive=false ids=["3EB024516AC16DACE40E05"] sender=8613370968882@s.whatsapp.net`
  - `RECEIPT type=SENDER chat=256766432426@s.whatsapp.net altChat=70760223740145@lid … ids=["3EB024516AC16DACE40E05"] sender=256766432426@s.whatsapp.net`
  - 再次 `DELIVERED` 同上。
- **验证结论**：回执的 `chatJid` 是 `8613370968882@s.whatsapp.net`，而我们的缓存会话 ID 是 `61496147103902@lid`（altChat）；v1.1.1 的 altChatJid 定位在真实 DELIVERED 回执上工作，消息状态正确变为 delivered。此前 READ_SELF 的 chat=8613370968882 正是同一 ctomall-well 会话的主设备已读同步，证明 v1.1.1 忽略 READ_SELF 语义正确。
- 等待约 80 秒：对方未 READ、未回复；cache 仍 45 条、该消息状态仍 `delivered`，ring log 只有 DELIVERED/SENDER。**真实对方 READ 与新入站文本仍未验证**。
- PDO 只读尝试（Round7）：对测试群 `120363432714286222@g.us`（oldest 3EB0DD52…, count 50）与 `90855939563607@lid`（oldest AC425DB0…, count 50）调用 `requestOlderMessages`，只有 `Sending PDO history sync on-demand request…`，无 HISTORY/MESSAGE_UPSERT 返回（9085 有 peer retry 警告）；重启主 app 后 cache 6/44、CONNECTED 正常。
- 截图 `screenshots/v111-dm-sent.png`。

## 仍未验证 / 限制（不声称完成）

- **真实对方已读（READ）回执仍未验证**：本轮只抓到 `READ_SELF`（本账号主设备），不是对方 READ；也没有真实对方新入站文本到达。`bridge_events_ring.log` 已就绪，等待自然入站/READ。
- 新用户真实 QR 实际扫码配对未完成；TalkBack 实际音频未监听；arm64 无镜像未真机；性能仅模拟器基线；自动旧历史导出仅旧 app 升级且含旧 QA seed；少量 demo 仅 proto；独立第三方客户端，非 WhatsApp 官方产品。
