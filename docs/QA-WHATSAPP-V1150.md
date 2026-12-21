# Ctomall AI v1.15.0-compose QA（出站文件保留并显示原始文件名）

- 包：`com.ctomall.ai` · code **86** · `1.15.0-compose`
- APK：`release/CtomallAI-v1.15.0-compose.apk` · **69,522,042 bytes** · SHA-256 `77ad524b8c6e1f23439cc43a39fc0b72f59445c9e70dbaa205c7b0cb8d77f51d`
- 上一版 latest：v1.14.4-compose（code85）；同 release 签名。

## 本版改动
- `Store.sendMedia(chatId, filePath, mimeType, caption="", fileName: String?=null)`：乐观 `WebMessage.fileName` = 传入文件名（空白回退 `filePath.substringAfterLast('/')`）。
- `ChatScreen`：`onSendImage(path,mime,caption,fileName)`；`copyPickedFileToCache` 返回 `Triple(absolutePath, mime, displayName)`，通过 `contentResolver.query(uri, [OpenableColumns.DISPLAY_NAME])` 取原始显示名（失败回退 cache 文件名）；图片/文档选择器回调传入 fileName；WebApp 两处传 `store.sendMedia(..., fileName)`。
- `MessageBubble`：`msgType == "DOCUMENT"` 且 `fileName` 非空时，在气泡内显示 `📎 <文件名>`（bubbleMeta，单行省略）。
- `Wupp.sendMedia` 本地 WebMessage 同步写入 `fileName = file.name`（真实桥合同签名未变）。
- 测试：`outgoingDocumentUsesDocumentKindAndFilePlaceholder` 增 `file.name == "report.pdf"` 断言；总 **40/40**；不新增 ui-motion。

## 运行时验收（proto 在 5554 与 release 并存）
- 构建 `-Pproto=true` 成功；release v1.15.0 与 proto 安装成功；推入 `runtime-note.txt` 到 `/sdcard/Download/`（TXT）。
- Demo Maya Chen → Attach → `Document` → 系统 DocumentsUI 列出 `runtime-note.txt`（bounds [216,1003][557,1068]）→ 点选返回后 uiautomator 真实节点：
  - `text=[📎 runtime-note.txt]` bounds [850,2085][1116,2122]（原始文件名取自 OpenableColumns.DISPLAY_NAME）
  - `text=[📄 文件]` bounds [850,2128][1001,2190]
  - 状态 ticks content-desc `Read` bounds [1071,2196][1116,2241]
  - logcat 无 FATAL；截图 `screenshots/v150-demo-doc-name.png`
- 清理：卸载 proto、删除测试 TXT；release `com.ctomall.ai` 保持 v1.15.0-compose。边界：Demo 桥运行时验证（文件选择/文件名显示/状态链）；真实 Wupp 附件发送、服务端回执、OTA 待重新扫码。
