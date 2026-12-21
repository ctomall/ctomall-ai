# MIT whatsbridge → WA Web 原生适配层验证（2026-12-21，Round32）

接续 `MIT-RUSTBRIDGE-SPIKE.md`：把 MIT `whatsbridge_rs`（Wupp `731dc646…`）接到并行 `compose-preview/waweb` 的 `WhatsAppBridge`/`WebClientStore`，在隔离 AVD 5564（glassx-smoke，x86_64）实测真实 UI。

## 代码

- `compose-preview/waweb/src/main/java/com/ctomall/waweb/data/WuppWhatsAppBridge.kt`
  - JNI callback → 无界 `Channel<BridgeEvent>`（不在 JNI 线程阻塞/丢失同步事件）。
  - `CONNECTION_STATE`/`QR` → `ConnectionChanged`/`QrChanged`；`CONNECTED` → `Connected`。
  - `CHAT_META_UPDATE`：`CONTACT` 名称、MUTE/PIN/ARCHIVE/MARK_READ 更新，名称变更时发 `ChatsReplaced`。
  - `MESSAGE_UPSERT` 与 `HISTORY_SYNC_BATCH.messages`：`id/chatJid/altChatJid/isFromMe/timestamp/body|caption/senderName/deliveryStatus/quoted*` → `WebMessage` + `MessageAdded`；新会话时先 `ChatsReplaced`；`seenIds` 去重。
  - `RECEIPT`：`SENDER→Sent`、`DELIVERED→Delivered`、`READ/READ_SELF→Read`；用 `pendingServerToLocal` 把服务器 ID 映射回 `clientId`，发 `MessageChanged`。
  - `sendText`：`Whatsbridge.generateMessageId()` + `sendTextMessage(chatId,text,quoted*,messageId,0)`，返回 `BridgeSendAck(accepted, remoteId=serverId)`；发送成功后发 `MessageChanged(chatId, clientId, Sent)`（不伪造送达）。
  - `markRead` → `markReadManual`（senderJid 从缓存消息取）；`deleteLocal` 仅本地移除；`stop` → `disconnectClient`。
  - 可选迁移 seed：`filesDir/ctomall_seed_v1.json`；启动时导入 `chats`/`messages` 到本人状态并发 `ChatsReplaced`/`MessagesReplaced`；无 seed 不加载，走正常 QR/事件。
- `WebViewModel.kt`：若 `filesDir/wa_rust.db` 存在 → `WuppWhatsAppBridge`；否则保留 `DemoWhatsAppBridge`（旧演示 QA 不破坏）。**注意**：对全新真实用户，最终 v1.0.0 需要改成始终真实桥/明确演示入口；当前是渐进式验证开关。
- `InboxScreen.kt`：仅 `state.isDemoTransport` 才显示 DemoBanner；真实模式不再显示 “Demo data · Not connected”。
- `BridgeProbeActivity.kt`（已提交）仍用于原生层探测；本轮新适配器走 `MainActivity`/真实 UI。

## 迁移 seed（旧客户端 → 新客户端一次性缓存）

- 从 5554 旧 v0.8.17 的本机 API 导出：`/api/chats`（6 会话）、`/api/messages`（43 条明文，含真实 3 会话与 QA 3 会话），读取旧名称记忆 `compose_chat_names.xml` 恢复 `ctomall-well`、`Ctomall`、阿哲、妈妈、设计组。生成 `ctomall_seed_v1.json`（8.6 KB）到新 app `filesDir`。
- 本轮测试 seed 还追加了 `256766432426@s.whatsapp.net` 的“我自己（自测）”聊天（own JID），仅用于避免向真实联系人发送；不是生产 seed。
- `glass.db` 的 `messages.text` 是加密 blob，不能直接作为 UI 缓存；所以采用旧 app API 解密导出，而不是读旧玻璃 DB。
- 该 seed 只负责 UI 初始数据；实时事件/发送仍由 MIT 桥提供。

## 实测（隔离 AVD 5564，5554 的 `wa_mobile.db` 快照 + `android_companion_mode.json` + binding 迁移补丁）

