# Ctomall AI v1.12.0-compose QA（出站媒体第一项：系统选图发送图片）

- 包：`com.ctomall.ai` · code **77** · `1.12.0-compose`
- APK：`release/CtomallAI-v1.12.0-compose.apk` · **69,505,658 bytes** · SHA-256 `94453e51de99397dbd92d8ca9fb4b873f2612d2d0bc8b2354ecbc07a36209f36`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.11.1-compose（code76）。

## 本版改动

- 合同：`WhatsAppBridge.sendMedia(chatId,filePath,mimeType,caption,clientId): BridgeSendAck`；Demo 返回 `demo-no-media-send`（不支持 demo 发送）。
- Store：`sendMedia(chatId,filePath,mimeType,caption="")`：
  - 乐观 `WebMessage`（fromMe、`msgType` 按 MIME IMAGE/VIDEO/AUDIO、mimeType、`localPath=filePath`、`mediaState="DOWNLOADED"`、text=caption 或 `📷 图片`、status Sending）→ `MessageAdded`（立即显示本地缩略图）。
  - 调 `bridge.sendMedia`；`accepted=false` → `MessageChanged(status=Failed)`；accepted=true 不直接升 Sent，仍由后续 Bridge event 驱动（与文字发送一致）。
- Wupp `sendMedia`：
  - 校验本地文件存在且非空（否则 `media-file-missing`）；`generateMessageId`；IO 调 `Whatsbridge.sendMediaMessage(chatJid, filePath, mimeType, caption, qualityMode="", isVoiceNote=false, durationSec=0, waveformCsv="", messageId=generated)`；失败/空返回 → ack false。
  - 成功后 `pendingServerToLocal[returned]=clientId`、`pendingChatForServer[returned]=chatId`、`persistServerIdsLocked()`；保存本地媒体 WebMessage（若乐观消息未先到达）、seenIds、refreshChatSummary、`persistLocked()`；emit `MessageChanged(Sent)`；返回 `BridgeSendAck(true, remoteId=returned)`。
- ChatScreen：
  - 新增 `onSendImage(path,mime)`；`rememberLauncherForActivityResult(ActivityResultContracts.GetContent())` 选择 `image/*` → 用 contentResolver 读取 MIME（默认 image/jpeg）→ 复制到 `cacheDir/outgoing_<ts>.<ext>`（jpg/png/webp/gif）→ 回调；复制失败 Snackbar `读取所选图片失败`。
  - 附件面板“照片”不再提示“暂不可用”，改为关闭面板并 `imagePicker.launch("image/*")`；相机/文件/位置/联系人仍提示暂不可用。
  - WebApp 两处 ChatScreen 接 `onSendImage = store.sendMedia(activeChat.id, path, mime)`；发送后立即显示本地图片缩略图 + Sending；失败变 Failed。
- 测试：`WebClientStoreTest.outgoingImageIsOptimisticAndAdvancesOnlyByEvents`（乐观 IMAGE 气泡/flash；桥调用参数；accepted 不直接 Sent，事件后才 Sent）；总 **36/36**。
- `versionCode 77 / 1.12.0-compose`；本版不新增 ui-motion 动效。

## 验证

- release 构建成功；单测 **36/36**；aapt2 确认 code77 / 1.12.0-compose。
- 5554 仍停 fresh QR（未重配）→ 系统选图/复制/真实 `sendMediaMessage`/气泡回执未实机验证；本轮 `adb install -r` v1.12.0 → `Success`，`versionName=1.12.0-compose`、UI `Link Ctomall AI` + fresh QR ImageView、FGS `isForeground=true`；应用内 OTA 未测。
- 限制/未验：仅图片（按 MIME 归类还允许 VIDEO/AUDIO，但 UI 仅 GetContent image/*；无压缩/分辨率缩放/质量选择；发送前无预览/取消；caption 输入未接入 UI（默认空）；相机/语音/文件/位置/联系人未实现；真实协议出站图片未实测；既有未验项延续。
