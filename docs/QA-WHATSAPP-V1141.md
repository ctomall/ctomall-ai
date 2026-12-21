# Ctomall AI v1.14.1-compose QA（附件 caption + 自己回显去重）

- 包：`com.ctomall.ai` · code **82** · `1.14.1-compose`
- APK：`release/CtomallAI-v1.14.1-compose.apk` · **69,522,042 bytes** · SHA-256 `bf93797184f27e67c04607c154aa53cec1f896494a1f88b933a674b35d91be57`
- 上一版 latest：v1.14.0-compose（code81）；同 release 签名。

## 本版改动
- 附件 caption：`ChatScreen.onSendImage` 改为 `(path, mime, caption)`；图片/文档选择器在复制成功后读取当前输入框草稿 `draft.trim()` 作为 caption 传 `Store.sendMedia`，非空则清空草稿（回复引用未随附件发送）。
- WebApp 两处 ChatScreen 接 `{ path, mime, caption -> store.sendMedia(activeChat.id, path, mime, caption) }`。
- Wupp `onMessage` 自己回显去重：进入 synchronized 后先查 `pendingServerToLocal[id]`；若存在对应 local 消息（乐观本地文字/图片/文档气泡），把 server id 加入 seenIds、记录 senderByMessage（若有 senderJid）、写 ring `SKIP_MESSAGE own_echo server=… local=…` 并跳过，不再以 server id 追加第二条重复气泡；回执仍通过既有映射更新本地气泡。
- 测试：`WebClientStoreTest.outgoingImageCarriesDraftCaptionToBridge`（caption 进入乐观 text、传给桥）；RecordingBridge 增加 mediaSendCaptions 记录；总 **40/40**；不新增 ui-motion。
- `versionCode 82 / 1.14.1-compose`。

## 验证
- release 构建成功；单测 40/40；aapt2 确认 code82。
- 5554 仍停 fresh QR（未重配）→ 草稿 caption 发送、原生 own_echo 去重未实机验证；本轮 adb install -r 验证版本/QR/FGS 无回归；应用内 OTA 未测。
- 限制：附件不支持回复引用；无 caption 输入弹窗（用当前草稿）；own_echo 去重仅在乐观本地消息存在时生效；真实协议/附件发送未验；既有未验项延续。
