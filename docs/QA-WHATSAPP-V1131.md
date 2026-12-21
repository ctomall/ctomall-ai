# Ctomall AI v1.13.1-compose QA（群成员名称解析接桥）

- 包：`com.ctomall.ai` · code **80** · `1.13.1-compose`
- APK：`release/CtomallAI-v1.13.1-compose.apk` · **69,505,658 bytes** · SHA-256 `51c49289b1f38cde9408ff1c84a5737aa14b90825ec35e4e95a031ad9c7386c9`
- 上一版 latest：v1.13.0-compose（code79）；同 release 签名。

## 本版改动
- `ContactRules.kt`：`GroupParticipant` 增 `name:String?=null`；`parseGroupInfoJson` 读取可选 `name`；新增 `parseParticipantNamesJson(raw)` 解析 `resolveParticipantNamesJson` 返回的 `{jid:{name,savedName,pushName,altJid,phone,avatarPath,isSelf}}`（name→savedName→pushName，空白跳过，畸形 soft-fail）。
- `WhatsAppBridge.resolveParticipantNames(jids: List<String>): Map<String,String>`；Demo 空；Wupp 调 `Whatsbridge.resolveParticipantNamesJson(csv)`（去重、前 100 个 JID、IO、容错）→ parse。
- `WebClientStore.loadGroupSummary`：群资料获取成功后调用 `resolveParticipantNames`，按 jid（回退 phoneJid）把名字写入 participants；查询失败仍显示 JID。
- `GroupInfoSheet`：成员主行显示姓名（无姓名回退 JID），有姓名时下一行小号灰色显示 JID；管理员 badge 保留。
- 测试：`ContactRulesTest.participantNamesMapUsesDisplayNameAndSkipsBlanks`；WebClientStoreTest 群资料测试增 `participantNamesResult` 断言 `Alice` 富化；总 **38/38**；本版不新增 ui-motion。
- `versionCode 80 / 1.13.1-compose`。

## 验证
- release 构建成功；单测 38/38；aapt2 确认 code80。
- 5554 仍停 fresh QR（未重配）→ 真实 `resolveParticipantNamesJson`、成员名显示未实机验证；本轮 `adb install -r` v1.13.1 → `Success`，`versionName=1.13.1-compose`；应用内 OTA 未测。
- 限制：成员头像未接入；最多解析前 100 个 JID；姓名解析依赖协议桥联系人缓存，未同步联系人时可能只有 JID；真实协议/动画/媒体/OTA 未验项延续。
