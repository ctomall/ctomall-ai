# Ctomall AI v1.8.0-compose QA（前端↔协议桥第 3 阶段：真实媒体下载/展示 MVP）

- 包：`com.ctomall.ai` · code **72** · `1.8.0-compose`
- APK：`release/CtomallAI-v1.8.0-compose.apk` · **69,472,890 bytes** · SHA-256 `b890370d5da48ee9b9284797f1b4b27e646ac0b98c5e63e3034b5bbe694c35fc`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.7.1-compose（code71）。

## 本版改动（媒体真实下载 + 图片缩略图 + 状态/重试）

- 模型：`WebMessage` 新增 `msgType/mimeType/fileName/durationSec/localPath/mediaState/mediaError`（默认 TEXT/空/null）；`BridgeEvent.MessageChanged` 新增 `mediaState/mediaLocalPath/mediaError`；cache 消息 JSON 增写/读取上述媒体字段（仍 `CTENC1:` 加密持久化）。
- 合同：`WhatsAppBridge.requestMediaDownload(chatId,messageId):Boolean`；Demo 返回失败状态 `demo-no-real-media`。
- Wupp：
  - `MESSAGE_UPSERT` 读取 `msgType/mimeType/fileName/durationSec/mediaPath` 写入 WebMessage；已有 `mediaPath` → `localPath=…, mediaState="DOWNLOADED"`。
  - 原生事件 `MEDIA_DOWNLOAD_STATUS {messageId,chatJid,status,reason}` → 找 target（映射 pendingServerToLocal/聊天搜索）→ `mediaState=status`、FAILED 保存 reason → 加密持久化 → emit `MessageChanged(mediaState,mediaError)`。
  - 原生事件 `MEDIA_DOWNLOADED {messageId,chatJid,localPath,mimeType,…}` → `localPath=…, mediaState="DOWNLOADED", mediaError=null` → 持久化 → emit `MessageChanged(mediaState="DOWNLOADED", mediaLocalPath=localPath)`。
  - `requestMediaDownload(chatId,messageId)`：解析目标消息 serverId、senderJid（自己=自己 JID；对方=senderByMessage）、timestamp → IO 调 `Whatsbridge.requestMediaDownload(chatId,senderJid,serverId,ts)`；成功后本地 `mediaState="DOWNLOADING"` 并 emit（原生 echo 幂等）。缺失消息/异常 → false。
- Store：MessageChanged 应用 mediaState/localPath/mediaError；`requestMediaDownload(chatId,messageId,onResult)`。
- UI ChatScreen：
  - `onDownloadMedia` 回调；点击未下载媒体气泡或长按菜单 `下载媒体`/`重试下载媒体` 触发（DOWNLOADED/DOWNLOADING 不重复）。
  - 气泡媒体状态：`正在下载…`、`下载失败：<reason> · 点按重试`（danger 色）、`点按下载媒体`、非图片已下载显示 `媒体已下载`。
  - IMAGE/GIF/STICKER 且 `localPath` 可读 → `decodeMediaThumbnail`（BitmapFactory 采样到 ≤720px 防 OOM）→ Compose `Image`（ContentScale.Crop，max 220×240dp），隐藏“📷”占位文字并显示真实图片；读取失败降级回占位文字。
- WebApp 两处 ChatScreen 接 `store.requestMediaDownload`：成功 Snackbar `已请求下载媒体`；失败 `下载失败：未连接到协议桥`。
- 单测新增：`WebClientStoreTest.mediaDownloadCallsBridgeAndEventsUpdateStateAndLocalPath`（requestMediaDownload 调桥、DOWNLOADING/FAILED+reason/DOWNLOADED+localPath、msgType/fileName 保留）；`MediaPlaceholderTest.mediaRulesDistinguishDownloadableAndImageTypes`；总 **29/29**。

## 验证

- release 构建成功；`:waweb:testDebugUnitTest` **29/29**；aapt2 确认 code72 / 1.8.0-compose。
- 5554 自上轮真实 401 注销后停在 fresh QR 页，**用户尚未重新扫码**，无已登录会话 → 无法真实触发媒体消息下载/验证缩略图。本轮在 5554 用 `adb install -r` 同签名安装 v1.8.0：`Success`；启动后 `versionName=1.8.0-compose`、cache 10 chats/57、mapping=1、`native event ENGINE_READY len=71` → **`native event QR len=250`**，UI 显示 `Link Ctomall AI` + QR ImageView（`Scan this QR code with WhatsApp → Linked devices`）+ `Refresh QR`，FGS `isForeground=true`；本地 cache 保留。**v1.8.0 应用内 OTA 与真实媒体下载/图片显示待重新扫码后补测**。
- 自动化证据：29 项单测覆盖 bridge 合同/store/事件状态/媒体类型；图片实际解码/缩略图渲染与真实 MEDIA_* 事件路径未由真实媒体验证。

## 已知限制/未验

- **入站/出站媒体发送未实现**：`sendMediaMessage`（选图/拍照/语音录制/附件发送）尚未接 UI；语音仅显示状态/“媒体已下载”，未实现音频播放；非图片（VIDEO/PTT/AUDIO/DOCUMENT）下载后无专门查看器；仅图片/贴纸渲染缩略图。
- 真实媒体下载未实测（需重新配对+真实图片/语音到达）；下载进度仅 DOWNLOADING/FAILED/DOWNLOADED 状态，无百分比；缩略图解码在主线程 remember（采样≤720px，真实大图性能未测）；媒体缓存文件位于 app-private，未单独加密/清理策略。
- 既有：QR 401 自动恢复已实测；v1.7.0 真实消息操作 E2E 待重配；通知权限被拒/无定时唤醒；旧 seed/协议 DB/ring log 未加密；arm64/TalkBack/真机性能环境限制；独立第三方客户端。
