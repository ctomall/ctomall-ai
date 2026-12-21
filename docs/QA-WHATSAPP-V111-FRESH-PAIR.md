# v1.1.1-compose 真实 fresh QR 扫码配对验证（用户协助，2026-12-21）

> 隐私：fresh 配对同步了真实账号的联系人与消息。本文件只记录聚合数量、事件类型和配对状态，不记录真实联系人号码、姓名、消息正文；原始缓存/完整日志及含真实会话列表的截图未提交到仓库。

## 环境与配对前

- 隔离模拟器 5564（AVD glassx-smoke，`-wipe-data -read-only -no-snapshot`），显示窗口；安装官方 **`release/CtomallAI-v1.1.1-compose.apk`**（code57，SHA `afbb3b3e…5931`）。
- 配对前为 fresh 状态（无旧 DB/cache）；日志：
  - `10:23:18 WuppBridge: fresh install: companion config created for QR pairing`
  - `10:23:20 native event ENGINE_READY len=71`
  - `10:23:54 native event QR len=250`
  - UI：`Ctomall AI | Link Ctomall AI | Link this device to sync your chats. | Scan this QR code with WhatsApp → Linked devices | Refresh QR`
- 用户用已登录 WhatsApp 的手机扫描了该 fresh QR（用户确认“扫了”）。

## 配对成功证据（5564 日志）

- `10:24:23.707 native event CONNECTION_STATE len=76`
- `10:24:24.626 nativeLog … Got 515 stream error, server is closing stream (expected after pairing). Will auto-reconnect.`
- `10:24:28.534 nativeLog … CONNECTED loggedIn=true deviceSlot=37 version=2.26.48.5 fallback=None`
- `10:24:28.534 native event CONNECTION_STATE len=108`
- 界面从 Link/QR 页自动切到真实会话列表（`Ctomall AI | All | Unread | Favorites | Groups | …`，出现真实会话与 Sent/Delivered/Read 状态图标）。

**结论：新用户 fresh v1.1.1 安装 → 真实 QR 显示 → 用户用真实手机扫码 → 配对 → companion 登录 CONNECTED 的完整流程已实测通过。** 本次是第二个 linked device（deviceSlot=37）；此前 5554 旧会话是 deviceSlot=35。

## 配对后真实消息同步（入站验证）

native 事件类型统计（配对后 logcat）：
- `HISTORY_SYNC_BATCH=4`，`MESSAGE_UPSERT=7`，`LID_PN_MAPPINGS=3`，`CHAT_META_UPDATE=2`，`CONNECTION_STATE=2`，`ENGINE_READY=1`，`QR=1`
- 适配器日志：`history batch messages=182 chats=6` 等；`new chat` 11 个；`new message` **225** 条，其中 **`fromMe=false` 真实对方入站 108 条**、`fromMe=true` 117 条。
- cache（`ctomall_cache_v1.json`）：**11 chats / 225 messages**，incoming=108、outgoing=117；outgoing 状态分布 read=113 / delivered=2 / sent=2（随历史同步消息的 `deliveryStatus` 进入；本次窗口内没有 native `RECEIPT` 事件）。
- 真实入站文本（例如 `new message chat=… fromMe=false body=…`）被 `onMessage` 正常映射进 cache，并在 UI 实时呈现；不是 seed、不是模拟事件。首个示例为历史测试消息 `Phase 0 offline batch test 2026-12-20 item …`，其余真实联系人内容不在此转录。

**结论：真实对方入站文本进入新 MIT 桥 → 适配器 → cache → UI 的映射已在 fresh 配对后的 HISTORY_SYNC_BATCH 中验证（108 条入站）。**

## 跳过 MESSAGE_UPSERT 根因确认

- 配对后 ring log（`bridge_events_ring.log`）25 行：
  - `SKIP_MESSAGE empty_body=18`
  - `MESSAGE_UPSERT=7`（全部 `fromMe=true bodyLen=0 msgType=UNKNOWN`）
  - 没有 `no_id/no_chat/already_seen` 跳过。