1. 启动真实 `MainActivity`（`wa_rust.db` 存在 → real bridge）：日志 `WuppBridge: seed loaded chats=6 messages=43`，随后 `ENGINE_READY`、`CONNECTION_STATE`、`LID_PN_MAPPINGS`。
2. 首页显示 6 个会话：`ctomall-well`（哦哦哦）、`Ctomall` 群（1111）、`Ctomall`（你好测试）、`阿哲`、`妈妈`、`设计组`；真实时间/摘要/已读双勾来自 seed（截图 `screenshots/waweb-real-seeded-round32.png`）。
3. 追加 self 测试聊天并重启后（7 会话），点开“我自己（自测）” → 输入 `UI self test 07-50` → 点 Send；adb logcat：`WuppBridge: native event RECEIPT len=266`；聊天页出现绿色气泡 `UI self test 07-50 07:49 ✓`（单勾 Sent），截图 `screenshots/waweb-self-sent-round32.png`。这是**真实 UI 发起**的 native `sendTextMessage`；未发给其他联系人或群。
4. 全程 5554 旧 v0.8.17 glassbridge 保持 `linked=true/status=open/net=tcp ok`，未发送；测试结束后停止 5564，避免同账号双桥在线。

## 尚未完成（不能发布 v1.0.0）

- **实时入站 / 对方 DELIVERED/READ**：本轮未观察到真实对端回执；self-chat 只到 SENT/单勾。`RECEIPT`/`MESSAGE_UPSERT` 映射代码已写，但只有 self-send 的 SENDER 实测。
- **持久化**：适配器目前内存保存新事件；重启后只会回到 seed，不保留新收/新发消息，也没有 ACK/离线队列/分页历史。旧桥不会自动重发历史（首次 probe 看到的多数事件是 event journal 重放）；需要本地持久化或显式历史请求。
- **历史/会话完整性**：seed 来自 5554 旧 app 的解密导出（6 会话/43 条）；仅本轮测试用，最终需正式迁移 UI/导出流程或让新桥首次配对时完成 history sync。
- **全新账号 QR 配对**：桥会发 QR（probe 验证 `QR_ISSUED`+QR payload），但新 app 的 QR 关联页/配对全流程尚未实测；本路由依赖 5554 快照（免扫码）。
- **arm64**：仅构建 x86_64；需 arm64 `.so` 与最终签名 release 构建。
- **UI 原型清理**：Demo banner 已按 transport 隐藏，但 `DemoControlsSheet`/“Explore demo chats”/演示文案等仍需按真实模式整理；当前 `WebViewModel` 按 `wa_rust.db` 存在的分支选择桥。
- **真实回归/QA/OTA**：正式版本号、README/CHANGELOG/FINAL、全量 QA（大字体/dark/anim0）、真实发送/送达/已读与断线重连、GitHub OTA 尚未做。latest 仍 v0.8.17-compose (code51)。

## Round33 追加：本地持久化、空白 stub 修复

- 新增 app-private `filesDir/ctomall_cache_v1.json` 写入：`sendText` 成功插入本地 `clientId` 气泡后、`MESSAGE_UPSERT`/metadata 变化后、以及 `RECEIPT` 状态推进后，在 `synchronized(lock)` 内原子写盘（`ctomall_cache_v1.json.tmp` → rename）；启动时**优先**读取该 cache，缺失才读取 `ctomall_seed_v1.json`。
- 实测（5564，隔离）：发送 `Persist test 08-02` 后 cache 从 43 → 46 条（含两条协议 stub）；发现旧桥会给无正文 `MESSAGE_UPSERT {fromMe:true, body:""}`，之前会生成空白气泡。修复为文本 MVP 跳过空正文（`onMessage` 与 cache/seed 加载均跳过）。
- 重启验证：重 build/install 后 force-stop 再启动 → `WuppBridge: cache loaded from=ctomall_cache_v1.json chats=7 messages=44`；首页 `ctomall-well` 行摘要 `Persist test 08-02 · 07:54`（seed 中本无此条），截图 `screenshots/waweb-persisted-round33.png`。说明新发消息在**进程重启后仍保留**；实时入站/回执的落盘逻辑同样已接入（尚未有真实对端入站/已读实测）。
- 仍未完成：真实对方实时入站与 DELIVERED/READ、arm64（构建中）、真实新用户 QR 全流程、最终 UI 清理/QA/OTA/版本号。latest 仍 v0.8.17。

