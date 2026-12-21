# Ctomall AI v1.6.0-compose QA（前端↔协议桥：会话操作 置顶/免打扰/归档）

- 包：`com.ctomall.ai` · code **68** · `1.6.0-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.6.0-compose.apk` · **69,456,506 bytes** · SHA-256 `da980b3daf54d65d46d7a0003d51b5bbba02b1497838f8df6fc5359ffe186a39`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.5.0-compose（code67）。
- 本版是长期任务“前端↔协议桥逐步打通（v1.6.0→v1.9.0）”第 1 阶段。

## 本版改动

### 合同 / 桥
- `WhatsAppBridge` 新增：`suspend fun setPinned(chatId, pinned): Boolean`、`setMuted(chatId, muted): Boolean`、`setArchived(chatId, archived): Boolean`（返回值=原生调用是否被接受）。
- `WuppWhatsAppBridge` 实现：经 `applyChatFlag(chatId, nativeCall, transform)`：
  - 在 `Dispatchers.IO` 调用真实桥：`Whatsbridge.pinChat(chatId, pinned)` / `Whatsbridge.muteChat(chatId, muted)` / `Whatsbridge.archiveChat(chatId, archived)`；异常记录日志并返回 false。
  - 原生接受后同步更新本地 `chats[chatId]` 对应 `isPinned/isMuted/isArchived`，`persistLocked()` 加密持久化，`emit(ChatsReplaced(chatsSnapshot()))` 立即驱动 UI；与原生后续 `CHAT_META_UPDATE`（PIN/MUTE/ARCHIVE）回写幂等。
  - 本地未找到 chatId 时仍返回原生接受结果（不改本地）。
- `DemoWhatsAppBridge`：保存 `demoChats`，`setPinned/setMuted/setArchived` 更新并 emit `ChatsReplaced`，demo 模式同样可验证；`enterDemo` 重置 demoChats=DemoFixtures.chats()。
- `WebClientStore` 新增 `setPinned/setMuted/setArchived(chatId, value, onResult)`：协程调用桥，结果回调给 UI；真实状态仍由 `ChatsReplaced` 事件更新。

### 前端 UI
- `ChatScreen` 新增参数 `onTogglePinned/onToggleMuted/onToggleArchived`；ChatHeader 下方新增 `ChatActionStrip`（可横向滚动、复用 `WaFilterChip`，selected 高亮）：
  - `置顶` ⇄ `取消置顶`（chat.isPinned）
  - `免打扰` ⇄ `取消免打扰`（chat.isMuted）
  - `归档` ⇄ `取消归档`（chat.isArchived）
- `WebApp` 两处 ChatScreen（平板展开/手机 compact）接 `store.setPinned/setMuted/setArchived`：
  - 成功 Snackbar：“已置顶会话”/“已取消置顶”/“已免打扰该会话”/“已取消免打扰”/“已归档会话（在会话列表顶部查看归档）”/“已取消归档”
  - 失败 Snackbar：“操作失败：未连接到协议桥，请稍后重试”
- 归档后会话保留在 `archivedChats`（主列表隐藏，归档入口可查看），取消归档恢复主列表；置顶影响 `inboxOrder()` 排序（既有逻辑）。

### 测试
- `WebClientStoreTest` 新增 `conversationActionsCallBridgeAndMetaEventsUpdateUiState`：验证 store.setPinned/setMuted/setArchived 调用桥方法并带参数/回调 true；`ChatsReplaced`（模拟本地/原生 CHAT_META_UPDATE 回写）后 UI state flags 及 `archivedChats` 正确；取消归档后回归主列表。RecordingBridge 增加 pinnedCalls/mutedCalls/archivedCalls 记录。
- 总单测 **26/26**（OtaUrlTest 3 + AutoUpdatePolicyTest 3 + BridgeRecoveryTest 2 + LocalSecretCodecTest 4 + MediaPlaceholderTest 4 + ReceiptRulesTest 4 + WebClientStoreTest 6）；release 构建成功；aapt2 确认 code68 / 1.6.0-compose。

## 验证

- **5554 v1.5.0→v1.6.0 真实 OTA**：首次检查即发现 `1.6.0-compose`（iterations=0）→ code68；cache 10 chats/57、mapping=1、CONNECTED、FGS。截图 `screenshots/v160-updater-available-real.png`。
- 打开 QA 群（`OPEN_CHAT` 深链）初始 chips `置顶 / 免打扰 / 归档`；依次点按→ `取消置顶 / 免打扰 / 归档` → `取消置顶 / 取消免打扰 / 归档` → `取消置顶 / 取消免打扰 / 取消归档`；logcat 收到原生 `CHAT_META_UPDATE kind=PIN`、`kind=MUTE`。截图 `screenshots/v160-chat-actions-initial.png`、`v160-chat-actions-active.png`。
- **发现并记录持久化缺口**：force-stop 重启后 chips 回到初始，归档未保留 → v1.6.1 修复（见 QA-V161）。

## 已知限制/未验

- 原生 API 接受（未抛异常/返回成功）与本地持久化/回写已验；**WhatsApp 服务端同步是否成功**（多设备看到置顶/静音/归档）未在本轮独立核实（受测试账号/其他客户端限制），如实记录。
- 群聊/单聊均使用同一 chatJid 调用；LID 别名场景仅按主 chatId 传原生（`findChatLocked` 回退用于本地更新）。
- 归档操作在会话内执行后保持当前会话打开并显示“取消归档”；用户返回列表时才进入归档区。
- 其他既有未验项：QR terminal 重置待用户真机；通知权限被拒/无定时唤醒；旧 seed/协议 DB/ring log 未加密；媒体仅占位；arm64/TalkBack/真机性能环境限制；独立第三方客户端。
