# Ctomall AI v1.9.0-compose QA（前端↔协议桥第 4 阶段：联系人与新建聊天）

- 包：`com.ctomall.ai` · code **73** · `1.9.0-compose`
- APK：`release/CtomallAI-v1.9.0-compose.apk` · **69,489,274 bytes** · SHA-256 `f3f8551943aec62fe9fc4bedc1d308486b1ed6d57b46cfe482df4ce8c0f7eb88`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.8.0-compose（code72）。

## 本版改动

- 新增 `ContactRules.kt`（纯 Kotlin 正则解析，不依赖 org.json，JVM 单测覆盖生产解析器）：
  - `PhoneLookupResult(query,jid,isIn,businessName?)`
  - `GroupParticipant(jid,phoneJid?,isAdmin)` / `GroupSummary(jid,subject,description,participantCount,participants)`
  - `parsePhoneLookupJson` 解析 whatsbridge `verify_numbers_on_whatsapp` JSON 数组；`parseGroupInfoJson` 解析 `get_group_info_json`（含 participants/isAdmin/isSuperAdmin）；畸形输入 fail-soft（empty/null）。
- 合同 `WhatsAppBridge` 新增：`verifyPhoneNumbers(phonesCsv): List<PhoneLookupResult>`、`syncContacts(): Boolean`、`fetchGroupSummary(groupJid): GroupSummary?`；Demo 对应空/成功/空实现。
- Wupp 适配器：分别调用 `Whatsbridge.verifyNumbersOnWhatsApp(phonesCsv)` → parse、`Whatsbridge.syncContactsAndAvatars("")`、`Whatsbridge.getGroupInfoJson(groupJid)` → parse（IO + runCatching + 日志；失败返回 empty/false/null）。
- Store：`WebUiState` 新增 `contactLookup/contactLookupError/contactSyncing`；`lookupPhoneNumbers(rawCsv)`（查询中清错；失败/空结果写提示；成功写 contactLookup）、`syncContacts(onResult)`（防重入，完成后回调）。
- UI `StartChatSheet`（新建聊天）：新增手机号 `OutlinedTextField`（逗号分隔、带国家码）、`查询号码是否在 WhatsApp`、`同步联系人`（demo 控件样式）、查询错误提示、查询结果列表（在 WhatsApp/未注册/商业名；点按已存在会话打开，未存在于本地 chats 的新号码只展示 JID，不创建新会话）。
- 单测新增 `ContactRulesTest` 3 项（注册/未注册号码、群资料解析、畸形输入）；总 **32/32**。
- `versionCode 73 / 1.9.0-compose`。

## 验证

- release 构建成功；`:waweb:testDebugUnitTest` **32/32**；aapt2 确认 code73 / 1.9.0-compose。
- 5554 自上轮真实 401 注销后停在 fresh QR 页，**用户尚未重新扫码**，没有已登录会话 → 真实 `verifyNumbersOnWhatsApp` / `syncContactsAndAvatars` / `getGroupInfoJson` 调用、新建聊天 UI 结果与群资料均未实机验证。本轮 `adb install -r` v1.9.0 → `Success`；启动后 `versionName=1.9.0-compose`，UI 仍为 `Link Ctomall AI` + fresh QR ImageView，FGS `isForeground=true`；**应用内 OTA 与真实协议验证待重新扫码后补测**。
- 群资料桥/解析已实现但**尚未接入群聊 UI**（ChatScreen 无群资料面板）；号码查询结果只可打开本地已存在会话，尚不支持对未建立会话的新号码直接发起新聊天。

## 已知限制/未验

- 真实协议联系人/群资料调用未验证（无已登录会话）；号码查询 30s/25 个限制仅在提示文案说明，未做客户端倒计时；未实现新号码创建会话/联系人同步事件 UI 刷新；群资料无 UI 展示。
- 媒体仅下载/图片缩略图；出站媒体发送/语音播放未实现；v1.7.0 真实消息操作 E2E 待重配；既有环境项如实保留；独立第三方客户端。