## Round34：同包升级自动迁移（旧 wa_mobile.db → 新 MIT 桥）

- `WuppWhatsAppBridge.ensureSessionMigration()`：若 `filesDir/wa_rust.db` 不存在但存在旧 v0.8.17 的 `wa_mobile.db`，自动复制为 `wa_rust.db`（清理旧 -wal/-shm）并生成 `android_companion_mode.json`（appVersion `[2,26,48,5]`、设备 Build 信息、旧 `phone_id` 或随机 UUID、locale/mcc/mnc）。`WebViewModel` 在 `wa_rust.db` **或** `wa_mobile.db` 存在时都选真实桥。
- 实测（隔离 5564，全新安装）：只注入 `wa_mobile.db` + `phone_id` + `ctomall_seed_v1.json`（不提供 wa_rust.db/config）→ 日志 `migrated legacy wa_mobile.db to wa_rust.db + companion config`、`cache loaded from=ctomall_seed_v1.json chats=7 messages=43`、`ENGINE_READY`；真实 UI 显示 `ctomall-well` 等会话。生成的 companion config 294 bytes。
- 该路径为后续以同包 `com.ctomall.ai` 升级/OTA 打基础：旧客户端数据无需重新扫码即可被新桥读取（仍需最终处理包名/签名/版本与 UI 清理）。
- 5554 全程未变（v0.8.17 linked/open、6 会话/43 条消息）；5564 已关。arm64 构建仍在进行；最新发布仍 v0.8.17。

## Round35：arm64 双 ABI + 真实测试群 DELIVERED 回执

- **arm64 构建完成**：`aarch64-linux-android` 的 `libwhatsbridge_rs.so` **16,797,040 bytes**，SHA-256 `9e486b164d556d74eebd4e722f2b8611e4a7e31b931f7baa48d0a83a3750996a`（9m21s）；拷入 `compose-preview/waweb/src/main/jniLibs/arm64-v8a/`。ELF 检查：x86_64 e_machine=`0x3e`/19,410,552 bytes，arm64 e_machine=`0xb7`/16,797,040 bytes。双 ABI debug APK **57,191,809 bytes**，SHA-256 `11fe270db315404dc0b1a218ed83f65f7eb3456aa05b3f58874d2474db156e21`，zip 内 `lib/arm64-v8a/…` 与 `lib/x86_64/…` 均存在（仅 debug 签名的原型 APK，尚未发布）。
- **发送 gate 修复**：android companion 模式下旧桥 `isConnected()` 可能在已可收消息时仍为 false（本会话 logcat 有实时 RECEIPT、无 CONNECTION_STATE）。`sendText` 改为在 `isLoggedIn()` 后最多等 8s `isConnected()`，若仍 false 则记录并**继续尝试** `sendTextMessage`（native 返回/异常为准）；失败时写日志。
- **真实测试群发送成功**：在隔离 5564 用旧 `wa_mobile.db` 自动迁移后的 real UI 打开已有测试群 `120363432714286222@g.us`（seed 仅把显示名改为“Ctomall 测试群”以便点击；真实该群历史有 “Phase 0 real group message test 2026-12-20” 和 “1111”），输入并发送 `Ctomall bridge test 08-12`：
  - 首次测试时因 5554 glassbridge 与新桥同账号抢占/`isConnected` gate 失败为 Not sent（未落盘）；临时 **force-stop 5554 的 `com.ctomall.ai`**（不清数据）让 5564 连接，随后发送成功。
  - 发送后 cache 43→44，消息 `chat=120363432714286222@g.us`，**status=delivered**（`RECEIPT` 驱动 Sent→Delivered）；截图 `screenshots/waweb-group-test-sent-round35.png` 显示绿色气泡双勾。**READ 未观察到**。
  - 测试后重新启动 5554，14 秒恢复 `linked=true/status=open/net=tcp ok`、6 会话/43 消息、v0.8.17；5564 已关闭，避免双桥在线。
  - 原生日志仍有 `Decryption failed ... BadMac. Sending retry receipt`（来自 14d…:33@lid 的旧 slot/消息），未观察到可进 UI 的新真实入站文本；真实对方**入站**仍未验证。
