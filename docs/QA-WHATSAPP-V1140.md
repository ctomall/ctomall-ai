# Ctomall AI v1.14.0-compose QA（附件发送：文件/文档）

- 包：`com.ctomall.ai` · code **81** · `1.14.0-compose`
- APK：`release/CtomallAI-v1.14.0-compose.apk` · **69,522,042 bytes** · SHA-256 `281050fdb862f5694338ef2dbf1df967148b0c8f6ca9d16b2c07721483db1169`
- 上一版 latest：v1.13.1-compose（code80）；同 release 签名。

## 本版改动
- Store.sendMedia：按 MIME 归类 `image/*→IMAGE`、`video/*→VIDEO`、`audio/*→AUDIO`、其他→**DOCUMENT**；占位文本 `📷 图片/🎥 视频/🎤 语音/📄 文件`（caption 非空用 caption）；乐观本地气泡、Sending、失败 Failed、事件驱动保持不变。
- Wupp.sendMedia：同步上述 kind/占位文本逻辑；`Whatsbridge.sendMediaMessage` 仍传 filePath/mimeType/caption、映射持久化、Sent 事件。
- ChatScreen：抽出 `copyPickedFileToCache(context, uri, isImage)`（MIME、png/webp/gif/jpg/pdf/docx/xlsx/zip/txt/mp4/m4a/bin 扩展名、cacheDir/outgoing_*、失败 null）；图片选择器复用；新增 `documentPicker = GetContent()` 以 `*/*` 启动；附件面板“文件”启用（关闭面板→documentPicker.launch("*/*")），复制失败 Snackbar `读取所选文件失败`；相机/语音/位置/联系人仍不可用。
- 测试：`WebClientStoreTest.outgoingDocumentUsesDocumentKindAndFilePlaceholder`（PDF→DOCUMENT、mimeType、`📄 文件`、localPath、桥调用参数）；总 **39/39**；本版不新增 ui-motion。
- `versionCode 81 / 1.14.0-compose`。

## 验证
- release 构建成功；单测 39/39；aapt2 确认 code81。
- 5554 仍停 fresh QR（未重配）→ 文档选择器/复制/真实 `sendMediaMessage`（文件）未实机验证；本轮 adb install -r 验证版本/QR/FGS 无回归；应用内 OTA 未测。
- 限制：仅系统 GetContent 文件选择；文档气泡不显示文件大小/缩略图/打开按钮；无 caption/预览/取消；相机/语音/位置/联系人仍未实现；真实协议附件发送未验；既有未验项延续。
