# Ctomall AI v1.14.3-compose QA（Demo 出站媒体事件 + 选图/文件 caption 运行时验收）

- 包：`com.ctomall.ai` · code **84** · `1.14.3-compose`
- APK：`release/CtomallAI-v1.14.3-compose.apk` · **69,522,046 bytes** · SHA-256 `3601c1c4f6aff39e1d34017ce7e451d0a602a4abe1fce569845632262d74e163`
- 上一版 latest：v1.14.2-compose（code83）；同 release 签名。

## 本版改动（Demo/预览桥）
- `DemoWhatsAppBridge.sendMedia`：之前直接 ack false（demo-no-media-send）；现在 linked 时接受 → `BridgeSendAck(true, remoteId=clientId)`，并异步 emit `MessageChanged`：约 350ms Sent → +700ms Delivered → +900ms Read（按 generation/linked 校验，逻辑同 Demo sendText）；未 linked 返回 demo-not-linked。真实 Wupp.sendMedia 未改；单测仍 40/40；不新增 ui-motion。

## 运行时验收（proto 包在 5554 与 release 并存；仅 Demo fixtures + 测试图）
1. 构建 `-Pproto=true` 成功；安装 proto 0.1.0-webproto 与 release v1.14.3；推入 68 字节测试 PNG `/sdcard/Pictures/runtime-demo.png` 并 MEDIA_SCANNER_SCAN_FILE。
2. launch proto → Allow 通知 → `Explore demo chats` → 打开 `Maya Chen`；点 EditText（bounds [336,2305][978,2449]）输入 `Runtime caption sixteen` → 收起键盘。
3. 点 Attach（[186,2334][258,2406]）→ 面板真实显示 `Attach / Photos & videos / Camera / Document / Location / Contact`；点 `Photos & videos` → 系统 Photopicker（`com.google.android.photopicker`）打开并列出最近图片；点最新 `Photo taken on Dec 21, 2026 2:58 PM`（测试 PNG）。
4. 返回 App 后（约 4s）uiautomator 真实节点：
   - 自己气泡显示 `text=[Runtime caption sixteen,]`（caption 随图片发送；uiautomator 文本末尾逗号如实记录）bounds [646,2139][1116,2190]，含图片/气泡节点 bounds [622,2115][1143,2259]
   - 输入框 EditText 为空（草稿已清空）
   - 状态 ticks content-desc **`Read`** bounds [1071,2196][1116,2241] → Sending→Sent→Delivered→Read 事件链生效
   - logcat 无 FATAL / SecurityException；截图 `screenshots/v143-demo-outgoing-image.png`（Demo 固定会话 + 测试 1x1 PNG）
5. 清理：卸载 proto、删除测试图片；release `com.ctomall.ai` 保持 1.14.3-compose。

## 验证边界
- 运行时验证走 DemoWhatsAppBridge（本地 fixtures + 测试 PNG），验证了：附件面板选项、系统 Photopicker 调用、contentResolver 读 MIME+复制 cacheDir、Store.sendMedia 乐观气泡、caption 传输/草稿清空、状态 ticks 事件驱动、无崩溃。
- **不等于真实 WhatsApp 协议验证**：真实 Wupp `sendMediaMessage`、own_echo 去重、入站/出站回执真实服务端、文档选择器、语音播放、真实 OTA 仍待 release 重新扫码后验证。本版 release 已在 5554 安装成功（保留 fresh QR）。

### 追加：Document（文件）选择器运行时验收（同 v1.14.3 code84，Round 17）
- 重装 proto 包；推入 30 字节 `runtime-note.txt` 到 `/sdcard/Download/runtime-note.txt` 并 MEDIA_SCANNER_SCAN_FILE；Demo Maya 会话 Attach → 面板点 `Document` → 系统 `com.google.android.documentsui.picker.PickActivity` 打开；Recent files 真实列出 `runtime-note.txt`（`30 B, TXT document`，bounds [216,1003][557,1068]）。
- 点击该文件返回 App 后（约 4s）uiautomator 真实节点：
  - 气泡文本 `text=[📄 文件]` bounds [961,2128][1112,2190] → 非图片/视频/音频按 DOCUMENT 归类、占位文本正确
  - 状态 ticks content-desc `Read` bounds [1071,2196][1116,2241] → Sent→Delivered→Read 事件驱动生效
  - 输入框 EditText 为空；logcat 无 `FATAL EXCEPTION`；截图 `screenshots/v143-demo-document.png`（Demo 固定会话 + 测试 TXT）
- 清理：卸载 proto、删除测试 TXT；release `com.ctomall.ai` 保持 1.14.3-compose。文件选择器/复制 cache/Store DOCUMENT 归类/Demo 事件链均为真实运行；真实 Wupp 附件发送仍待重配。