- 仍未完成：真实对方实时入站、READ、真实新用户 QR 配对全流程、正式 UI 清理/包名签名版本/QA/OTA；latest 仍 v0.8.17。

## Round36：v1.0.0-compose 同包 release 构建 + 品牌/迁移实测

- `waweb/build.gradle.kts`：默认真实发布构建 `applicationId=com.ctomall.ai`、`versionCode=52`、`versionName=1.0.0-compose`、`BuildConfig.PROTO_BUILD=false`，复用主 App `android/signing` release 签名；`-Pproto=true` 保留原型包 `com.ctomall.waweb` / `0.1.0-webproto` 供 demo QA。`WebViewModel` 在默认发布构建始终用 `WuppWhatsAppBridge`；proto 构建仅在存在 `wa_rust.db` 或 `wa_mobile.db` 时切真实桥。
- Release APK（当前 draft，**未发布**）：`release/CtomallAI-v1.0.0-draft.apk`，**50,236,995 bytes**，SHA-256 `ada90e4844a883a84042cef3ad125b68831c67d3ce69d486423063489dadbd03`；package `com.ctomall.ai` / code52 / versionName `1.0.0-compose` / label `Ctomall AI`。zip 含 `lib/x86_64/libwhatsbridge_rs.so` 19,410,552B 与 `lib/arm64-v8a/libwhatsbridge_rs.so` 16,797,040B。`apksigner` 证书 SHA-256 `f6163de8…d6a78a3` 与 v0.8.17 官方 APK **完全一致**（同包可覆盖升级）。
- 品牌清理（en + zh-rCN）：app_name/brand_title/app_header/empty_chat_title → `Ctomall AI`；关联页标题/说明 → `Link Ctomall AI` / `关联 Ctomall AI`；QR 生成/等待文案改中性；`wupp_notice` 改为 “Real bridge powered by MIT-licensed whatsbridge_rs (whatsapp-rust).” （仍保留“在手机上打开 WhatsApp / Linked devices”的必要指引及 demo 文案供 proto 构建）。
- **Release 全新安装**（5564）：首页关联页显示 `Ctomall AI | Link Ctomall AI | Link this device to sync your chats. | Preparing QR code… | Refresh QR …`，无 Demo 按钮（截图 `screenshots/v100-release-fresh-link.png`）。真实桥已选中，但全新 QR 路径在本机出现 `Failed to fetch latest WhatsApp version: HTTP request to https://web.whatsapp.com/sw.js failed`（旧桥 Web 模式获取版本失败，反复重连，未出 QR）——**新用户 QR 配对仍未打通**，需后续解决网络/版本获取或在真机验证。
- **Release 迁移实测**：release `com.ctomall.ai` 安装后先全新启动一次会创建空 `wa_rust.db`；此时再注入 legacy 不会触发迁移（测试顺序导致）。以 root 删除空 `wa_rust.db*`/companion config 后重启（保留 `wa_mobile.db`+`phone_id`+seed）：日志 `migrated legacy wa_mobile.db to wa_rust.db + companion config` → `cache loaded ... chats=7 messages=43` → `ENGINE_READY`；UI 显示 `Ctomall AI` 首页与 `ctomall-well` 等 7 会话（截图 `screenshots/v100-release-migrated.png`）。真实同包升级时旧 v0.8.17 没有 `wa_rust.db`，不会走首次空库这一步，但仍需在最终 OTA 实测确认。
- 5554 全程未动，保持 v0.8.17 `linked/open / 6 chats / 43 messages`；5564 已关闭。下一步：最终 QA/修复新用户 QR 或记录限制 → 更新 update.json/README/CHANGELOG → 发布 latest → OTA 实测 → 升级 5554。
