# Ctomall AI v1.7.0-compose QA（前端↔协议桥第 2 阶段：消息操作 + 原生事件）

- 包：`com.ctomall.ai` · code **70** · `1.7.0-compose` · 明确 label Ctomall AI
- APK：`release/CtomallAI-v1.7.0-compose.apk` · **69,472,890 bytes** · SHA-256 `0f42e9e0fa2feeb5278f5ea1e53481dc54fbf32f6d374d75ccf5ec7538d717ac`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.6.1-compose（code69）。
- 长期任务“前端↔协议桥逐步打通（v1.6.0→v1.9.0）”第 2 阶段。

## 本版改动

### 数据模型 / 事件
- `Models.kt`：新增 `MessageReaction(emoji,senderKey,senderName?,fromMe)`；`WebMessage` 新增 `isRevoked:Boolean=false`、`reactions:List<MessageReaction>=emptyList()`（`edited` 既有）。
- `BridgeEvent.MessageChanged` 新增 `revoked:Boolean?`、`reactions:List<MessageReaction>?`；Store 的 MessageChanged 分支应用 text/edited/revoked/reactions，并刷新 chat summary（撤回占位进入 lastText）。

### 桥合同 / Wupp 适配器
- `WhatsAppBridge` 新增：`revokeMessage(chatId,messageId):Boolean`、`editMessage(chatId,messageId,newText):Boolean`、`sendReaction(chatId,messageId,emoji):Boolean`。
- Wupp 发送侧（IO 调原生，成功后本地回写+`persistLocked` 加密持久化+emit `MessageChanged`；原生 echo 幂等）：
  - `revokeMessage`：仅自己且未撤回；`serverId = pendingServerToLocal 反向映射 ?: messageId`；调 `Whatsbridge.revokeMessage(chatId,serverId)`；本地 `isRevoked=true,text="此消息已撤回",edited=false`。
  - `editMessage`：仅自己/未撤回/非空文本；调 `Whatsbridge.editMessage(chatId,serverId,text.trim())`；本地 `text=newText,edited=true`。
  - `sendReaction`：目标 `fromMe` 时 senderJid=自己的 JID（senderByMessage/selfJid/getOwnJID），否则 senderByMessage[target]；调 `Whatsbridge.sendReaction(chatId,serverId,senderJid,target.fromMe,emoji)`；本地替换/添加自己的 reaction（emoji 空=取消），emit MessageChanged。
- Wupp 原生事件消费：
  - `MESSAGE_EDIT {targetMessageId,newBody,…}` → target 经 `resolveReceiptLocalId` 映射；更新 text/edited；刷新摘要/持久化/emit。
  - `MESSAGE_REVOKE {targetMessageId,isDeleteForMe,…}` → isDeleteForMe=true 时移除本地消息（MessageRemoved）；否则 `isRevoked=true,text="此消息已撤回"`；刷新摘要/持久化/emit。
  - `MESSAGE_REACTION {targetMessageId,senderJid,senderName,isFromMe,emoji,…}` → 按发送人替换/移除 reaction（own 幂等；emoji 空=移除）；持久化/emit。
  - 找不到目标时写 ring `EDIT_MISS/REVOKE_MISS/REACTION_MISS`（不崩溃/不误伤）。
- `deleteLocal`（菜单“删除（仅本地）”）现在 refreshChatSummary+persistLocked，重启后不再复现；始终仅本地，不调用远端。
- Demo bridge 实现三方法（emit MessageChanged）便于 demo/测试。

### Store / UI
- `WebClientStore` 新增 `revokeMessage/editMessage/reactToMessage(chatId,messageId,…,onResult)`。
- `ChatScreen`：
  - 长按菜单新增（未撤回时）：`👍 表情反应` ⇄ `取消 👍`；仅自己且未撤回：`撤回`、`编辑`；删除改为 `删除（仅本地）`。
  - 编辑弹窗 `AlertDialog` + `OutlinedTextField` + 保存/取消；保存调 onEditMessage。
  - `MessageBubble`：已撤回显示斜体 `此消息已撤回`（替代正文）；reactions 按 emoji 聚合显示（如 `👍 2`）；编辑仍显示既有 edited 标记。
- `WebApp` 两处 ChatScreen 传入回调：撤回成功 Snackbar `已请求撤回消息`、编辑 `已保存消息编辑`、表情 `已添加 👍`/`已取消 👍`；失败 `…失败：未连接到协议桥`。
- cache 消息 JSON 增写/读取 `edited/isRevoked/reactions`（仍整体 `CTENC1:` AES-GCM）。

### 测试
- `WebClientStoreTest` 新增 `messageActionsCallBridgeAndEventsUpdateEditedRevokedReactions`：edit/react/revoke 调桥参数、回调 true、MessageChanged 更新 text/edited/reactions/isRevoked 与 chat summary。RecordingBridge 增加 editCalls/revokeCalls/reactionCalls。
- 总单测 **27/27**（WebClientStoreTest 7）；release 构建成功；aapt2 确认 code70 / 1.7.0-compose。

## 验证（发布后追加）

- 待测：5554 v1.6.1→v1.7.0 真实 OTA；在 QA 群发自有测试消息 → 长按加 👍 → 编辑追加文字并保存 → 长按撤回 → UI 显示 reaction/edited/已撤回；检查 logcat 原生 MESSAGE_REACTION/MESSAGE_REVOKE/MESSAGE_EDIT 是否到达；force-stop 重启确认 revoked/reactions 持久化；回归 FGS/密文/映射/深链。

## 已知限制/未验

- 入站对方发来的 edit/revoke/reaction 事件未由第二客户端真实触发（事件处理逻辑已实现，native echo/自身操作与单测覆盖）；「删除（仅本地）」不删除远端/对方消息；reaction 仅支持菜单固定 👍 切换（不支持任意 emoji/多人完整列表 UI）；reaction 聚合仅按 emoji 计数，不显示谁点了；编辑/撤回不保留历史版本；媒体/联系人阶段尚未做；既有环境项/QR terminal 待用户真机等如实保留。