- 18 条 empty_body 的类型：`UNKNOWN=8`（fromMe=true 7 + fromMe=false 1）、`PTT=3`、`IMAGE=5`、`AUDIO=1`、`TEXT=1`（fromMe=true，body 为空）；所有 18 条均 body/caption 为空，按文本 MVP 有意跳过。
- 这与 v1.1.0 源码审查一致（`MESSAGE_UPSERT` 字段与 MIT 源码匹配、body 为空的媒体/协议 stub 被跳过）；**之前 v1.0.0 首次 OTA 的 15 条 `MESSAGE_UPSERT len=799` 被跳过的根因类别现确认为 empty body（非文本/协议/无正文消息），不是字段名错误**。之前事件本身无 payload 留存，具体每条类型不可回溯，但本次 fresh 配对完整复现了相同类别：18/18 skip 全部 empty_body。
- 说明：仅跳过空正文协议/媒体（文本 MVP 未展示图片/语音等）；不是真实文本入站丢失。

### Round8 补充：UNKNOWN/empty_body 的来源细分（5554 live log）

- 10:22:09–12：`MAC verification failed` / `Decryption failed … BadMac. Sending retry receipt` ×3（msg internal id `#dfff381f286dbd58`）→ 重试后 `Processed app state key share: 1 stored, 0 failed` → `MESSAGE_UPSERT len=797`（id `3ABB1F9BC8D38B291863`, fromMe=true, msgType=UNKNOWN, bodyLen=0）→ `SKIP_MESSAGE empty_body`。
- 10:44:44/45：同样紧跟 `Processed app state key share: 1 stored, 0 failed` 出现两条 `MESSAGE_UPSERT len=797`（fromMe=true/UNKNOWN/bodyLen=0）→ skip。
- 结论：**UNKNOWN/fromMe/empty_body 的 skip 包含协议层 app-state key-share 消息**（不是用户正文）；BadMac 对该协议消息是瞬态重试，随后 key-share 处理成功（1 stored, 0 failed），没有证据表明有用户文本因此丢失。skip 归类应理解为：媒体无正文（IMAGE/PTT/AUDIO）、协议/密钥分享消息（UNKNOWN）、空 TEXT；根因类别仍为 empty_body，非字段映射错误。
- 同时 ring log 新增 `RECEIPT type=peer_msg … ids=["3EB0A5D239314570928FEB"]` 与重复 `SENDER`；`peer_msg` 是另一种 receiptType（Wupp default wire string），不是 READ；`onReceipt` 对未知类型正确忽略。DM `v1.1.1 DM test 1004` 仍为 delivered，无实时 READ。

### Round10：live 文本 MESSAGE_UPSERT + 群 DELIVERED 回执（用户 resume 后）

- 10:47:25.625 5554 收到 **live 文本** `MESSAGE_UPSERT len=785`：`id=3AFA8BC593BDF9823EF0, chat=120363432714286222@g.us, fromMe=true, body=测试`（来自本账号另一设备，不是对方回复）；适配器 `new message … fromMe=true body=测试` → cache 45→46 条，UI 显示该消息。
- 同消息 peer（sender=8613370968882@s.whatsapp.net, isPrimaryActive=false）回执：10:47:23/27、10:48:13 共多条 `RECEIPT type=DELIVERED`（ids 3AFA8BC5…/3A9D1FC4…）；cache 中 `测试` 状态 delivered。
- 10:47:19 群 `READ_SELF`（isPrimaryActive=true, ids=["3EB0DCE7494D6D4AE5C202"], sender=本账号）被 v1.1.1 正确忽略；另有 `altChat=` 为空的正常群字段。
- 轮询约 75 秒：**无 `RECEIPT type=READ`**；`测试` 与 `v1.1.1 DM test 1004` 均 remains delivered。live 出站文本 MESSAGE_UPSERT 与实时 DELIVERED 回执已验证；实时对方 READ 仍需对方实际读取。

## 本次仍未验证 / 下一步

1. **实时对方 READ 回执事件**：fresh 配对历史同步中 outgoing 有 113 条 read 状态（历史状态），但本次没有观察到 native `RECEIPT type=READ` 的实时事件；需要对方在测试会话中真正读取一条新发送消息后检查 ring log/UI。
2. arm64 真机、TalkBack 实际音频、真机性能：仍受环境限制（见 `VERIFICATION-GAPS.md`）。
3. 配对成功后 5564 已被关闭以保护真实会话隐私；证据为聚合日志统计，不公开原始缓存/日志。
