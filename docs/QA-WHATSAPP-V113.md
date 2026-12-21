# Ctomall AI v1.1.3-compose QA（READ 回执后本地消息匹配修复：服务端↔本地 id 映射持久化）

- 包：`com.ctomall.ai` · code **59** · `1.1.3-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.1.3-compose.apk` · **69,423,654 bytes** · SHA-256 `bd6e594e076ff896aa51d9112a09836a8d9221b0eae63252fe4dc525a7fbb4a3`
- 签名：与 v1.1.2/v1.1.1/v1.1.0/v1.0.x/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.1.2-compose（code58）。

## 本轮真实世界证据（v1.1.2 OTA 后 5554）

- **真实对方 READ 回执（首次！）** 2026-12-21 11:00:47（epoch 1797822047331）：
  - `RECEIPT type=READ chat=120363432714286222@g.us altChat= isPrimaryActive=false ids=["3EB0A979605DBB4B265849","3EB0F44B72D3380AE5D147","3EB0CB2A9F91A119A9D7FF","3EB0A316E07E792090164F","3AFA8BC593BDF9823EF0"] sender=8613370968882@s.whatsapp.net`
  - `测试`（id `3AFA8BC593BDF9823EF0`）cache 状态由 delivered → **read**；UI 聊天页 desc 出现 `Read`。
- **真实 live 对方入站文本** 11:00:53：
  - `MESSAGE_UPSERT id=A57103A268426AC80E0B011F9B925A12 chat=120363432714286222@g.us fromMe=false isGroup=true bodyLen=2 msgType=TEXT status=DELIVERED`
  - 日志 `new message … fromMe=false body=安排`；重复投递第二次被正确 `SKIP_MESSAGE already_seen`。
  - cache 6 chats/47 msgs，其中 `安排` fromMe=false status=sent；UI 群聊显示 `测试 10:47 / 安排 11:00`（截图 `screenshots/v112-live-read-incoming-5554.png`）。
- **v1.1.2 OTA**：5554 v1.1.1 code57 → 检查更新 → 发现 1.1.2-compose+notes → 下载/校验 → 安装器 Update → Open → code58、cache 6 chats/47、CONNECTED；截图 `screenshots/v112-updater-available-real.png`、`screenshots/v112-ota-after-upgrade.png`。
- 由此：**实时对方 READ 回执、真实 live 对方入站文本、v1.1.2 应用内 OTA 均已实测通过**。

## 新发现的问题（真实 READ 回执暴露）

同一条 READ 回执还包含 `3EB0A979605DBB4B265849` —— 这是 `v1.0.1 test 0925` 的服务器 id（fresh 5564 同步历史中可对照），但 5554 cache 中该消息仍是本地 id `local-7059279d-…`、状态仍 `delivered`。原因：`pendingServerToLocal` / `pendingChatForServer` 只存在内存中，**重启/OTA 后丢失**；本地发送的消息（本地 id）在重启后收到 READ/DELIVERED 回执时无法映射回 cache 消息。`测试` 能升 read 是因为它是另一设备发来的，id 本身就是服务器 id。

## v1.1.3 修复

- 新增 app-private `ctomall_server_ids_v1.json`，持久化 `serverToLocal` 与 `chatForServer` 两个映射：
  - `persistServerIdsLocked()`：在 send 映射写入后立即落盘（tmp + rename）。
  - `loadServerIdsLocked()`：`start()` 锁内启动时加载恢复。
- `onReceipt` 的 `pendingServerToLocal[serverId]` 与 `pendingChatForServer[serverId]` 回退因此跨重启继续可用；altChatJid/chatForAlt/全聊天搜索逻辑保持。
- `versionCode 59 / versionName 1.1.3-compose`；其余保持 v1.1.2（ReceiptRulesTest/8 项单测、ring log、fresh-pair 能力等）。

## v1.1.3 发布后实测（5554）

### 真实应用内 OTA（v1.1.2 code58 → v1.1.3 code59）

- 5554 More options → 检查更新（真实 GitHub latest）→ `发现新版本 1.1.3-compose` → 下载并安装 → SHA/大小校验 → 系统安装器 Update → Open → `versionName=1.1.3-compose`；`cache loaded chats=6 messages=47`；native `CONNECTED loggedIn=true deviceSlot=35`。截图 `screenshots/v113-updater-available-real.png`、`screenshots/v113-ota-after-upgrade.png`。

### 映射持久化与 READ-after-restart 验证

- 11:10 从 5554 在测试群发送 `v1.1.3 read-after-restart 1110`：
  - cache 消息本地 id `local-233a2941-3552-4994-8166-f430d7365bf3`；native send 返回服务器 id `3EB09C216E6C680E1D9998`；cache 48 条，状态 delivered（收到真实 DELIVERED 回执）。
  - `ctomall_server_ids_v1.json` 落盘 158B：`{"serverToLocal":{"3EB09C216E6C680E1D9998":"local-233a…"},"chatForServer":{"3EB09C216E6C680E1D9998":"120363432714286222@g.us"}}`。
- **force-stop 重启**：日志 `WuppBridge: server id map loaded mappings=1` → `cache loaded … chats=6 messages=48` → `CONNECTED loggedIn=true deviceSlot=35`。说明映射跨重启恢复成功；新消息仍为 delivered（等待对方读取）。
- 轮询约 90 秒：对方尚未 READ 新消息（ring 31 行，无针对 `3EB09C216E6C680E1D9998` 的 `RECEIPT type=READ`；cache 仍 delivered）。此前 11:00:47 的真实 READ（针对 `测试`，服务器 id=3AFA8BC5…）已在 UI/cache 验证为 read；本次为验证“重启后本地 id 消息 READ 映射”的最终步骤，仍待对方实际读取。
- 说明：v1.0.1 test 0925 是修复前发送，映射未持久化；修复后新发送的消息已有映射文件，后续 READ 会经 `pendingServerToLocal` 找到本地消息并升 read。

## 验证

- `:waweb:assembleRelease` 成功；`:waweb:testDebugUnitTest` **8/8**；`aapt2` 确认 code59 / 1.1.3-compose。
- 发布后：v1.1.2→v1.1.3 真实应用内 OTA 通过；发新消息→force-stop 重启后 `server id map loaded mappings=1`；对方对新消息的 READ 尚待观察（见上）。

## 遗留（环境限制，不声称完成）

- arm64 真机、TalkBack 实际音频朗读、真机性能基准；自动旧历史导出仅旧 app 升级、含旧 QA seed；少量 demo 仅 proto；独立第三方客户端，非 WhatsApp 官方产品。
- 历史遗留：v1.0.1 test 0925 在修复前已错过映射，无法追溯升级为 read（保留 delivered；之后新发送消息映射已持久化）。

## Round14 回归测试补充（行为等同 v1.1.3，未重发）

- 抽出纯函数 `resolveReceiptLocalId(serverOrRemoteId, pendingServerToLocal)`（`pendingServerToLocal[id] ?: id`），`onReceipt` 使用它；新增 ReceiptRulesTest 第 4 项：持久化加载的 `3EB09C216E6C680E1D9998 → local-233a2941-…` 正确解析；服务器 id 消息（3AFA8BC5…）解析为自身；未知/修复前 id 原样回退不崩溃。
- `:waweb:testDebugUnitTest` **9/9** 通过（ReceiptRulesTest 4 + WebClientStoreTest 5）；`:waweb:compileReleaseKotlin` exit 0。此为行为等价抽取/测试，未重发新版本。
- 5554 复查：新消息仍 delivered，ring 33 条（新增 11:13:09 对方 DELIVERED），仍无该消息的 READ；`测试` read 保持。

## Round15 最终确认：READ-after-restart 实测闭环成功

- 5554 新消息 `v1.1.3 read-after-restart 1110`（本地 id `local-233a2941-3552-4994-8166-f430d7365bf3`）cache 状态已由 delivered → **read**（cache 6 chats/48 msgs）。
- ring log 新真实回执（epoch 1797822991767）：`RECEIPT type=READ chat=120363432714286222@g.us altChat= isPrimaryActive=false ids=["3EB09C216E6C680E1D9998"] sender=8613370968882@s.whatsapp.net`。
- 即：服务器 id `3EB09C216E6C680E1D9998` 经 v1.1.3 持久化的 `serverToLocal` 映射正确解析到本地 id `local-233a…`，重启后仍将本地发送消息升为 read；altChat/群解析正常，READ_SELF/peer_msg 未被误判。v1.1.3 映射持久化修复端到端验证完成。
- 此前真实 READ（`测试`→read）与 live 入站（`安排`）保持有效；本轮确认后，实时 READ、重启后本地消息 READ 映射、真实入站、跳 skip 根因全部验证完成。
