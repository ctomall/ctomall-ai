# Changelog

## v1.15.1-compose · 2026-12-21 · Demo 语音 fixture + 语音播放运行时验收

### Added / Verified
- `DemoVoiceNote.kt` 纯 Kotlin 生成 1.6s 16-bit mono 8kHz PCM WAV（440Hz 软包络）；DemoVoiceNoteTest 校验 RIFF/WAVE/data size/PCM → 总 41/41。
- DemoWhatsAppBridge 构造可选 voiceNoteFile，init 写入 cache；DemoFixtures.messages 追加 Maya PTT fixture（msgType PTT、durationSec=2、localPath、mediaState=DOWNLOADED）；WebViewModel 传 cache 文件。真实 Wupp 逻辑不变。
- 5554 proto 运行时：Maya 会话播放前 `播放语音 · 2s`（desc 播放语音）→ 点击 +0.6s `正在播放…`（desc 暂停语音）→ +3.6s 自动恢复 `播放语音 · 2s`（desc 播放语音），无 FATAL；测后卸载 proto，release 保持 v1.15.1。
- `versionCode 87 / 1.15.1-compose`；APK 69,522,042 bytes / SHA-256 `7f2815306701616620070d847c329da337e4a653e911738b4c461c574f22cbb2`；不新增 ui-motion。边界：Demo WAV；真实语音下载/格式/切会话释放未单独验；真实 Wupp/OTA 待重配。

## v1.15.0-compose · 2026-12-21 · 出站文件保留并显示原始文件名

### Added / Verified
- Store.sendMedia 增 fileName（空白回退路径文件名）→ 乐观 WebMessage.fileName；Wupp 本地媒体消息 fileName=file.name。
- ChatScreen onSendImage(path,mime,caption,fileName)；copyPickedFileToCache 返回 Triple，用 OpenableColumns.DISPLAY_NAME 取原名（失败回退 cache 名）；WebApp 两处传 fileName；MessageBubble 对 DOCUMENT 显示 `📎 <fileName>`。
- 新断言 fileName=="report.pdf"；总 40/40；`versionCode 86 / 1.15.0-compose`；APK 69,522,042 bytes / SHA-256 `77ad524b8c6e1f23439cc43a39fc0b72f59445c9e70dbaa205c7b0cb8d77f51d`；不新增 ui-motion。
- proto 运行时：DocumentsUI 选 runtime-note.txt → 气泡真实显示 `📎 runtime-note.txt` + `📄 文件` + Read ticks、无 FATAL；截图 screenshots/v150-demo-doc-name.png；测后卸载 proto，release 保持 v1.15.0。边界：Demo-only，真实 Wupp/OTA 待重新扫码。

## v1.14.4-compose · 2026-12-21 · Demo 号码查询 + 运行时验收

### Added / Verified
- DemoWhatsAppBridge.verifyPhoneNumbers：非空查询返回确定性 PhoneLookupResult（普通号码→member1@demo.local, isIn=true, businessName=Demo on WhatsApp；含 0000→未注册）；真实 Wupp 不变。
- 5554 proto 运行时：New chat→StartChatSheet（Start a chat / 手机号 EditText / 查询按钮）→输入 15551234567→查询→真实节点 `15551234567 · 在 WhatsApp · Demo on WhatsApp` + `查询结果…`；无 FATAL；截图 `screenshots/v144-demo-phone-query.png`；测后卸载 proto、release 保持 v1.14.4。
- 单测 40/40；`versionCode 85 / 1.14.4-compose`；APK 69,522,046 bytes / SHA-256 `3aac32916c419cd370df34971eb9579d273bb7abe56728c8a1419f338179784b`；不新增 ui-motion。边界：Demo-only，真实 verifyNumbersOnWhatsApp/OTA 待扫码。

## v1.14.3-compose · 2026-12-21 · Demo 出站媒体事件 + 选图/caption 运行时验收

### Added / Verified
- DemoWhatsAppBridge.sendMedia：linked 时接受并异步 emit MessageChanged Sent(350ms)→Delivered(+700ms)→Read(+900ms)；未 linked 返回 demo-not-linked；真实 Wupp.sendMedia 未改。
- 5554 proto 运行时：Maya Chen 会话输入 caption `Runtime caption sixteen`→Attach 面板（Photos & videos/Camera/Document/Location/Contact）→Photopicker 选测试 PNG→气泡显示 `Runtime caption sixteen,` + 图片、EditText 清空、状态 ticks content-desc `Read`、无 FATAL；截图 `screenshots/v143-demo-outgoing-image.png`；测后卸载 proto、删测试图、release 保持 v1.14.3。
- 单测 40/40；`versionCode 84 / 1.14.3-compose`；APK 69,522,046 bytes / SHA-256 `3601c1c4f6aff39e1d34017ce7e451d0a602a4abe1fce569845632262d74e163`；不新增 ui-motion。

### Boundary
- 运行时为 DemoWhatsAppBridge（本地 fixtures + 测试 PNG），不等于真实 WhatsApp 协议；真实 Wupp sendMediaMessage/own_echo/服务端回执、文档选择器、语音播放、OTA 仍待 release 重新扫码。

## v1.14.2-compose · 2026-12-21 · Demo 群资料 + 群资料面板运行时验收

### Added
- DemoWhatsAppBridge.fetchGroupSummary：design/weekend/book-club/old-projects 返回确定性 GroupSummary（Me (demo) 管理员 + 固定成员姓名/管理员/JID、description `Demo group · local fixtures only`）；非群 null。真实 Wupp 逻辑未改。
- 单测 40/40；`versionCode 83 / 1.14.2-compose`；APK 69,522,046 bytes / SHA-256 `6c5963013ac594143b4cf15f75434bcb65a62cd9b056d3d29f3042f1e401eb14`；不新增 ui-motion。

### Verification
- 5554：release v1.14.2 安装成功；proto 包并存入 Demo → Design Crew → chips `免打扰/归档/群资料` → 群资料面板真实显示 `5 位成员 · 2 位管理员`、简介、5 位成员姓名+JID+管理员 badge、关闭，无 FATAL；测后卸载 proto。截图 `screenshots/v142-demo-group-info.png`。
- 边界：群资料运行时为 Demo bridge（fixtures）；真实 Wupp getGroupInfoJson/resolveParticipantNamesJson 仍待扫码后验证；应用内 OTA 未测。

## v1.14.1-compose · 2026-12-21 · 附件草稿 caption + 自己回显去重

### Fixed / Added
- ChatScreen.onSendImage 改为 (path,mime,caption)；图片/文档选择器复制成功后取 draft.trim() 作为 caption→Store.sendMedia，非空清空草稿；WebApp 两处传入 caption。
- Wupp onMessage：pendingServerToLocal[id] 命中已有乐观本地消息时记录 seenIds/senderByMessage、ring SKIP_MESSAGE own_echo 并跳过，避免原生自己消息回显追加重复气泡；回执仍映射更新本地气泡。
- 测试 outgoingImageCarriesDraftCaptionToBridge（+mediaSendCaptions 记录）；总 **40/40**；`versionCode 82 / 1.14.1-compose`；APK 69,522,042 bytes / SHA-256 `bf93797184f27e67c04607c154aa53cec1f896494a1f88b933a674b35d91be57`；不新增 ui-motion。

### Verification
- release 构建成功、单测 40/40、aapt2 code82 确认；5554 未重配停 fresh QR → caption 发送/own_echo 去重未实测；adb install -r 验证版本/QR/FGS；应用内 OTA 未测。

## v1.14.0-compose · 2026-12-21 · 附件发送：文件/文档

### Added
- Store/Wupp sendMedia 按 MIME 归类：image/* IMAGE、video/* VIDEO、audio/* AUDIO、其他 DOCUMENT；占位文本 `📄 文件`。
- ChatScreen 抽出 copyPickedFileToCache（pdf/docx/xlsx/zip/txt/mp4/m4a/bin 扩展名）；新增 documentPicker GetContent("*/*")；附件面板“文件”启用，复制失败提示 `读取所选文件失败`；相机/语音/位置/联系人仍不可用。
- 新单测 `outgoingDocumentUsesDocumentKindAndFilePlaceholder`；总 **39/39**；`versionCode 81 / 1.14.0-compose`；APK 69,522,042 bytes / SHA-256 `281050fdb862f5694338ef2dbf1df967148b0c8f6ca9d16b2c07721483db1169`；不新增 ui-motion。

### Verification
- release 构建成功、单测 39/39、aapt2 code81 确认；5554 未重配停 fresh QR → 文件选择/复制/真实 sendMediaMessage 未实测；adb install -r 验证版本/QR/FGS；应用内 OTA 未测。限制：文档无大小/缩略图/打开按钮；无 caption/预览；真实附件发送未验；既有未验项延续。

## v1.13.1-compose · 2026-12-21 · 群成员名称解析接桥

### Added
- `GroupParticipant.name`；`parseGroupInfoJson` 读可选 name；`parseParticipantNamesJson` 解析 resolveParticipantNamesJson（name→savedName→pushName，空白跳过）。
- `WhatsAppBridge.resolveParticipantNames(jids)`；Demo 空；Wupp 调 `Whatsbridge.resolveParticipantNamesJson(csv)`（去重前100 JID、IO、容错）。
- Store.loadGroupSummary 成功后按 jid/phoneJid 富化成员名（失败回退 JID）；GroupInfoSheet 主行姓名+次行小号 JID。
- ContactRulesTest 新测试 + WebClientStoreTest 群资料测试增断言；总 **38/38**；`versionCode 80 / 1.13.1-compose`；APK 69,505,658 bytes / SHA-256 `51c49289b1f38cde9408ff1c84a5737aa14b90825ec35e4e95a031ad9c7386c9`；不新增 ui-motion。

### Verification
- release 构建成功、单测 38/38、aapt2 code80 确认；5554 未重配停 fresh QR → 真实姓名解析/显示未实测；adb install -r 验证版本/QR/FGS；应用内 OTA 未测。头像未接、最多前100 JID；既有未验项延续。

## v1.13.0-compose · 2026-12-21 · /ui-motion 第三期：底部 Tab 内容切换过渡

### Added
- MotionTokens：`PAGE_FADE_MS=220, PAGE_FADE_OUT_MS=120, PAGE_SCALE_FROM=0.985f`。
- WebApp HomeSurface compact：`AnimatedContent(targetState=homeTab, transitionSpec=...)` 包裹 UpdatesPane/SettingsPane/chatList/ChatScreen；新页 `fadeIn(tween(220)) + scaleIn(0.985→1)` togetherWith 旧页 `fadeOut(tween(120))`；`LocalReduceMotion` 时 `tween(0)` 瞬时；参考 NAV-01，参数/过程为库外推导非原版提示词。
- MotionTest 新增 `pageTransitionParametersStayWithinMotionBudget`；总 **37/37**；`versionCode 79 / 1.13.0-compose`；APK 69,505,658 bytes / SHA-256 `0f4a842eb017e55503770908a7d159072f96b19f187077e3db814a45c5a92671`，同签名。

### Verification
- release 构建成功、单测 37/37、aapt2 code79 确认；5554 未重配停 fresh QR → 内容切换动效运行时未实测；adb install -r 验证版本/QR/FGS；应用内 OTA 未测。
- 限制：运行时视觉/60fps/连续点击未验；真实协议/媒体/动画/UI 与 OTA 未验项延续；环境项如实保留。

## v1.12.1-compose · 2026-12-21 · 已下载语音消息本地播放

### Added
- `MediaRules.isAudioMediaType`（PTT/AUDIO）。
- ChatScreen：MediaPlayer 语音播放状态/stopVoice/toggleVoice（重复点停止；完成释放；失败 Snackbar）；DisposableEffect(chat.id) 释放；ThreadMessageRow/MessageBubble 传 isVoicePlaying/onToggleVoice；已下载 PTT/AUDIO 显示可点击 `播放语音[ · Ns]`⇄`正在播放…`（PlayArrow/Pause + contentDescription）。
- MediaPlaceholderTest 增补音频类型断言；总 **36/36**；`versionCode 78 / 1.12.1-compose`；APK 69,505,654 bytes / SHA-256 `ce67ec744fd8720f9f7a7592e89aa0e4d919d89171ef26bb72978349b713ee46`，同签名；本版不新增 ui-motion 动效。

### Verification
- release 构建成功、单测 36/36、aapt2 code78 确认；5554 未重配停 fresh QR → 真实语音播放/完成回调/切会话释放未实测；adb install -r 验证版本/QR/FGS；应用内 OTA 未测。
- 限制：仅已下载 PTT/AUDIO；无进度/拖动/波形/倍速；无语音录制/发送；既有未验项延续。

## v1.12.0-compose · 2026-12-21 · 出站媒体第一项：系统选图发送图片

### Added
- Bridge `sendMedia(chatId,filePath,mimeType,caption,clientId)`；Demo 返回 demo-no-media-send；Wupp 校验文件→generateMessageId→`Whatsbridge.sendMediaMessage(...,qualityMode="",isVoiceNote=false,durationSec=0,waveformCsv="",messageId=...)`→serverId↔localId 映射写入加密映射→本地 WebMessage(IMAGE/VIDEO/AUDIO,localPath,mediaState=DOWNLOADED)→refresh/persist→emit Sent；失败/空返回 ack false。
- Store `sendMedia`：乐观媒体气泡（本地缩略图立即显示、status Sending、caption 或 📷 图片）、调桥、失败标 Failed；accepted 不直接升 Sent，仍由事件驱动。
- ChatScreen：`rememberLauncherForActivityResult(GetContent())` 选择 image/*→contentResolver MIME→复制 cacheDir/outgoing_*）；附件面板“照片”启用，其余仍不可用；复制失败提示；WebApp 两处接 store.sendMedia。
- `WebClientStoreTest.outgoingImageIsOptimisticAndAdvancesOnlyByEvents`；总 **36/36**；`versionCode 77 / 1.12.0-compose`；APK 69,505,658 bytes / SHA-256 `94453e51de99397dbd92d8ca9fb4b873f2612d2d0bc8b2354ecbc07a36209f36`，同签名。

### Verification
- release 构建成功、单测 36/36、aapt2 code77 确认；5554 `adb install -r` Success→versionName=1.12.0-compose、Link 页 fresh QR ImageView、FGS isForeground=true；5554 未重配停 fresh QR → 系统选图/复制/真实 sendMediaMessage 未实测；应用内 OTA 未测。
- 限制：仅图片（无压缩/质量/预览/取消/caption UI）；相机/语音/文件/位置/联系人未实现；真实协议出站图片未验；既有未验项延续；本版不新增 ui-motion 动效。

## v1.11.1-compose · 2026-12-21 · 群资料 UI 接桥闭环

### Added
- Store：`groupSummary/groupSummaryLoading/groupSummaryError`；`loadGroupSummary(groupJid)`（防重入、失败/空结果错误提示）、`clearGroupSummary()`。
- ChatScreen：群聊 `ChatActionStrip` 新增 `群资料` chip（selected=面板打开）→ `GroupInfoSheet`（ModalBottomSheet+滚动）：加载中、群名/成员数/管理员数/简介、成员 JID（前60，管理员 PillBadge）、超过60提示、错误+重试、关闭。
- WebApp 两处 ChatScreen 接 Store 状态与加载/清除回调。
- `WebClientStoreTest.groupSummaryLoadsThroughBridgeAndClearResetsState`；总单测 **35/35**；`versionCode 76 / 1.11.1-compose`；APK 69,505,658 bytes / SHA-256 `c03917cd017a7553f385df79e5e261f34adc6b3839fa801188fa0c6356ddc94e`，同签名。

### Verification
- release 构建成功、单测 35/35、aapt2 code76 确认；5554 `adb install -r` Success→versionName=1.11.1-compose、Link 页 fresh QR ImageView、FGS isForeground=true；5554 未重配 fresh QR → 群资料 chip/sheet 运行时与真实 getGroupInfoJson 未实测；应用内 OTA 未测。ui-motion 本版不新增动效。

## v1.11.0-compose · 2026-12-21 · 底部导航（聊天/更新/设置）+ /ui-motion Bottom Tab Pop

### Added
- `HomeTab { Chats("聊天"), Updates("更新"), Settings("设置") }`；`WaBottomNav`（三 tab、Role.Tab、ChatBubbleOutline/SystemUpdateAlt/Settings）。
- `HomeSurface` compact：Column(内容 + 底栏)；聊天列表显示底栏，打开 `activeChat` 时隐藏底栏；Updates → `UpdatesPane`（自动检查版本提示、检查更新、发现版本/说明、下载并校验/安装权限/系统安装器/已是最新/失败）；Settings → `SettingsPane`（版本/协议桥、同步联系人、自动更新说明、通知与隐私、关于）。宽屏 Rail 与 ⋮ RealAccountSheet 保持不变。
- `/ui-motion` 第二期：Bottom Tab Pop（参考 NAV-01/NAV-03，库外推导）——MotionTokens 新增 `NAV_ICON_SCALE_FROM=0.92f, NAV_STIFFNESS=500f, NAV_DAMPING=0.62f, NAV_FADE_MS=200`；`animateFloatAsState` 控制 pill scale 与指示 alpha，`graphicsLayer`/背景 alpha 仅动 transform/opacity；`LocalReduceMotion` 时 tween(0) 瞬时。
- 单测 34/34（无新增纯函数）；`versionCode 75 / 1.11.0-compose`；APK 69,505,658 bytes / SHA-256 `bee18c1992ab66b18fb222440be99428d89a37de6f66533f5262145c187e046e`，同签名。

### Verification
- release 构建成功、单测 34/34、aapt2 code75 确认；5554 `adb install -r` Success→versionName=1.11.0-compose、Link 页 fresh QR ImageView、FGS isForeground=true；5554 未重新扫码（fresh QR）→ 底部导航/更新页/设置页/Bottom Tab Pop 运行时未实测；应用内 OTA 未测。
- 限制：底栏仅 compact 手机；宽屏仍 Rail；无页面切换动效（一次一个动效）；UpdatesPane 与 RealAccountSheet 逻辑重复；真实协议未验项延续。

## v1.10.0-compose · 2026-12-21 · /ui-motion 第一期：Reaction Pop

### Added
- 依据 `/ui-motion`：选型 CMT-01「长按表情回应」（具体参数为库外推导，原版提示词未公开）；六段式提示词、选型理由、验收清单见 [QA-WHATSAPP-V1100.md](docs/QA-WHATSAPP-V1100.md)。
- `ui/Motion.kt`：`MotionTokens`（REACTION_SCALE_FROM=0.72、STIFFNESS=500、DAMPING=0.55、FADE_MS=180、ease-out 0.22/1/0.36/1）；`reactionSummaryLabel` 聚合。
- `ui/Theme.kt`：`LocalReduceMotion`（读取 `Settings.Global.ANIMATOR_DURATION_SCALE == 0`，remember）；`WaWebTheme` 通过 CompositionLocalProvider 提供。
- `ui/ChatScreen.kt`：`ReactionSummary`（Animatable scale/alpha；LaunchedEffect(key,reduceMotion)；并行 tween 淡入 + spring 缩放；仅 `graphicsLayer`）；MessageBubble reactions 使用该组件；reduced-motion 直接 snap 终态。
- `MotionTest` 2 项；总单测 **34/34**；`versionCode 74 / 1.10.0-compose`；APK 69,489,274 bytes / SHA-256 `fa8a141a05a66447113249206a8d02fc928b9c3d54cfbc22affb84079e373b7b`，同签名。

### Verification
- release 构建成功、单测 34/34、aapt2 code74 确认；5554 `adb install -r` Success→versionName=1.10.0-compose、Link 页 fresh QR ImageView 正常、FGS isForeground=true；5554 未重新扫码，Reaction Pop 运行时视觉/手感/真实 reactions 触发未实测（待重配补测）；应用内 OTA 未测。验收清单逐条状态见 QA-V1100（代码项通过、运行时项未验）。

## v1.9.0-compose · 2026-12-21 · 前端↔协议桥第 4 阶段：联系人/新建聊天/群资料

### Added
- `ContactRules.kt` 纯 Kotlin 解析：`PhoneLookupResult`、`GroupSummary/GroupParticipant`；`parsePhoneLookupJson`（verifyNumbersOnWhatsApp JSON 数组）、`parseGroupInfoJson`（getGroupInfoJson subject/description/participantCount/participants/isAdmin/isSuperAdmin）；畸形输入 soft-fail；JVM 单测 `ContactRulesTest` 3 项。
- `WhatsAppBridge`：`verifyPhoneNumbers(phonesCsv)`、`syncContacts()`、`fetchGroupSummary(groupJid)`；Demo 空实现。
- Wupp：分别调 `Whatsbridge.verifyNumbersOnWhatsApp`、`Whatsbridge.syncContactsAndAvatars("")`、`Whatsbridge.getGroupInfoJson`（IO+runCatching+日志；失败 empty/false/null）。
- Store：`contactLookup/contactLookupError/contactSyncing`；`lookupPhoneNumbers`、`syncContacts(onResult)`。
- WebApp `StartChatSheet`：手机号 `OutlinedTextField`、查询号码是否在 WhatsApp、同步联系人（DemoControlRow）、错误/结果列表（在 WhatsApp/未注册/商业名；已存在会话可点按打开；全新号码只显示 JID，不创建会话）。
- 总单测 **32/32**；`versionCode 73 / 1.9.0-compose`；APK 69,489,274 bytes / SHA-256 `f3f8551943aec62fe9fc4bedc1d308486b1ed6d57b46cfe482df4ce8c0f7eb88`，同签名。

### Verification
- release 构建成功、单测 32/32、aapt2 code73 确认；5554 `adb install -r` Success→versionName=1.9.0-compose、Link 页 fresh QR ImageView 正常、FGS isForeground=true；5554 未重新扫码，无已登录会话：真实号码查询/同步联系人/群资料与 v1.9.0 应用内 OTA 未实测（待重配补测）。
- 限制：群资料桥/解析已实现但尚无群聊 UI 面板；新号码不能建立新会话；联系人同步事件 UI 刷新/30s 倒计时未做；媒体出站发送/语音播放未实现；真实消息/媒体 E2E 待重配；既有环境项如实保留。

## v1.8.0-compose · 2026-12-21 · 前端↔协议桥第 3 阶段：真实媒体下载/展示 MVP

### Added
- 媒体模型：`WebMessage` 增 `msgType/mimeType/fileName/durationSec/localPath/mediaState/mediaError`；`MessageChanged` 增 mediaState/mediaLocalPath/mediaError；cache 加密持久化媒体字段。
- `WhatsAppBridge.requestMediaDownload(chatId,messageId)`；Demo 返回失败 demo-no-real-media；Wupp 解析 serverId/senderJid/timestamp 调 `Whatsbridge.requestMediaDownload`，本地 DOWNLOADING+emit。
- Wupp：MESSAGE_UPSERT 读取媒体元数据（mediaPath→DOWNLOADED）；消费 `MEDIA_DOWNLOAD_STATUS`（DOWNLOADING/FAILED+reason）与 `MEDIA_DOWNLOADED`（localPath/mimeType→DOWNLOADED）→持久化+emit MessageChanged。
- Store `requestMediaDownload` 与 MessageChanged 媒体字段应用。
- ChatScreen：点击媒体气泡/长按菜单 `下载媒体`/`重试下载媒体`；状态文案 正在下载…/下载失败：reason · 点按重试/点按下载媒体/媒体已下载；IMAGE/GIF/STICKER 本地路径用 BitmapFactory 采样（≤720px）→ Compose Image 缩略图（220×240dp max），失败降级占位；WebApp Snackbar。
- 单测新增 mediaDownloadCallsBridgeAndEventsUpdateStateAndLocalPath、mediaRulesDistinguishDownloadableAndImageTypes；总 **29/29**。
- `versionCode 72 / 1.8.0-compose`；APK 69,472,890 bytes / SHA-256 `b890370d5da48ee9b9284797f1b4b27e646ac0b98c5e63e3034b5bbe694c35fc`，同签名。

### Verification
- release 构建成功、单测 29/29、aapt2 code72 确认；5554 `adb install -r` Success→`versionName=1.8.0-compose`，cache 10 chats/57、mapping=1、`ENGINE_READY len=71`→`native event QR len=250`、Link 页 QR ImageView/Refresh QR 正常、FGS isForeground=true。5554 未重新扫码，真实媒体下载/缩略图与 v1.8.0 应用内 OTA 未实测（待重配补测）；无 mock/二维码截图公开。
- 限制：出站媒体发送/语音播放未实现；非图片无查看器；真实 MEDIA_* 路径/大图性能未实测；v1.7.0 真实消息操作 E2E 待重配；既有 QR 401 自动恢复已实测；其余环境项如实保留。

## v1.7.1-compose · 2026-12-21 · 真实 LoggedOut(401) 自动切回 fresh QR

### Fixed
- 5554 v1.7.0 实测：WhatsApp 服务端以 `Got LoggedOut connect failure … failure reason=401` 注销会话并 `Bot runner exited … ConnectFailure(LoggedOut)`；原生只以 BRIDGE_LOG 文本上报、未发 CONNECTION_STATE，Kotlin `linked` 仍为 true → UI 停旧首页不出 QR（用户“不出二维码/session halted”的真实路径之一）。
- `WuppWhatsAppBridge` BRIDGE_LOG 分支：检测 `Got LoggedOut connect failure` / `ConnectFailure(LoggedOut)`、`Bot runner exited`；命中 → linked=false；原 linked 时 emit Error("session-logged-out")+ConnectionChanged(Disconnected,error="session-logged-out")（切 LinkDeviceScreen）；LoggedOut 且未恢复过（`@Volatile loggedOutRecoveryStarted`，start()/CONNECTED 重置）→ legacyScope.launch{requestQr()} 自动走 terminal 重置→新 QR。普通 runner exited 不自动重置；同一进程仅自动恢复一次。
- `versionCode 71 / 1.7.1-compose`；APK 69,472,890 bytes / SHA-256 `6f4fa01ba30a5ee591dbdbb08949d9229c37726d3aa3277d352824d7f0bc430e`，同签名；单测仍 27/27。

### Verification
- release 构建成功、单测 27/27、aapt2 code71 确认；5554 用 `adb install -r` 安装（旧版已切 Link 无更新入口，本版应用内 OTA 未测）；**真实 LoggedOut 自动恢复实测通过**：`LoggedOut 401 detected` → terminal reset → `ENGINE_READY len=71` → `native event QR len=250`；UI 自动 Link 页显示二维码/Refresh QR；wa_rust.db/companion config 重建 13:28，cache 16539B/映射 255B 保留；二维码未截图/未提交。v1.7.0 真实消息操作端到端因 5554 会话被服务端注销未完成，待用户重新扫码后复测（当前 27 单测 + Demo/UI 逻辑覆盖）。
- 限制：服务端 401 后必须重新扫码才能恢复真实出站；若 405/TemporaryBan 仍需进一步处理；既有环境项/未加密旧数据/媒体占位等如实保留。

## v1.7.0-compose · 2026-12-21 · 前端↔协议桥第 2 阶段：消息操作 + 原生事件

### Added
- `Models.kt`：`MessageReaction(emoji,senderKey,senderName?,fromMe)`；`WebMessage.isRevoked/reactions`；`BridgeEvent.MessageChanged.revoked/reactions`；Store 应用并刷新 chat summary；Wupp cache 消息 JSON 读写 edited/isRevoked/reactions（仍 `CTENC1:` 加密）。
- `WhatsAppBridge`：`revokeMessage/editMessage/sendReaction`；Demo 本地 emit；Wupp 调 `Whatsbridge.revokeMessage/editMessage/sendReaction`（IO，serverId 反向映射，senderJid/fromMe 解析）并本地回写/加密持久化/emit，echo 幂等。
- Wupp 原生事件处理：`MESSAGE_EDIT`（targetMessageId/newBody→text/edited）、`MESSAGE_REVOKE`（isDeleteForMe 移除 local；否则 isRevoked+“此消息已撤回”）、`MESSAGE_REACTION`（按 sender/fromMe 增删/替换 emoji）；目标经 pendingServerToLocal 映射；缺失写 ring `EDIT_MISS/REVOKE_MISS/REACTION_MISS`。
- `WebClientStore`：`revokeMessage/editMessage/reactToMessage`（onResult）；`deleteLocal` 现在 refresh summary + persist（仅本地删除重启不再复现）。
- `ChatScreen`：长按菜单 `👍 表情反应`⇄`取消 👍`、自己且未撤回的 `撤回`/`编辑`、`删除（仅本地）`；编辑 `AlertDialog+OutlinedTextField`；气泡斜体 `此消息已撤回` 与 reaction 聚合显示；WebApp 两处调用点接入 Snackbar 成功/失败提示。
- 单测 WebClientStoreTest 新增消息操作链路测试；总 **27/27**。
- `versionCode 70 / 1.7.0-compose`；APK 69,472,890 bytes / SHA-256 `0f42e9e0fa2feeb5278f5ea1e53481dc54fbf32f6d374d75ccf5ec7538d717ac`，同签名。

### Verification
- release 构建成功、单测 27/27、aapt2 code70 确认；待/已追加：5554 v1.6.1→v1.7.0 真实 OTA；QA 群自有消息 👍/编辑/撤回→UI 占位与 label→重启持久化；logcat 原生事件；回归 FGS/密文。
- 未验/限制：对方入站 edit/revoke/reaction 未由第二客户端真实触发；删除仅本地；reaction 仅固定 👍；无编辑/撤回历史版本；QR terminal 待用户真机；通知权限/无定时唤醒/旧数据未加密/媒体占位/arm64 等环境项如实保留。

## v1.6.1-compose · 2026-12-21 · 会话操作重启持久化修复（pin/mute/archive flags）

### Fixed
- v1.6.0 实测：chips 置顶/免打扰/归档即时回写正常（PIN/MUTE 原生 `CHAT_META_UPDATE` 事件已见），但 force-stop 重启后复位。
- 根因：`persistLocked()` 写 chat JSON 缺 `isPinned/isMuted/isArchived/isFavorite/unreadCount`；`loadSeedIfPresent()` 未恢复这些字段。
- 修复：persist 增写 5 字段（仍整体 `CTENC1:` AES-GCM 加密）；load 恢复以上 flags（旧 cache 缺失默认 false/0）。
- `versionCode 69 / 1.6.1-compose`；APK 69,456,506 bytes / SHA-256 `4d4f0e96af0ca8016dbce29de0ea2aeb91babd729d018a4ea1948af091afdfff`，同签名。

### Verification
- release 构建、单测 26/26、aapt2 code69 确认；**v1.6.0→v1.6.1 真实 OTA 通过**（首次发现、code69）；置顶/免打扰/归档 chips 即时回写（PIN/MUTE 原生事件）→ force-stop 重启 chips 保持 `取消置顶 / 取消免打扰 / 取消归档`、列表 `Archived / 1 archived`；取消归档/免打扰/置顶恢复初始（原生 ARCHIVE/MUTE 事件到达）、Archived 行消失；最终重启回到初始 `置顶 / 免打扰 / 归档`、cache 10 chats/57、mapping=1、CONNECTED、FGS、`CTENC1:` 密文保持。截图 `v160-chat-actions-initial/active/restored.png`、`v160-updater-available-real.png`；`v160-archive-list.png` 含真实联系人列表未提交。

## v1.6.0-compose · 2026-12-21 · 前端↔协议桥第 1 阶段：会话操作（置顶/免打扰/归档）

### Added
- `WhatsAppBridge`：`setPinned/setMuted/setArchived(chatId, value): Boolean`。
- `WuppWhatsAppBridge`：`applyChatFlag` 在 IO 调真实桥 `Whatsbridge.pinChat/muteChat/archiveChat`；异常记录并 false；成功后本地更新 `isPinned/isMuted/isArchived`、`persistLocked()` 加密持久化、`emit(ChatsReplaced)` 立即刷新 UI；与原生 `CHAT_META_UPDATE`（PIN/MUTE/ARCHIVE）幂等。`DemoWhatsAppBridge` 保存 demoChats 并同样 emit。
- `WebClientStore`：`setPinned/setMuted/setArchived(chatId, value, onResult)`，桥调用结果回调 UI。
- `ChatScreen`：新增 `onTogglePinned/onToggleMuted/onToggleArchived`；头部下 `ChatActionStrip`（可滚动 WaFilterChip）：置顶/取消置顶、免打扰/取消免打扰、归档/取消归档；WebApp 两处调用点接入，成功/失败 Snackbar。
- 单测 `WebClientStoreTest.conversationActionsCallBridgeAndMetaEventsUpdateUiState` + RecordingBridge 记录调用；总 **26/26**。
- `versionCode 68 / 1.6.0-compose`；APK 69,456,506 bytes / SHA-256 `da980b3daf54d65d46d7a0003d51b5bbba02b1497838f8df6fc5359ffe186a39`，同签名。

### Verification
- release 构建成功、单测 26/26、aapt2 code68 确认；待/已追加：5554 v1.5.0→v1.6.0 真实 OTA、QA 群置顶/免打扰/归档往返、UI 回写、重启持久化、恢复初始状态、回归。
- 未验/限制：服务端多设备同步未独立核实；QR terminal 重置待用户真机；通知权限被拒/无定时唤醒；旧数据未加密；媒体占位；arm64/TalkBack 音频/真机性能环境限制；独立第三方客户端。

## v1.5.0-compose · 2026-12-21 · 通知直达会话 + 自动更新 App 内闭环

### Added
- `AppIntents`（`com.ctomall.waweb`）：`EXTRA_OPEN_CHAT="com.ctomall.waweb.OPEN_CHAT"` / `EXTRA_OPEN_UPDATES="com.ctomall.waweb.OPEN_UPDATES"`，StateFlow `openChat<String?>` / `openUpdates<Boolean>`，`handle(intent)` 一次性解析并移除 extras，`consumeChat/consumeUpdates`。
- `MainActivity.onCreate`/`onNewIntent` 调用 `AppIntents.handle(intent)`；`BridgeNotifier.contentIntent` 支持 chatId/openUpdates：incoming 通知（1001）与 read 通知（1002）带 `chatId`；更新通知（1003）带 `openUpdates=true`。
- `WaWebApp` 的 `LaunchedEffect(pendingChatId,isLinked,chats,archivedChats)`：已登录且会话存在于 chats/archivedChats → `store.openChat(target)+consumeChat`；chats 已加载但找不到 → 清除陈旧深链；未登录/未加载等待。
- `AutoUpdateScheduler.availableVersion: StateFlow<String?>` + `refreshAvailable(context)`：maybeCheck 开始恢复 prefs 的 availableVersionName，Available 写入/ Latest 清空。
- `UpdateAvailableBanner`（Components.kt）+ `ChatListPane` 可选 `updateAvailableVersion/onOpenUpdates`：搜索框下“发现新版本 X · 查看更新”（demo 模式不显示）。
- `HomeSurface` 接 `openUpdatesRequested`、availableVersion；点击横幅或通知 → 打开 RealAccountSheet、`updateCheckToken += 1`、`AutoUpdateScheduler` 请求消费；`RealAccountSheet` 新增 `autoCheckToken` + `LaunchedEffect` 自动检查，显示发现版本与“下载并安装”（用户确认安装，不静默安装）。
- `versionCode 67 / 1.5.0-compose`；APK 69,440,126 bytes / SHA-256 `d5029eb98bb2cf06ad37cad23143e0997ef8060b328c80bc547b65a43ae40dc6`，同签名。

### Verification
- release 构建成功；单测 25/25；aapt2 code67 确认。
- **5554 v1.4.0→v1.5.0 真实 OTA 通过**（首次发现、code67、cache 10 chats/57、mapping=1、CONNECTED、FGS）。**OPEN_CHAT 深链实测**：显式 Intent（与通知相同 extras）直达 QA 群会话（截图 v150-deeplink-chat.png）。**OPEN_UPDATES 实测**：打开更新面板自动检查 `已是最新版本（当前 1.5.0-compose）`。**mock end-to-end（code68 / 1.5.1-mock）**：`result=Available`、prefs 68、通知 id9001、App 横幅 `发现新版本 1.5.1-mock · 查看更新` 实际显示；点横幅→面板自动检查显示 `发现新版本 1.5.1-mock`/`下载并安装 1.5.1-mock`；关闭后点更新通知→同样直达面板并 AUTO_CANCEL；清理后默认源 `Latest`、prefs 仅 lastCheckAt、横幅消失、无更新通知、无 reverse；cache/映射密文/FGS 回归通过。未真实下载/安装 mock APK（沿用既有 PreviewUpdater 下载安装路径）。
- 未验/限制：QR terminal 重置仍需用户真机复测；通知权限被拒/force-stop 恢复；无 BOOT/WorkManager 定时唤醒；旧 seed/协议 DB/ring log 未加密；媒体仅占位；arm64 真机/TalkBack 音频/真机性能环境限制；独立第三方客户端。

## v1.4.0-compose · 2026-12-21 · 不出二维码修复（失效会话重置）+ 自动检查更新

### Fixed / Added
- **不出二维码修复**：`requestQr()` terminal 分支（session halted/runner exited/not initialized）由“只重 initClient 再连旧凭据”改为：`linked=false/selfJid=null` → best-effort `Whatsbridge.logoutClient()` → `Whatsbridge.shutdownClient()` → 仅删除 `wa_rust.db`/`-wal`/`-shm` 与 `android_companion_mode.json` → `writeCompanionConfig(dir)` 重建 fresh companion profile（不再复制旧 `wa_mobile.db`）→ `initClient` → `connectClient` → 原生桥全新未登录会话生成新 QR。cache/seed/server-id 映射/ring log 保留。
- **自动检查更新**：新增 `AutoUpdateScheduler`（`com.ctomall.waweb`）：`BridgeKeepAliveService.onCreate()` 与 `MainActivity.onCreate()` 调 `maybeCheck`；IO 异步 + SharedPreferences `ctomall_auto_update.lastCheckAt` 6h 节流；调用 `PreviewUpdater.check(app, PreviewOtaConfig.manifestUrl(app))`（沿用 `?cb=`）；`Available`→保存 availableVersionName/Code 并发通知；`Latest`→清除存储；`Failed`→仅日志。手动检查/下载安装不变。
- 新通知渠道 `app_updates`（应用更新 DEFAULT）；`BridgeNotifier.notifyUpdateAvailable` id 9001，标题 `Ctomall AI 更新`、正文 `发现新版本 <versionName>，点击检查更新`、点击回 MainActivity、VISIBILITY_PRIVATE + publicVersion“有新版本可用”；不依赖前后台。
- `AutoUpdatePolicy.kt` 纯函数 `shouldAutoCheck(now,last,interval)` + `AutoUpdatePolicyTest` 3 项；总单测 **25/25**。
- `versionCode 66 / 1.4.0-compose`；APK 69,440,126 bytes / SHA-256 `475dcc30925c5a54add80d873de566be2a8cc546e4eebde1880d3739b3bba815`，同签名。

### Verification
- release 构建成功；`:waweb:testDebugUnitTest` **25/25**；aapt2 code66 确认。
- **5554 v1.3.2→v1.4.0 真实 OTA 通过**（首次检查即发现 1.4.0、code66）；默认 GitHub 自动检查 `result=Latest`、prefs lastCheckAt、无更新通知；**mock code67/1.4.1-mock 自动更新实测**：`result=Available`、prefs availableVersionName/Code 写入、NotificationRecord id9001 channel app_updates 标题 `Ctomall AI 更新`/正文 `发现新版本 1.4.1-mock，点击检查更新`、点击回 MainActivity 且通知消失；清理 override/reverse/auto prefs 后默认源 `result=Latest`；cache 10 chats/57、mapping=1、CONNECTED、FGS、两文件 CTENC1 密文回归通过。截图 `v140-updater-available-real.png`。**QR 重置未在 5554 复现 terminal，需用户真机验证**。
- 未验/限制：用户真机 terminal 状态重置后生成 QR 需实机复测（5554 已登录未复现）；若 ClientOutdated 405 可能仍需升级 appVersion/桥；通知权限被拒或 force-stop 后无定时唤醒；旧 seed/协议 DB/ring log 未加密；arm64/TalkBack 音频/真机性能环境限制；独立第三方客户端。

## v1.3.2-compose · 2026-12-21 · 冷启动优化维护版（IO 线程化加密加载/迁移/FGS）

### Changed
- `WuppWhatsAppBridge.start()`：将 `loadServerIdsLocked()`（Keystore 解密映射）、`BridgeKeepAliveService.start()`、`ensureSessionMigration()`、`ensureLegacyExportAndWait()`、`loadSeedIfPresent()`（Keystore 解密 cache+JSON+加密重写）整体移入 `withContext(Dispatchers.IO)`，仅先 `emit(Starting)`；行为/顺序/数据格式不变，避免阻塞首帧。
- 背景：v1.3.1 实测性能对比冷启 4693–6424ms（v1.0.3 基线 2153–2529ms）、PSS 62,793KB、gfxinfo 25帧/23janky；主线程加密加载是嫌疑之一。
- `versionCode 65 / 1.3.2-compose`；APK 69,440,126 bytes / SHA-256 `6c63bd6bd122e01d15fd78a33cb4ac516f7fe86ff16d56fc1aa0bd01c0a8c864`，同签名。

### Verification
- release 构建、单测 22/22、aapt2 code65 确认；v1.3.1→v1.3.2 真实 OTA 通过（首次发现 1.3.2、code65、cache 10 chats/57、mapping=1、CONNECTED、FGS、两文件 CTENC1 密文）。性能复测：冷启 2880/3211/3162ms（v1.3.1 4693–6424ms；v1.0.3 基线 2153–2529ms）；PSS 61,725KB（v1.3.1 62,793KB；基线 61,552KB）；gfxinfo 31帧/31 janky、p50 109/p90 300/p95 750/p99 800ms（v1.3.1 p50 133/p90 1100；基线 p50 77/p90 550）——冷启/分位改善，jank 比例仍高不声称达真机性能。详见 QA-V132。

## v1.3.1-compose · 2026-12-21 · 加密迁移修复（server-id 映射回写加密）

### Fixed
- v1.3.0 实测：cache 自动迁移加密 `CTENC1:hRdZaXSM…`（14907B）并重启解密加载 10 chats/55 成功；但 `ctomall_server_ids_v1.json` 仍为旧明文（158B，前缀 `{"serverToLocal":`）——`loadServerIdsLocked` 读取明文后未回写加密。
- 修复：`loadServerIdsLocked` 成功解析后，若 `!LocalSecretCodec.isEncrypted(stored)` 立即 `persistServerIdsLocked()` 重写为 `CTENC1:` 密文；解密失败保持文件不动。
- `versionCode 64 / 1.3.1-compose`；APK 69,440,122 bytes / SHA-256 `594cf06e3354d48d75a529c0fd6d7d27f4bc9b51dc04cafd133c39153325630d`，同签名；其余保持 v1.3.0。

### Verification
- release 构建；`:waweb:testDebugUnitTest` 22/22；aapt2 code64 确认。
- v1.3.0 OTA 实测已通过（首次发现、code63、cache 加密迁移/重启解密、FGS/CONNECTED）；v1.3.1 发布后 v1.3.0→v1.3.1 真实 OTA、映射 `CTENC1:` 前缀、重启解密、性能对比结果追加。

## v1.3.0-compose · 2026-12-21 · 最终加固：缓存/映射 AES-GCM 加密 + 通知锁屏隐私

### Added / Security
- 新增 `LocalSecretCodec`：复用 Android Keystore 保护的 `StoreKey.hex(context)` 32B 密钥，AES-256-GCM（12B SecureRandom IV，128-bit tag），`CTENC1:` + Base64；`persistLocked()`/`persistServerIdsLocked()` 写密文；`loadSeedIfPresent()`/`loadServerIdsLocked()` 解密读取；旧明文 cache/映射自动解析并立即重写加密；解密失败保持原文件不覆盖/不加载。
- `bridge_events_ring.log` 仅存摘要不含正文（既有）；旧 seed、wa_rust.db/wa_mobile.db/glass.db、ring log 未加密（app-private，allowBackup=false）——如实记录。
- 通知锁屏隐私：incoming/read 通知 `setVisibility(VISIBILITY_PRIVATE)` + `setPublicVersion` 通用脱敏（有新消息/有新的已读回执）。
- `versionCode 63 / 1.3.0-compose`；APK 69,440,122 bytes / SHA-256 `8ef52f10f89347462aed61bdbe6c0e7c10f2e914d0932d3c498f7e4a3ae48b14`，同签名。

### Verification
- release 构建成功；`:waweb:testDebugUnitTest` **22/22**（LocalSecretCodecTest 4 新增；另有 OtaUrlTest 3/BridgeRecoveryTest 2/MediaPlaceholderTest 4/ReceiptRulesTest 4/WebClientStoreTest 5）；aapt2 code63 确认。
- 5554 明文 cache/server-id 已备份 host；v1.2.2→v1.3.0 真实应用内 OTA、自动加密迁移、重启解密、性能对比、通知隐私字段验证发布后追加。

### Known limitations
- 旧 seed/协议 DB/ring log 未加密；媒体仅占位；真实媒体未复测；用户真机 server-verdict 根因日志未取得（ClientOutdated 405 可能需 appVersion/桥升级）；通知被拒/force-stop 恢复未验；arm64 真机、TalkBack 音频、真机性能环境限制；独立第三方客户端。

## v1.2.2-compose · 2026-12-21 · 媒体占位 MVP + server-verdict 恢复

### Added / Fixed
- 媒体占位 MVP：新增 `mediaPlaceholderFor(msgType,fileName,durationSec)`（IMAGE/GIF→📷、VIDEO→🎥、PTT/AUDIO→🎤[·Ns]、STICKER→📌、DOCUMENT→📄[·文件名]；UNKNOWN/TEXT/其他 null）；onMessage 空 body 媒体用占位文本正常映射进入 cache/UI/通知，不再 empty_body skip；UNKNOWN 协议 stub 与空 TEXT 仍 skip。未下载/渲染/播放真实媒体，不支持发送附件。
- server-verdict 恢复（用户真机截图 `session halted by server verdict — re-link or update client`）：新增 `BridgeRecovery.kt isTerminalBridgeConnectError`；`requestQr()` 遇 terminal 错误重新 `initClient`（重置 terminal_stop）再 `connectClient()` 取新 QR；非 terminal 仍仅报错；CONNECTION_STATE 新增 TEMPORARY_BAN/CLIENT_OUTDATED → linked=false + Error(temporary-ban/client-outdated)。
- `versionCode 62 / 1.2.2-compose`；APK 69,423,738 bytes / SHA-256 `19e5226a10e30ac22fa6d9fc2e6a1b03e4c39ea2cbaf35fbc735cf9885ba806d`，同签名。

### Verification
- release 构建成功；`:waweb:testDebugUnitTest` **18/18**（OtaUrlTest 3 + BridgeRecoveryTest 2 + MediaPlaceholderTest 4 + ReceiptRulesTest 4 + WebClientStoreTest 5）；aapt2 code62 确认。
- 5554 v1.2.1（含 cb）→v1.2.2 真实 OTA 通过（首次检查即发现 1.2.2、code62；POST_NOTIFICATIONS granted；FGS isForeground=true foregroundId=41；映射 loaded=1；cache 10 chats/55、CONNECTED）；截图 `v122-updater-available-real.png`、`v122-account-after-ota.png`。媒体真实到达尚未复测（单测覆盖占位）；用户真机 server verdict 根因日志未取得、本机 5554 未复现；若为 ClientOutdated 405 仍需更新 appVersion/桥。

## v1.2.1-compose · 2026-12-21 · 后台保活 + 入站/READ 通知

### Added
- `BridgeKeepAliveService`（FGS dataSync，START_STICKY，低重要常驻通知「正在保持 WhatsApp 连接」，点击回 MainActivity）；`WuppWhatsAppBridge.start()` 启动。
- `BridgeNotifier`/`AppVisibility`：通知渠道 bridge_keepalive/incoming_messages/read_receipts；live 入站文本（非 history、!fromMe）在 App 不可见时发 HIGH 通知（BigTextStyle、会话名标题、点击回 MainActivity）；真实 READ 状态推进时在后台发静默通知；onHistoryBatch 传 allowNotify=false 防历史刷屏；READ_SELF/DELIVERED/peer_msg 不发已读通知。
- Manifest：POST_NOTIFICATIONS、`.BridgeKeepAliveService`、MainActivity launchMode=singleTop；MainActivity onResume/onPause 维护 AppVisibility，Android 13+ 请求 POST_NOTIFICATIONS。
- `versionCode 61 / 1.2.1-compose`；APK 69,423,738 bytes / SHA-256 `504d0e30af10230efb3e81c9f5861ede7307b790ee8aa6f878ab00506a6b77e4`，同签名。

### Verification
- release 构建成功；`:waweb:testDebugUnitTest` 12/12；aapt2 确认 code61/1.2.1-compose 与 POST_NOTIFICATIONS/FOREGROUND_SERVICE 权限。
- **发布后实测**：5554 v1.2.0（含 cb）→v1.2.1 首次检查即发现 1.2.1（cache-bust 生效）→ OTA 成功→代码61；Android 13 通知权限弹窗 Allow→granted；FGS `isForeground=true foregroundId=41` + bridge_keepalive 通知；退后台后真实入站触发 incoming_messages ×2（HIGH/BigTextStyle）+ 真实 READ 触发 read_receipts ×1（静默 `对方已读你在「…」发送的消息`）+ keepalive 持续；点击 read 通知回到 MainActivity；再按 HOME 后 FGS 仍运行。真实通知栏截图/原始 cache 含隐私不提交。

### Known limitations
- 通知权限被拒时 FGS 可运行但通知不可见；force-stop/划掉应用会停止 FGS/桥（本次验证 HOME/锁屏后台）；环境项（arm64 真机/TalkBack 音频/真机性能）仍受限。

## v1.2.0-compose · 2026-12-21 · READ-after-restart 闭环 + manifest CDN cache-bust

### Added / Fixed
- **READ-after-restart 最终验证成功**：v1.1.3 新消息 `v1.1.3 read-after-restart 1110`（local-233a… ↔ serverId 3EB09C216E6C680E1D9998）重启后收到真实对方 READ：ring `RECEIPT type=READ … isPrimaryActive=false sender=8613370968882 ids=["3EB09C216E6C680E1D9998"]`，cache 本地 id 消息 **delivered→read**（cache 6 chats/48）。映射持久化修复端到端闭环。
- **manifest CDN 旧缓存修复**：新增 `OtaUrl.kt` `withManifestCacheBust(manifestUrl, nonce)`（追加 `cb=<timestamp>`，已有查询用 `&`，保留 fragment）；`PreviewUpdater.check` 每次使用该 URL 绕过 GitHub `releases/latest/download` 发布后短时旧缓存。新增 `OtaUrlTest` 3 项。
- `versionCode 60 / 1.2.0-compose`；APK 69,423,654 bytes / SHA-256 `744785cb1fa1b7a0ea7517fd3a0aeecfe481214336de3189f96b3d5e78f51a7d`，同签名；其余保持 v1.1.3。

### Verification
- release 构建成功；`:waweb:testDebugUnitTest` **12/12**（OtaUrlTest 3 + ReceiptRulesTest 4 + WebClientStoreTest 5）；aapt2 确认 code60 / 1.2.0-compose。
- 真实 READ-after-restart/cache 状态/ring 证据见 [QA-WHATSAPP-V113.md](docs/QA-WHATSAPP-V113.md)；v1.1.3→v1.2.0 真实应用内 OTA 通过（旧 v1.1.3 二进制首次检查仍命中 CDN 旧缓存，重试后升级；重启 `server id map loaded mappings=1`、cache 6/48、新消息 read、CONNECTED）；v1.2.0 logging mock 验证实际请求 `/update.json?cb=1797823339763`、显示 `发现新版本 1.2.1-mock`。截图 `v120-updater-available-real.png`、`v120-ota-after-upgrade.png`。

### Known limitations
- arm64 真机、TalkBack 实际音频朗读、真机性能基准（环境限制）；自动旧历史导出仅旧 app 升级、含旧 QA seed；少量 demo 仅 proto；独立第三方客户端。修复前 v1.0.1 test 0925 保留 delivered。

## v1.1.3-compose · 2026-12-21 · READ 回执/服务端↔本地 id 映射持久化修复

### Added / Fixed
- 真实世界首次收到对方 READ 回执（5554，11:00:47，sender=8613370968882, isPrimaryActive=false, 含 `测试` id 3AFA8BC5…）；`测试` cache/UI 由 delivered→read；同时收到真实 live 入站 `安排`（fromMe=false）→ cache 6 chats/47，UI 群聊显示 `测试 10:47 / 安排 11:00`（截图 `screenshots/v112-live-read-incoming-5554.png`）。
- 发现并修复：`pendingServerToLocal`/`pendingChatForServer` 仅内存，重启/OTA 后本地发送 id 无法被 READ/DELIVERED 回执匹配（`v1.0.1 test 0925` 仍 local…/delivered，尽管 READ ids 含其服务器 id 3EB0A979…）。
- 新增 `ctomall_server_ids_v1.json`：`persistServerIdsLocked()` 在 send 映射后落盘、`loadServerIdsLocked()` 在 start() 恢复；onReceipt 继续使用 altChat/chatForAlt/搜索逻辑。
- `versionCode 59 / 1.1.3-compose`；APK 69,423,654 bytes / SHA-256 `bd6e594e076ff896aa51d9112a09836a8d9221b0eae63252fe4dc525a7fbb4a3`，同签名。

### Verification
- release 构建成功；`:waweb:testDebugUnitTest` 8/8；aapt2 确认 code59 / 1.1.3-compose。
- v1.1.2 OTA 已在 5554 实测（v1.1.1→1.1.2，cache 6/47、CONNECTED）；v1.1.2→v1.1.3 真实 OTA 也通过（code59、cache 6/47、CONNECTED）。v1.1.3 发送新消息 `v1.1.3 read-after-restart 1110` → 映射文件 `ctomall_server_ids_v1.json` 落盘（local-233a… ↔ 3EB09C21…）→ force-stop 重启日志 `server id map loaded mappings=1`、cache 6/48、CONNECTED；等待 90s 对方尚未 READ 该新消息（仍 delivered），最终 READ-after-restart 待对方读取。

### Known limitations
- arm64 真机、TalkBack 实际音频、真机性能未验；自动旧历史导出仅旧 app 升级、含旧 QA seed；少量 demo 仅 proto；独立第三方客户端。修复前的 v1.0.1 test 0925 已错过映射，保留 delivered。

## v1.1.2-compose · 2026-12-21 · 回执规则/回归测试维护版（无用户可见行为变化）

### Changed
- 把 v1.1.1 的 `READ_SELF` 语义修复固化为纯规则 `ReceiptRules.kt`（`READ→Read`、`DELIVERED→Delivered`、`SENDER→Sent`、`READ_SELF/PLAYED_SELF/peer_msg/未知→null`）；`onReceipt` 使用该函数。
- 新增 `ReceiptRulesTest` 3 项（peer READ、READ_SELF/PLAYED_SELF、DELIVERY/SENDER/unknown peer_msg）；连同 WebClientStoreTest 5 项，单测 **8/8**。
- `versionCode 58 / 1.1.2-compose`；APK 69,423,650 bytes / SHA-256 `6d65d47b2b0e5bc8d10dc76ef8884d3b33cb6bab1f6e945d5ad123f8fdb2b9f5`，同签名；让源码（含回归测试锁定）与发行二进制一致。

### Verification
- release 构建成功；`:waweb:testDebugUnitTest` 8/8；aapt2 确认 code58 / 1.1.2-compose。
- 发布后真实应用内 OTA：5554 v1.1.1 code57 → 1.1.2-compose → 下载/校验 → 系统安装器 Update → Open → code58（发布后追加）。
- 发布前 5554 仍无实时 READ（ring 21 条，测试/DM 均 delivered；cache 6/46）。

### Known limitations
- 实时对方 READ 事件未观察（历史同步有 outgoing read 状态、单测覆盖 READ 映射）；需对方手机实际读取。
- arm64 真机、TalkBack 实际音频、真机性能未验；自动旧历史导出仅旧 app 升级、含旧 QA seed；少量 demo 仅 proto；独立第三方客户端。

## v1.1.1-compose · 2026-12-21 · READ_SELF 回执语义修复（真实事件驱动）

### Added / Fixed
- 真实 `bridge_events_ring.log` 捕获 5554 的 `RECEIPT type=READ_SELF` 事件（本账号主设备已读同步）；对照 MIT `events.rs` 的 `isPrimaryActive = ReadSelf|PlayedSelf`，修复 `onReceipt`：仅 `READ` 升 `MessageStatus.Read`，`READ_SELF`/`PLAYED_SELF` 不再被误当对方已读。
- `onReceipt` 回执会话定位增强：支持 `chatJid`、`chatForAlt[chatJid]`、`altChatJid`、`chatForAlt[altChatJid]`、`pendingChatForServer`、遍历所有 chats 按 localId/serverId 搜索。
- ring log 的 RECEIPT 摘要增加 `altChat` 与 `isPrimaryActive`。
- `versionCode 57 / 1.1.1-compose`；APK 69,423,650 bytes / SHA-256 `afbb3b3e76dba43300cee926dca293aaf016ee202e53213a6257f7516d105931`，同签名。

### Verification
- release 构建成功；`:waweb:testDebugUnitTest` 5/5；aapt2 确认 code57 / 1.1.1-compose。
- 真实 READ_SELF 事件已被 5554 ring log 记录（904B：chat=8613370968882@s.whatsapp.net / 8615315799789@s.whatsapp.net，sender=256766432426@s.whatsapp.net）。
- 真实应用内 OTA：5554 v1.1.0 code56 → 检查更新 → 发现 1.1.1-compose+notes → 下载/SHA校验 → 安装器 Update → Open → `versionName=1.1.1-compose`、cache 6/44、CONNECTED；截图 `screenshots/v111-updater-available-real.png`、`screenshots/v111-ota-after-upgrade.png`。

### Known limitations
- **真实对方 READ 回执仍未验证**（抓到的是 READ_SELF）；真实对方新入站文本未验；QR 实际扫码未验；TalkBack 实际音频未监听；arm64 无镜像未真机；性能仅模拟器基线；自动旧历史导出仅旧 app 升级且含旧 QA seed；少量 demo 仅 proto；独立第三方客户端。

## v1.1.0-compose · 2026-12-21 · 最终收尾版（跳过分支 ring log）

### Added / Changed
- `WuppWhatsAppBridge.onMessage` 的四个跳过分支（no id / no chat / empty body / already seen）也写入 `bridge_events_ring.log`，下次真实入站即使被跳过也会留下字段/原因。
- 代码审查：MIT `rustbridge` 的 `MESSAGE_UPSERT` 字段与 `onMessage` 解析一致，15 条旧跳过更可能为空 body 协议 stub/already seen，但无 payload 不确认。
- `versionCode 56 / 1.1.0-compose`；APK 69,423,650 bytes / SHA-256 `ba798ab46b3fcea95525d43e25e031621f7809b75cc6ea63036559515268da0f`，同签名；其余保持 v1.0.3。

### Verification
- release 构建成功；`:waweb:testDebugUnitTest` 5/5；aapt2 确认 code56 / 1.1.0-compose。
- 累计验收表见 [QA-WHATSAPP-V110.md](docs/QA-WHATSAPP-V110.md)：v1.0.1 自动历史迁移、v1.0.2 更新器 mock/真机 UI 清理、v1.0.3 无障碍/性能/arm64 静态、真实应用内 OTA v1.0.2→v1.0.3。
- 发布后真实应用内 OTA：5554 v1.0.3 code55 → 检查更新 → 发现 1.1.0-compose+notes → 下载/SHA校验 → 系统安装器 Update → Open → `versionName=1.1.0-compose`、cache 6/44、CONNECTED；截图 `screenshots/v110-updater-available-real.png`、`screenshots/v110-ota-after-upgrade.png`。首次检查遇 GitHub latest CDN 短时旧缓存（返回 code55），约 1 分钟后重试正常。

### Known limitations
- 真实对方新入站文本/READ 未验；QR 实际扫码配对未验；TalkBack 实际音频未监听；arm64 无镜像未真机；性能数值仅模拟器基线；自动旧历史导出仅旧 app 升级且含旧 QA seed；少量 demo 仅 proto；独立第三方客户端。

## v1.0.3-compose · 2026-12-21 · 无障碍矩阵 + 性能基线 + arm64 等效验证

### Added / Changed
- 搜索输入框增加可访问语义 `contentDescription = "Search or start a new chat"`（`R.string.search_chats`）；此前 uiautomator 中该 EditText 无 desc/hint。
- `versionCode 55 / 1.0.3-compose`；APK 69,423,654 bytes / SHA-256 `5586ab971d2ba2e954f7b3254668a3375ea5518eb3b423d52b70a62faca8f0bf`，同签名；其余保持 v1.0.2。

### Verification
- 无障碍（5554，v1.0.2 同一 UI 测；code55 再加搜索语义）：font_scale 1.3 首页/群聊/关于面板截图无截断；深色模式首页/群聊；animator=0 启动正常；TalkBack 实际启用→允许通知→Bound services TalkBack→焦点绿框落在 New chat（截图）；语义审计 clickable 子文本/desc 齐全，仅搜索框缺 desc 已在 code55 修复。截图 `screenshots/v103-a11y-font13-home.png`、`v103-a11y-font13-chat.png`、`v103-a11y-font13-account-sheet.png`、`v103-dark-home.png`、`v103-dark-chat.png`、`v103-reduced-motion-home.png`、`v103-talkback-focus.png`。
- 性能基线（5554 软件 GPU/uiautomator 开销，仅基线）：冷启动 TotalTime 2153/2329/2529 ms；meminfo Java 5,784KB/Native 12,700KB/TOTAL PSS 61,552KB/TOTAL RSS 171,932KB；gfxinfo 35 帧、29 janky、p50 77ms/p90 550ms/p95 700ms/p99 950ms；未声称优化提升。
- arm64 等效：APK 内 arm64 `libwhatsbridge_rs.so` 16,797,040B（ELF64 AArch64，导出 nativeInitClient/nativeRequestOlderMessages）、`libglassbridge.so` 8,599,752B（ELF64 AArch64，导出 WaNative_nativeStart），NEEDED liblog/libdl/libm/libc；x86_64 对应通过；无 arm64 镜像/AVD 未真机。
- `:waweb:testDebugUnitTest` 5/5；release 构建通过。
- **真实应用内 OTA 实测**：5554 v1.0.2 code54 → More options → 检查更新 → 发现 `1.0.3-compose` + release notes → 下载并安装 → 校验 → 系统安装器 Update → 安装约 4s → Open → `versionName=1.0.3-compose`；`cache loaded chats=6 messages=44`、CONNECTED、首页保留；截图 `screenshots/v103-updater-available-real.png`、`screenshots/v103-ota-after-upgrade.png`。

### Known limitations
- 真实入站/READ、QR 实际扫码、TalkBack 实际音频朗读、arm64 真机运行未验证；性能数值仅模拟器基线。
- v1.0.3 搜索框语义在 uiautomator 中位于 EditText 内子节点 View（desc=Search or start a new chat），EditText 节点本身仍空；Compose semantics 实际效果已核对。

## v1.0.2-compose · 2026-12-21 · 真实模式 UI 清理 + 内置更新入口

### Added / Changed
- 真实模式隐藏 `DemoControlsSheet`（仅 `state.isDemoTransport` 可打开）；新增 `RealAccountSheet`（Ctomall AI、版本 chip、MIT `whatsbridge_rs` 信息、检查更新、关闭）。
- 移植旧 app `PreviewUpdater`/`PreviewApkProvider` 到 `com.ctomall.ai.compose`：检查 GitHub latest `update.json`（HTTPS 重定向、清单解析、大小/SHA-256 校验）、下载到 `filesDir/ota`、`REQUEST_INSTALL_PACKAGES`/未知应用权限、content:// provider + 系统安装器。
- 新增 `bridge_events_ring.log`（app-private，≤256KB 轮转）：只记 `MESSAGE_UPSERT`/`RECEIPT` 摘要（id/chat/fromMe/bodyLen/msgType/status/type/ids），为真实入站/跳过根因提供持久化线索；BridgeProbeActivity 加 `olderChatJid/olderMsgId/olderFromMe/olderTimestampMs/olderCount` 诊断 extras。
- `versionCode 54 / 1.0.2-compose`；APK 69,423,654 bytes / SHA-256 `bc96aceebccc470ffdd6a417655ba5566d8c66c692e3b861efd2e5b2d87b6790`，同签名；

### Verification
- `:waweb:testDebugUnitTest` 5/5；release 构建成功。
- 5554 code53→code54 保留数据安装，`cache loaded 6 chats/44 msgs`、native CONNECTED、UI 正常。
- 5554 真实模式 More options 弹 RealAccountSheet：`Ctomall AI | v1.0.2-compose | 真实协议桥… | 检查更新 | 关闭 | MIT notice`（无 Demo controls）；点击检查更新 → 读取 GitHub latest（当时 v1.0.1 code53 < dev code54）→ `已是最新版本（当前 1.0.2-compose）`；截图 `screenshots/v102-account-update-sheet.png`。
- `bridge_events_ring.log` 尚无入站/回执事件，文件未创建（预期）；有事件即写。

### Known limitations
- 更新器 `Available→下载→校验→安装器` 完整分支未实测（需下一版发布后触发）；本轮只验证检查→最新。
- 真实对方新入站文本与 READ 仍未验；15 条跳过 MESSAGE_UPSERT 根因未取到；QR 实际扫码未验；自动历史导出仅旧 app 升级、含旧 QA seed；少量 demo 仅 proto；arm64 未真机；旧 iOS QA/矩阵/性能/TalkBack 未重跑；独立第三方客户端。

## v1.0.1-compose · 2026-12-21 · 旧聊天历史自动迁移

### Added / Changed
- 内嵌旧 `libglassbridge.so` 双 ABI + `com.glass.chat.WaNative/StoreKey`；新增 `com.ctomall.ai.LegacyExportService`（独立 `:legacyexport` 进程，ForegroundService dataSync）：首次升级无 seed/cache 且有旧 `glass.db` 时，用旧 Keystore 密钥启动旧桥（端口 8791），从 `/api/chats`+`/api/messages` 自动生成 `ctomall_seed_v1.json`（保留旧本地名称记忆），写完杀 helper 进程停止旧桥。
- `WuppWhatsAppBridge` 不再阻塞等待旧桥：后台 watcher 轮询 seed（≤180s），出现后 `loadSeedIfPresent()` 合并 chats/messages 并自动刷入 UI；manifest `usesCleartextTraffic=true`（仅本机旧 API）。
- `versionCode 53 / 1.0.1-compose`；APK 69,407,154 bytes / SHA-256 `21bbb4038d061cc7c9c9202ef0301b8abdee6b17297cede71794ae841e052ab2`，同 release 签名 `f6163de8…d6a78a3`；双 ABI + 旧桥双 ABI。

### Verification
- 5554（v1.0.0 code52 → 同签名安装 v1.0.1 code53，保留数据）删除 seed/cache/marker 后首启：`LegacyExport: legacy export OK chats=6 messages=43` → seed 7849B → `WuppBridge: legacy export seed appeared ... loading` → `cache loaded from=ctomall_seed_v1.json chats=6 messages=43` → `CONNECTED loggedIn=true deviceSlot=35`；UI 自动显示 ctomall-well 等 6 会话（无 root seed 注入）。截图 `screenshots/v101-5554-after-autoexport.png`。
- 5554 v1.0.1 发送 `v1.0.1 test 0925` 到测试群 → `status=delivered`（cache 44），RECEIPT ×4；force-stop 重启 → cache loaded 6/44、首页顶部保留该消息、native 再次 CONNECTED。
- `:waweb:testDebugUnitTest` **5/5**；旧桥 native start 耗时不稳定（0.8s–36s），watcher 异步不阻塞首启。

### Known limitations（同 QA）
- 真实对方新入站文本、READ 仍未验；首启 15 条被跳过 MESSAGE_UPSERT 原因未取到。
- 自动导出仅从含 glass.db+旧 Keystore 的旧 app 直接升级有效；导出含旧 QA seed 会话；helper 失败后 marker 阻止自动重试。
- v1.0.0 无内置更新页；v0.8.17 旧 OTA 页→latest v1.0.1 发布后实测待补；少量 demo 控件/文案、arm64 真机、旧 iOS QA/矩阵/性能/TalkBack 未验；独立第三方客户端。

## v1.0.0-compose · 2026-12-21 · 新原生 WA Web 界面 + 真实 MIT whatsbridge 桥

### Changed / Added
- 全新 Kotlin+Jetpack Compose 原生 WA Web 风格客户端：会话列表、搜索、全部/未读/收藏/群组筛选、线程、回复、发送状态、删除、暗色、中英文；release 包沿用 `com.ctomall.ai`、code52/`1.0.0-compose`、Ctomall AI 标题、与 v0.8.17 相同 release 签名（证书 SHA-256 `f6163de8…d6a78a3`）。
- 真实协议桥切到 MIT 时期 whatsbridge_rs（Wupp `731dc646…` 快照；whatsapp-rust rev `d1e0791…`；MIT 许可与补丁在 `third_party/wupp-rustbridge-MIT/`；不使用 Wupp 名称/logo）。x86_64（19,410,552B）+ arm64（16,797,040B）双 ABI；release APK **50,237,527 bytes** / SHA-256 `3b2fee4b1c810bad628683685b2204fcb04d37aaec1ade8d3a9ecfcb5919b1f9`。
- `WuppWhatsAppBridge`：QR/CONNECTION_STATE/CHAT_META_UPDATE/MESSAGE_UPSERT/HISTORY_SYNC_BATCH/RECEIPT → `BridgeEvent`；发送 `clientId↔serverId`；Sent/Delivered/Read 状态；`ctomall_cache_v1.json` 重启持久化；空白协议 stub 过滤；companion 模式 `isConnected=false` 不再阻断发送；`markRead/deleteLocal/reply`。
- 同包升级迁移：旧 v0.8.17 `wa_mobile.db`+`phone_id` 自动复制为 `wa_rust.db` 并生成 `android_companion_mode.json`；旧数据保留无需重新扫码。全新安装自动创建 companion config 并生成真实 QR。`-Pproto=true` 保留原 `com.ctomall.waweb` 0.1.0-webproto 原型路径。
- 品牌/文案清理：app 名/首页/关联页/空态改 Ctomall AI；QR 生成/扫码提示与 MIT notice 中英文更新；真实模式隐藏 Demo banner。

### Verification
- 单元测试 `:waweb:testDebugUnitTest` **5/5**；最终 release fresh install：companion config → `ENGINE_READY` → `native event QR len=250` → 真实二维码与 “Scan this QR code with WhatsApp → Linked devices”（截图 `v100-release-final-qr.png`）。
- Release 旧 DB 自动迁移：`migrated legacy…` → `cache loaded chats=7 messages=43` → `ENGINE_READY`，UI 显示 `ctomall-well` 等真实会话（`v100-release-migrated.png`）。
- 真实测试群 `120363432714286222@g.us` 发送 `Ctomall bridge test 08-12` → cache `status=delivered`、绿色双勾（`waweb-group-test-sent-round35.png`）；未观察到 READ。
- 持久化：重启后 cache 加载 7 会话/44 消息，首页摘要保留 `Persist test 08-02 · 07:54`（`waweb-persisted-round33.png`）。
- OTA/5554 升级见 QA 文档末尾更新。
- **5554 v1.0.0 release 实测**：真实 UI 向既有测试群发送 `Release test 0827` → cache `status=delivered`、RECEIPT ×2（`screenshots/v100-5554-group-sent.png`）；force-stop 重启后 `cache loaded chats=6 messages=44`、首页顶部显示该消息、native 再次 `CONNECTED loggedIn=true`（`screenshots/v100-5554-restart.png`）。

### Known limitations
- 真实对方实时入站文本进 UI、READ 回执未完成端到端验证；新用户实际扫码走完配对未验证；部分原型 demo 文案/控件仍可能存在；媒体/语音/通话等原型未实现；arm64 仅构建/ELF 校验，未真机运行；未重跑旧 iOS 风格 UI 的 36 项 QA/矩阵/性能/TalkBack；独立第三方客户端，非 WhatsApp 官方产品。

## v0.8.17-compose · 2026-12-21 · UI Motion NAV-03 · 再点回顶 / 回到顶部圆钮

### Added
- 首页滚动离开顶部后，Dock 右上方显示黑色 ↑“回到顶部”圆钮（`IosCircleButton` 40dp，`background=IosInk`、`tint=IosBackground`，`end=18dp/bottom=104dp` + navigationBarsPadding）。
- 点圆钮或再次点击 Dock 当前“聊天”tab（Shell `homeScrollTopTick` 信号）→ `listState.animateScrollToItem(0)` 平滑回顶；回顶后按钮消失；`animator_duration_scale=0` 时改用 `scrollToItem(0)` 瞬时。
- 按 `ui-motion` NAV-03“再点回顶”库外推导（公开资料只有摘要，非原视频提示词）；解决真实账号中 LazyColumn 保持滚动锚点导致顶部新会话藏在视口上方的问题。未改列表数据/排序/筛选/Dock 五栏。
- `versionCode 51` / `versionName 0.8.17-compose`；APK **33,703,136 bytes** / SHA-256 `d93ca6be18c70f5133555fd057131b65ba57eeb191733de662f9825536f3e51b`。

### Verification
- 长列表 mock 专项：初始无按钮→下滚出现（desc 回到顶部 bounds `[949,1980][1015,2046]`）→点圆钮回顶且消失→等 Dock 恢复标签后再点“聊天”也回顶→`animator=0` 0.7s 内瞬时回顶。录屏 `docs/motion/696-scroll-to-top-demo.mp4`，截图 760–762。
- 常规 QA：**隔离 emulator-5560** 上 `qa-whatsapp-ios-v0817.ps1 -Serial emulator-5560 -ForwardPort 18790 -Fresh` → **36/36**，无 FATAL（770–788）。5558 首轮失败因并行任务安装 `com.ctomall.waweb` 占前台、非候选崩溃（crash buffer 空）；后续改用 5560，不碰并行任务/5558。
- 发布时按用户精简节奏只做常规 QA（性能/TalkBack 未重跑）；**发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.16 code50 发现 `0.8.17-compose` code51 → 一键升级 → 系统安装器 → 安装为 code51 → 页面「已是最新版本 / latest: 0.8.17-compose · code 51」；截图 790–793，无 App ANR/FATAL。
- **发布后追加矩阵**：独立 `glassx-smoke`/5564 上 font_scale 1.3、animator=0、系统深色三组各 **36/36** 无 FATAL（`docs/a11y-eval/*-v0817/`，各 20 图）；未发现 v0.8.13–v0.8.17 累积改动的回归。详见 `docs/QA-A11Y-MATRIX-V0817.md`。

### Boundaries
- 回顶动画中被手动拖动/快速连点未做压力测试（`animateScrollToItem` 默认可被新滚动取消）。
- 原生 `glassbridge 0.2.0` 发送阻塞未变；v1.0.0 暂缓。

## v0.8.16-compose · 2026-12-20 · 滚动性能修复（纯色首页底、Dock 滚动快路径）

### Fixed / Performance
- 发现 v0.8.15 滚动回退：同 5558 暖机复测 Jank 84.21%、FPS 16.8、p95 101ms（v0.8.5 历史 34.63%/27.0/57ms）。全屏径向光晕+渐变底、滚动中常驻 Dock 10dp/AI 8dp 阴影是主因（见 `docs/perf/v0815-warm`、`v0816-A/B/C/D`）。
- 首页改回纯色 `IosBackground`；搜索/筛选/计数背景改不透明；滚动中 Dock 实色 `#FCFCFA`+无阴影，AI 按钮实色 `#F7A84A`+elevation 0；停止 400ms 恢复渐变/阴影；落槽 `graphicsLayer` 仅动画进行时创建。
- **结果**：v0.8.16 暖机 Jank 52.05%、FPS 22.4、p95 73ms（Jank -32pp、FPS +5.6、p95 -28ms vs v0.8.15 暖机）；启动 skip 69–119，无新 ANR；仍低于 v0.8.5 27fps，不宣称≥28fps。
- `versionCode 50` / `versionName 0.8.16-compose`；APK **33,703,140 bytes** / SHA-256 `72d108ae593cc34ce6361efa340697284a96c0656b7e00f6703d549c27017e15`。

### Verification / Boundaries
- 5558 `qa-whatsapp-ios-v0816.ps1 -Fresh` → **36/36**，无 FATAL（截图 730–748）；未重跑三组矩阵/TalkBack（仅背景/图层/阴影改动）。
- 视觉取舍：首页从 v0.8.13 渐变光晕回到干净纯色底；AI 搜索胶囊/黑白筛选/圆角提示卡/渐变 Dock/线程页视觉/Dock 落槽动效保留。**发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.15 code49 发现 `0.8.16-compose` code50 → 一键升级 → 系统安装器 → 安装为 code50 → 页面「已是最新版本 / latest: 0.8.16-compose · code 50」；截图 750–753，无 App ANR/FATAL。
- 原生 `glassbridge 0.2.0` 发送阻塞未变；v1.0.0 暂缓。

## v0.8.15-compose · 2026-12-20 · 线程页视觉 + UI Motion · Dock 落槽回弹

### Changed
- **v0.8.14 线程页视觉**：暖米色底渐变 + 右上冷绿/左下暖色光晕；涂鸦纹理降到 72%；消息气泡 0.7dp 细描边 + 轻微纵向高光/底部微暗；待发送气泡同步描边；不加阴影/模糊。
- **v0.8.15 UI Motion（NAV-03 弹球落槽，库外推导）**：仅新选中 Dock 项的 25dp 图标从 86% 大小、下移 5dp，用 `Animatable` spring（damping .48 / stiffness 560）弹入并轻微过冲后回正；标签/布局/点击区不动；保留按压缩放；参数在 `IosDockMotionSpec`；`animator=0` snap。
- `versionCode 49` / `versionName 0.8.15-compose`；APK **33,703,140 bytes** / SHA-256 `2b1291c5a1fcafb8f44cf658f7825f1a2df7ed90dd57c24221325a130b42f6cf`；同签名/包名。沿用 v0.8.13 首页改版、v0.8.12 名称防污染、v0.8.10 浅色 chrome 顶栏/输入栏。

### Verification
- v0.8.14 线程视觉 QA 36/36（截图 670–688）；v0.8.15 `qa-whatsapp-ios-v0815.ps1 -Fresh` → **36/36**，无 FATAL（700–718）。
- 动效证据：`docs/motion/690-dock-settle-demo.mp4`（默认速度）、`695-dock-settle-demo-slow3x.mp4`（仅录屏慢放 3×）；中途帧图标 48×49 下移 1px → 落定 50×50；`animator=0` 切“联系人”正常无动画。
- 按用户要求只做一次常规 QA：未重跑三组矩阵/性能/TalkBack；v0.8.12 矩阵与 v0.8.5 性能仍为参考。**发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.13 code47 发现 `0.8.15-compose` code49 → 一键升级 → 系统安装器 → 安装为 code49 → 页面「已是最新版本 / latest: 0.8.15-compose · code 49」；截图 720–723，无 App ANR/FATAL。
- 原生 `glassbridge 0.2.0` 发送阻塞未变；v1.0.0 暂缓。

### Boundaries
- 动效基于公开摘要推导（非原视频提示词）；只播放于选中图标，未做高频连点压力测试；真机 GPU/耗电/TalkBack 未验；Haze2 仍撤回。

## v0.8.13-compose · 2026-12-20 · 首页整体视觉改版（渐变光晕 / AI 搜索胶囊 / 黑白筛选 / 渐变 Dock）

### Changed
- 首页背景：柔和竖向渐变 + 右上冷绿/左侧暖色径向光晕（`iosHomeBackdrop`）；标题“聊天”23sp Bold；“更多”保持柔和灰圆底；“＋”绿色圆钮不变。
- 搜索栏：白玻璃胶囊（22dp 圆角、细描边），右侧绿色 `✨ AI` 胶囊；文案 `weight + maxLines + Ellipsis` 防大字体挤压。
- 筛选：选中项黑白胶囊（“全部”黑底白字），未选中半透明浅底+细描边；筛选计数胶囊同步浅底。
- 提示卡：18dp 圆角 + 细描边 + 闪光图标 + 胶囊按钮（线程页同步）；`TextButton` 改为 `Surface(onClick)` 胶囊。
- Dock：宽度 87%→84%，图标 24→25dp，白→浅雾渐变 + 10dp 软阴影；中央 AI 按钮改为暖橙渐变；保留五栏布局/AI 入口/未读角标。
- `versionCode 47` / `versionName 0.8.13-compose`；APK **33,703,140 bytes** / SHA-256 `c5125f34de1795107471cf9a5162ea2bbe4bd202abd7addd4157110fdb43ba7e`；同签名/包名。

### Verification
- 5558 `qa-whatsapp-ios-v0813.ps1 -Fresh` → **36/36**，无 FATAL（截图 630–648，20 张）；覆盖筛选/搜索/线程/输入/queued/状态/通话/联系人/我/设置/桥接/AI 入口/Dock 中央 AI/升级/诊断/新聊天。
- 设计预览冒烟通过（筛选、线程加载、AI 中央按钮）；font_scale 1.3 预览 `screenshots/623-apk-v0813-design-preview-font13.png` 搜索栏/Dock/提示卡无溢出。
- 按用户要求只做一次集中常规 QA：**未重跑** font13/animator=0/深色三组完整矩阵、性能基准、真机 TalkBack（v0.8.12 矩阵与 v0.8.5 性能为上一版参考）。**发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.12 code46 发现 `0.8.13-compose` code47 → 一键升级 → 系统安装器 → 安装为 code47 → 页面「已是最新版本 / latest: 0.8.13-compose · code 47」；截图 650–653，无 App ANR/FATAL。

### Boundaries
- 本轮只改视觉样式与提示卡按钮实现；功能/数据/原生桥未动。黑白筛选、光晕背景、渐变 Dock/AI 钮是有意设计取舍，可按反馈在下一版调整。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在；v1.0.0 继续暂缓。

## v0.8.12-compose · 2026-12-20 · 修复真实账号重连后多会话同名污染（恢复 ctomall-well）

### Fixed
- 5554 的 `pocket2` 模拟器进程保留 AVD 数据冷重启后恢复网络/桥（linked/open、net=tcp ok），但 `/api/chats` 把 3 个非电话会话（2 个 `@lid` + 新 `@g.us`）都返回 `Ctomall`，导致首页三个真实会话同名，之前恢复的 `ctomall-well` 被覆盖；只读 WAL 中 `ctomall-well` 仍 5 次。
- `ChatNameMemory.apply` 先统计非 `@s.whatsapp.net` JID 的 wire name 重复次数：>1 视为桥接歧义，不覆盖已记住的不同有效名称；没有旧名可用时，复用只读 WAL 的“最早存活记录”恢复（本次 `ctomall-well` 恢复），否则保留 wire name。唯一直名仍照常更新；电话簿联系人不使用该启发式。不改原生桥/原生 DB、不发消息。
- `versionCode 46` / `versionName 0.8.12-compose`；APK **33,703,140 bytes** / SHA-256 `9ecf9ea23cfc5b789a0b7debb2d42e73fe8fccb27cf8f40f4a713cb72a59c3df`；同签名/包名；保留 v0.8.11 Dock、v0.8.10 浅色 chrome、v0.8.9 顶栏。

### Verification
- **5554 真实账号**：保留数据安装 v0.8.12（未清数据、未发新消息）；15 秒内 linked/open、net=tcp ok；首页区分 `ctomall-well`、`Ctomall`×2、`阿哲`、`妈妈`、`设计组`；偏好 `compose_chat_names.xml` 已把 61496…@lid 写回 `ctomall-well`；6 会话保留（恢复期间实收新增真实群/消息，未由本轮发送），新 Dock/AI 助手 desc 仍在；versionCode=46。**重启持久性复核**：force-stop 重启后 14s 重新 linked/open，名称仍为 `ctomall-well`+2×`Ctomall`，偏好仍保存；messages 19→20 为期间真实新入站，本轮未发送。实拍未入库。
- **5558 QA**：`qa-whatsapp-ios-v0812.ps1 -Fresh` → **36/36**，无 FATAL（截图 590–608）。
- **追加验证矩阵**：font_scale 1.3、animator=0、系统深色三组各 **36/36** 无 FATAL（`docs/a11y-eval/{font13,anim0,dark}-v0812/`，各 20 图）；抽查大字体 Dock/顶栏/输入栏无溢出、深色白胶囊/浅色 chrome 正常；Dock UI Automator 语义审计（选中项 focusable+selected，其余 clickable，AI 助手 desc、未读角标 desc）。详见 `docs/QA-A11Y-MATRIX-V0812.md`。未重跑性能基准。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.11 code45 发现 `0.8.12-compose` code46 → 一键升级 → 系统安装器 → 安装为 code46 → 页面「已是最新版本 / latest: 0.8.12-compose · code 46」；截图 610–613，无 App ANR/FATAL。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在（/api/session/send 404；/api/send、/api/quote 只回 ok 无回写/ACK）；v1.0.0 继续暂缓。

### Boundaries
- 合法同名的不同非电话会话可能保守保留旧名；唯一新名仍可更新；新群真实名是否为 `Ctomall` 未独立核实，本轮保留 wire name。
- 5554 冷重启使用同一 AVD、无 wipe、无 snapshot load/save；真实会话/历史与新增真实群未清；未发送消息；真机 GPU/耗电/旧 Android/TalkBack 未验；Haze2 仍撤回。

## v0.8.11-compose · 2026-12-20 · 底部 Dock 参考图重设计（白胶囊五栏 + 中央 AI 助手）

### Changed
- `IosBottomTabBar` 重做：固定浅色不透明暖白 `#FCFCFA` 大圆角浮动胶囊 + 8dp 软阴影 + 细白描边；5 栏等距，每栏图标在上、文字在下。`聊天`（保留未读角标）、`通话`、中央橙色 `AI 助手`（56dp、上浮 13dp、白色 AutoAwesome 星芒，点击打开 `IosOverlay.AiReview`）、`联系人`、`我`。选中项黑色加粗、其余中灰；保留 Role.Tab/selected、触感、按压缩放（animator=0 snap）。
- 旧“更新”从 Dock 移出；仍由首页“我的状态”入口进入 updates（该页 Dock 高亮聊天），设置内更新/诊断入口不变。
- `versionCode 45` / `versionName 0.8.11-compose`；APK **33,703,140 bytes** / SHA-256 `23e811d6d1e84bcb979cd60d4ae8c35e65407f766bce4bf912d4bf7ea549d4dd`；同签名/包名；沿用 v0.8.10 浅色 chrome 顶栏/输入栏与 v0.8.9 顶栏内容。

### Verification
- 5558 `qa-whatsapp-ios-v0811.ps1 -Fresh` → **36/36**，无 FATAL（截图 560–578）；新增“Dock 中央 AI 助手打开 AI 审阅”（577）；“更新/状态”从首页“我的状态”验证（569）。测试在“线程原文”断言前加了最多 10s 的 `Wait-Text` 以避免冷启动异步加载抖动，功能未变。
- 5554：v0.8.11 已保留数据安装；安装后 system_server 多次重启并短暂出现 System UI ANR；不清数据 `adb reboot` 成功且包仍为 code45，但 bridge 仍 `linked=true/status=idle`、`net=dns: failed...`（默认网络未恢复）；未清数据、未发新消息，Dock 最终视觉/功能验收以 5558 截图 560/577 为准；5554 真实账号本轮未通过，待恢复网络后复核。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.10 code44 发现 `0.8.11-compose` code45 → 一键升级 → 系统安装器 → 安装为 code45 → 页面「已是最新版本 / latest: 0.8.11-compose · code 45」；截图 580–583，无 App ANR/FATAL。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在；v1.0.0 暂缓。

### Boundaries
- Dock 固定浅色（深色模式同样白胶囊）；参考图中的 Meditate/Sleep/Progress 等占位文案按本 App 功能替换为通话/联系人/我；AI 中心按钮进入既有 AI 审阅页，不代表真实 AI provider。
- 未重跑 font13/anim0/dark/性能；真机/耗电/旧 Android/TalkBack 逐句未验；5554 状态见上。

## v0.8.10-compose · 2026-12-20 · 修复深色模式顶栏与输入栏变黑

### Fixed
- 深色模式下线程顶栏（返回、主信息、通话胶囊）与输入栏使用深色 Haze 色板，接近纯黑。修复：这两块局部 `CompositionLocalProvider(LocalIosPalette provides IosLightPalette)`，且 `iosGlass(..., blurEnabled=false)` 使用浅色实底 fallback+sheen/edge 的 frosted chrome，不再受深色 Haze 影响；消息区/键盘仍跟随系统暗色。顶栏内容与编辑态占位/麦克风/发送箭头/键盘滚底保持 v0.8.9。
- `versionCode 44` / `versionName 0.8.10-compose`；APK **33,703,136 bytes** / SHA-256 `10a21db93546518f721ce52a3001feb9c6fa242f49aeff32876e64c0562a6025`；同签名/包名。

### Verification
- 5558 亮色 `qa-whatsapp-ios-v0810.ps1 -Fresh` → **35/35**（截图 530–547）；系统深色 `-ScreenshotDir docs/a11y-eval/dark-v0810` → 预热重跑 **35/35**（同 530–547 深色版，19 图；首次冷启动在“线程原文”断言超时，屏幕实际有原文，重跑通过）。深色截图 534 顶栏/输入栏浅色、536 编辑态浅色无白块。
- 5554 深色模式真实会话实测：顶栏/输入栏浅色 frosted chrome，消息区/键盘深色；编辑态占位、麦克风、最后一条消息可见。测试后恢复亮色，仍 linked/open、5 会话/9 历史、未发送新消息。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.9 code43 发现 `0.8.10-compose` code44 → 一键升级 → 系统安装器 → 安装为 code44 → 页面「已是最新版本 / latest: 0.8.10-compose · code 44」；截图 550–553，无 App ANR/FATAL。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在；v1.0.0 暂缓。

### Boundaries
- 这是刻意设计取舍：深色模式下顶栏/输入栏保持浅色 chrome；未做深色玻璃新皮肤。仅改配色/玻璃开关；未重跑性能/font13/anim0，真机/耗电/旧 Android/TalkBack 未验证；Haze2 仍撤回。

## v0.8.9-compose · 2026-12-20 · 线程顶栏重设计：头像 / 联系人 / 时区 / 国家当地时间

### Changed
- 线程顶栏（`IosThreadScreen`）重设计：38dp 稳定取色/首字母头像 + 16sp 联系人名；第二行 `IANA 时区 · UTC 偏移`；右侧国家中文名 + `HH:mm`；每 30 秒刷新，重新进入线程立即解析。视频/语音/返回保持原角色；seed/mock/未登录/缓存/群组仍用原语义状态副标题，不显示伪造国家时间。
- 新增 `ContactLocales`（`ContactClock.kt`）：`@s.whatsapp.net` 直接取号码；`@lid` 只读查询本应用 `wa_mobile.db.lid_pn_mapping`；按最长国家呼叫码匹配内置 70+ 国家/默认时区，`java.time` 计算夏令时偏移/当地时间。未收录/映射失败回退原状态，不猜时区。
- `versionCode 43` / `versionName 0.8.9-compose`；APK **33,703,136 bytes** / SHA-256 `740603a96c59183a2e63fb5ab5b970519bd3b5a3b3507d7acfab1702a8a62515`；同签名/包名。

### Verification
- 5558 `qa-whatsapp-ios-v089.ps1 -Fresh` → **35/35**，无 FATAL（截图 490–507）；seed 线程仍显示 `QA seed · 非真实消息`，发送/失败队列路径通过。
- 5554（已授权，保留数据、无新发送）：安装 v0.8.9 Success；真实线程顶栏 `CT` 头像、`ctomall-well`、`Asia/Shanghai · UTC+8`、`中国 20:40`；裁切证据 `screenshots/508-apk-v089-thread-header.png`；5 会话/9 历史保留，linked/open。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在（/api/session/send 404；/api/send、/api/quote ok 无回写）；v1.0.0 暂缓。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.8 code42 发现 `0.8.9-compose` code43 → 一键升级 → 系统安装器 → 安装为 code43 → 页面「已是最新版本 / latest: 0.8.9-compose · code 43」；截图 510–513，无 App ANR/FATAL。

### Boundaries
- 时区基于号码呼叫码的默认时区（美国/加拿大/澳大利亚等多时区大国不精确到区号/城市）；未收录或 `lid_pn_mapping` 缺失时回退原副标题。头像为本地 initials 彩色头像，非 WhatsApp 真实照片。未重跑 font13/anim0/dark/性能；真机/耗电/旧 Android/TalkBack 未验证；Haze2 仍撤回。

## v0.8.8-compose · 2026-12-20 · 修复用户截图标记：真实联系人名称 + 编辑态输入栏

### Fixed
- **真实联系人名称**：新增 `ChatNameMemory`（SharedPreferences `compose_chat_names`）持久记住可信名称；桥 `name:null` 时先查记忆，再只读扫描本应用 `glass.db-wal` 的 SQLite record 历史页恢复同 JID 的有效名，优先最早存活名（5554 恢复 `ctomall-well`，不采用后续被原生误写的 `Ctomall`）。`@lid` 空名回退“未命名会话”，不再伪造 `+lid数字` 电话。`iosValidChatName` 拒绝 null/空白/通用回退；只读原生 DB，不写、不联网、不发消息。
- **编辑态输入栏**：`iosGlass(..., blurEnabled = !showEditor)`，编辑时走实色 fallback+sheen/edge，避免 Haze 在 `BasicTextField` 下产生的白色矩形；非编辑仍 Haze。编辑态空草稿显示占位“输入消息”+绿色麦克风，输入后变发送箭头；线程滚动增加 `composerEditing`/`WindowInsets.ime.getBottom()` 触发，键盘展开稳定后滚到最新消息，最后一条完整可见。
- `versionCode 42` / `versionName 0.8.8-compose`；APK **33,686,748 bytes** / SHA-256 `b395c316567c166038f63f7ff0e54768475a214bf6c0181cfec0e640f8057f16`；同签名/包名。

### Verification
- 5558 `qa-whatsapp-ios-v088.ps1 -Fresh` → **35/35**，无 FATAL（截图 460–477）；466 输入态验证：无白块、发送箭头正常、最后一条消息在键盘上方完整可见；失败 queued/重试/移除路径仍通过。
- 5554（用户已有授权，保留数据、未发送新消息）：安装 v0.8.8 Success，14–18 秒 relink；首页/线程顶栏恢复 **ctomall-well**；输入框聚焦占位+麦克风正常、无白块、键盘弹出后滚到最新；5 会话/真实测试会话 9 条历史仍在，旧 unconfirmed 测试项仍标未确认。
- 原生 `glassbridge 0.2.0` 发送阻塞不变（`/api/session/send` 404、`/api/send` `/api/quote` ok 无回写）；v1.0.0 继续暂缓。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.7 code41 发现 `0.8.8-compose` code42 → 一键升级 → 系统安装器 → 安装为 code42 → 页面「已是最新版本 / latest: 0.8.8-compose · code 42」；截图 480–483，无 App ANR/FATAL。

### Boundaries
- 名称恢复依赖旧名仍在本机名称记忆或 WAL 历史页；若 WAL 已被完全 checkpoint 且旧缓存已覆盖，只能显示“未命名会话”，不能凭空恢复；原生桥仍可能返回 null。
- font13/anim0/dark 未在本版重跑（v0.8.5 证据仍有效），未重测性能（滚动主路径未改；编辑态少一层 Haze，不宣称性能提升）；真机 GPU/耗电、Android 8–11、字号1.5–2.0、TalkBack 逐句未验证；Haze2 仍撤回。

## v0.8.7-compose · 2026-12-20 · 发送未确认状态：ok ≠ 已送达

### Changed
- `OutboxStore.expireUnconfirmed`：`/api/send` 返回 ok 后 20 秒内 `/api/messages` 无匹配回写/ACK，本地 `sent` 气泡降为 `unconfirmed`（每次 2 秒轮询检查）；`reconcile` 加入 `unconfirmed`，后续回写仍能升级 delivered/read；`markSent/trackSent` 重试时重置 `createdAt`，避免旧 queued 项重试立即超时。
- UI：unconfirmed 显示琥珀气泡 **“未确认送达 · 点击查看或移除”**；点开标题 **“发送未确认”**，说明 ok 不代表送达，提供 **再试一次 / 移除 / 关闭**。queued 失败路径、退避、移除、已读/送达映射不变；不伪造 ACK。
- `versionCode 41` / `versionName 0.8.7-compose`；APK **33,686,752 bytes**；同签名/包名；仅 outbox 状态/UI 提示改动，性能/语义/布局/OTA 未改。

### Verification
- 5558 `qa-whatsapp-ios-v087.ps1 -Fresh` → **35/35**，无 FATAL（截图 430–447）；v0.8.5 上 font13/anim0/dark 各 35/35 与三轮性能证据仍适用。
- 5554（已授权）：保留数据安装 v0.8.7，17 秒 relink；未发送新消息；旧 `sent` 无回写项自动变 `unconfirmed`，UI 出现“未确认送达 · 点击查看或移除”及“发送未确认”对话框；5 会话/9 历史保留。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在：`/api/session/send` 404；`/api/send`、`/api/quote` 只回 ok 无回写（Round 11 取证）；v1.0.0 暂缓。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.6 code40 发现 `0.8.7-compose` code41 → 一键升级 → 系统安装器 → 安装为 code41 → 页面「已是最新版本 / latest: 0.8.7-compose · code 41」；截图 450–453，无 App ANR/FATAL。

### Boundaries
- 本版只改善客户端诚实性/可移除/再试，不修复原生发送；真实送达仍未证实，勿对真实联系人重复发送。真实新入站、长时断网重连、真实 AI key、真机 GPU/耗电、Android 8–11、字号 1.5–2.0、完整 TalkBack 听写未验证；Haze2 仍撤回。

## v0.8.6-compose · 2026-12-20 · 真实账号回归修复：空聊天名可读回退

### Fixed
- 真实账号升级后桥接 `/api/chats` 可返回 `name:null`；原 `optString("name","").ifBlank{jid}` 显示字面量 **“null”**。新增 `iosReadableChatName(rawName, jid)`：`null`/空白/`"null"` → 纯数字 JID 显示 `+号码`、群 `未命名群聊`、否则本地部分或 `未命名会话`；`BridgeApi.parseChat` 与 `PreviewCache.loadChats` 共用；`lastText:null` 按空串处理。
- `versionCode 40` / `versionName 0.8.6-compose`；APK **33,686,752 bytes** / SHA-256 `a78f255249d878fc3a61eade6164fc7ffd1a38159273775416b7ece44e0414f9`；同签名/包名；仅名称解析/缓存回退+版本号改动，性能/滚动/OTA/语义/布局未改。

### Verification
- 5558 `qa-whatsapp-ios-v086.ps1 -Fresh` → **35/35**，无 FATAL（截图 400–417）；未重跑性能/大字体/减弱动效/暗色专项（v0.8.5 证据仍有效）。
- 用户明确授权后，在 5554 linked 实例上保留数据升级：v0.5.0 code29 → v0.8.5 code39 → 候选 → v0.8.6 code40；每次 14–18 秒重新 linked/open，5 个会话（2 真实 @lid + 3 既有 QA seed 假会话）与真实测试会话 9 条历史完整；旧版 UI 显示 “null” → v0.8.6 UI 显示 `+61…`，literal null 计数 0。
- **真实发送/ACK 阻塞**：真实 UI 发送与直接 `/api/send`、自发送均只返回 `ok`，`/api/messages` 数分钟不回写、无 ACK；outbox 状态停在 `sent`。**v1.0.0 暂缓，不把 ok 当已发送**；详见 [REAL-ACCOUNT-REGRESSION-2026-12-20.md](docs/REAL-ACCOUNT-REGRESSION-2026-12-20.md)。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.5 code39 发现 `0.8.6-compose` code40 → 一键升级 → 系统安装器 → 安装为 code40 → 页面「已是最新版本 / latest: 0.8.6-compose · code 40」；截图 420–423，无 App ANR/FATAL。

### Boundaries
- 5554 现有真实历史含 2 个 `@lid` 会话与 3 个旧 seed；本次测试发送文本可能已交给真实联系人但未证实，勿重复发送。真实新入站消息/长时断网重连、真实 AI key、真机 GPU/耗电、Android 8–11、字号 1.5–2.0、完整 TalkBack 听写未验证；Haze2 仍撤回。

## v0.8.5-compose · 2026-12-20 · 第三轮性能优化：滚动无 HazeEffect 节点/无阴影快路径

### Changed
- `iosGlass` 的滚动快路径（`blurEnabled=false`）不再创建 `hazeEffect` 节点，也不画 `shadow(2.dp)`；只画 `clip + background(fallbackTint) + sheen + edge`。非滚动/其它页面仍用原 Haze16 + shadow；v0.8.4 的 `collectLatest` 400ms 去抖与移除 `hazeSource(tabHaze)` 保持。
- `versionCode 39` / `versionName 0.8.5-compose`；APK **33,686,752 bytes** / SHA-256 `0dae4a0eab35404832ff49cbe8052518725b550a1ba6d6699d602a5e45e0e3e9`；同签名/包名；沿用 v0.8.4 滚动感知、v0.8.3 Haze16/native IO、v0.8.2 大字体/TalkBack/减弱动效。

### Verification
- 同一 5558 SwiftShader AVD 三轮（expG/G2/final）：长列表 Janky **34.63–36.62%**（v0.8.4 41.62–47.75%，v0.8.1 基线 59.41–60.62%），FPS **27.0–27.2**（v0.8.4 23.4–25.5），p50 38–40ms、p90 53ms、p95 53–61ms、p99 65–69ms。Jank≤40% 达成；FPS≥28 差约 1 FPS；仍未达 60fps。
- 启动（排除冷机首测 expG）：fresh skip 82–84、warm 79–88；fresh/warm maxDavey 1439–1650/≤1671ms；warm TotalTime 1459–1543ms；仍未达 skip≤60。
- 最终 APK：`qa-whatsapp-ios-v085.ps1 -Fresh` → **35/35**，无 FATAL（370–387）；0 新 App ANR。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.4 code38 发现 `0.8.5-compose` code39 → 快路径说明 → 一键升级 → 系统安装器 → 安装为 code39 → 页面显示「已是最新版本 / latest: 0.8.5-compose · code 39」；截图 390–393，无 App ANR/FATAL。

### Boundaries
- 仅首页聊天列表滚动快路径；线程列表仍实时 Haze；滚动中底栏不实时模糊是性能取舍；未重跑 font13/anim0/TalkBack；SwiftShader 单 AVD/真机 GPU/耗电未测；Haze2 仍撤回。

## v0.8.4-compose · 2026-12-20 · 第二轮性能优化：滚动感知 Haze 暂停

### Changed
- `iosGlass(..., blurEnabled = true)` 支持按需关闭 Haze 模糊；`IosBottomTabBar` 接收 `blurEnabled`。
- `WhatsAppIosShell` 新增 `chatsScrolling`；`IosChatsHome` 使用 `rememberLazyListState` + `snapshotFlow { isScrollInProgress }.collectLatest`：滚动开始立即暂停底栏 blur 并移除 `hazeSource(tabHaze)`，停止滚动延迟 400ms 恢复；离开首页重置。默认其它页面/线程仍实时 Haze。
- 滚动中底栏为 Haze fallbackTint 浅灰实色 + 原 sheen/edge；停止后恢复玻璃模糊。**这是刻意的性能 UX 取舍**，可回退 v0.8.3 的始终实时 Haze。
- `versionCode 38` / `versionName 0.8.4-compose`；APK **33,686,752 bytes** / SHA-256 `3373f7e82eae1a6fd67cf28b4b89d41c205c1bd6cb154e0e33b2ab6c18be4b9a`；同签名/包名；沿用 v0.8.3 的 Haze16/noise0/expand=false/native IO 与 v0.8.2 大字体/TalkBack/减弱动效。

### Verification
- 同一 5558 SwiftShader AVD 三轮（F3/F3b/final）：长列表 Janky **41.62–47.75%**（v0.8.3 52.05–57.23%；v0.8.1 基线 59.41–60.62%），FPS **23.4–25.5**（v0.8.3 21.8–23.0），p50 44–46ms、p90 61ms、p95 65ms、p99 125–150ms；接近 no-blur 下限（40.32%/24 FPS）。仍未达到 60fps。
- 启动 fresh/warm skip 85–105/79–102；fresh/warm maxDavey 1495–1907/≤1853ms；warm TotalTime 1578–1952ms（有波动，未宣称本轮改善启动）。无新 App ANR；/data/anr 仅 1 个旧的 GMS 广播超时。
- 最终 APK：`qa-whatsapp-ios-v084.ps1 -Fresh` → **35/35**，无 FATAL（340–357）。未重跑 font13/anim0/TalkBack（逻辑未改）。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.3 code37 发现 `0.8.4-compose` code38 → 滚动暂停说明 → 一键升级 → 系统安装器 → 安装为 code38 → 页面显示「已是最新版本 / latest: 0.8.4-compose · code 38」；截图 360–363，无 App ANR/FATAL。

### Boundaries
- 只对首页聊天列表做滚动暂停；线程列表仍实时 Haze；未重跑三轮无障碍专项；SwiftShader 单一 AVD，不代表真机 GPU；Haze2 仍撤回。

## v0.8.3-compose · 2026-12-20 · 第一轮性能优化（启动 + Haze 成本收敛）

### Changed
- Haze 1.7.3 色板：`blurRadius 24.dp→16.dp`、`noiseFactor 0.035f→0f`（light/dark 两套）；`hazeEffect { expandLayerBounds=false }`。保留真实模糊/高光，视觉稍清晰。
- `WhatsAppIosUi` / `WhatsAppBridgeUi` 的自动桥启动把 `WaNative.isLoaded()` 放到 `Dispatchers.IO`；`BridgeService.onCreate` 的 `WaNative.setStoreKey(StoreKey.hex(...))` + `WaNative.start(...)` 移到 `ctomall-bridge-start` 后台线程（setKey→start）；日志确认 `.so` 在工作线程加载。
- 拒绝：`HazeInputScale(0.75)`（Jank 73.6%/18.1FPS，更慢）、blur 12dp（无进一步改善）、关闭 blur（40.3% Jank 下限实验，不作为成品）。
- `versionCode 37` / `versionName 0.8.3-compose`；APK **33,686,748 bytes** / SHA-256 `1bc3cd44e21fb75abf64968be3796b58e22fbf335f9ade3a2626eef053ffc817`；同包名/签名；沿用 v0.8.2 的大字体/TalkBack/减弱动效、v0.8.1 OTA 等。

### Verification
- 同一 5558 SwiftShader AVD 多轮：v0.8.1 基线 fresh/warm skip 108–114/109–136、maxDavey 1990/≤2322ms、长列表 Janky 59.41–60.62%、20.8–22.6FPS；v0.8.3 最终配置 fresh/warm skip **82–89/78–102**、maxDavey **1414–1611/≤1785ms**、长列表 Janky **52.05–57.23%**、FPS 21.8–23.0、p50 48–53ms、p99 133–200ms（波动）。
- 结论：**启动明确改善；长列表仅温和且不稳定，仍未达流畅目标**，继续 perf-optimize。原始数据 `docs/perf/v083-*`；实验矩阵 [V0.8.3-PERF-OPTIMIZATION.md](docs/V0.8.3-PERF-OPTIMIZATION.md)。
- 最终 APK：`tools/qa-whatsapp-ios-v083.ps1 -Fresh` → **35/35**，无 FATAL（310–327）；0 新 ANR。未重跑 v0.8.2 的 font13/anim0/TalkBack 三组专项（逻辑未改）。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.2 code36 发现 `0.8.3-compose` code37 → 性能摘要 → 一键升级 → 系统安装器 [331] → 安装为 code37 → 页面显示「已是最新版本 / latest: 0.8.3-compose · code 37」；截图 330–333，最近 3000 行 logcat 无 ANR/FATAL。

### Boundaries
- SwiftShader/单一 AVD，不代表真机硬件 GPU；耗电仍不可用 AVD 统计；未重测旧 Android 8–11；Haze2 仍撤回。

## v0.8.2-compose · 2026-12-20 · 大字体 / TalkBack / 减弱动效

### Added
- TalkBack 语义：底栏 5 个 tab 使用 `Role.Tab` + `selected`；未读角标读出「N 条未读」；会话行 `Role.Button`，头像初始字从语义树移除避免重复；筛选 chip 提供 `checked` 选中状态；动作表/设置行/输入图标按钮补角色与描述。
- 减弱动效：`LocalIosMotionScale` 读取系统 `ANIMATOR_DURATION_SCALE`（ON_RESUME 刷新，0–1）；为 0 时 `AnimatedContent` 用 `EnterTransition.None togetherWith ExitTransition.None`，tab 按压缩放与输入栏 `animateContentSize` 用 `snap()`；0<scale<1 时转场时长按比例缩短。
- 大字体布局：线程顶栏由固定 44/46dp 改为 `heightIn(min=…)` + 内边距，`font_scale=1.3` 下姓名/副标题不再裁切；底栏与行未读角标改为最小高度 + 显式行高 + 单行不换行。

### Changed
- `versionCode 36` / `versionName 0.8.2-compose`；APK **33,686,752 bytes** / SHA-256 `8b2f7be87b63c8c4ca59dd439cbb4f7a3ad261693d3c3bde5640842e8839be88`；同包名/签名。沿用 v0.8.1 的 OTA 摘要/授权返回、暗色、转场、Haze 1.7.3、Inter、触感与键盘修复。

### Verification
- 5558 只读 AVD：`qa-whatsapp-ios-v082.ps1 -Fresh` 正常字体 **35/35**（截图 280–297）；`font_scale=1.3` **35/35**（`docs/a11y-eval/font13/`）；`animator_duration_scale=0` **35/35**（`docs/a11y-eval/reduced-motion/`）。
- TalkBack 16.0.0 服务绑定，焦点框可见；UI 树：当前 tab `selected=true`，筛选 chip `checked=true`，角标「2 条未读」；视频通话按钮可触发「通话尚未接入」提示。
- **发布后真实 GitHub latest OTA 实测通过**：官方 v0.8.1 code34 发现 `0.8.2-compose` code36 → 4 条摘要 → 一键升级 → 系统安装器 → 安装成功 → 页面显示「已是最新版本 / latest 0.8.2-compose · code 36」；截图 300–303，无 ANR/FATAL；详见 `docs/QA-WHATSAPP-IOS-V082.md` 第 5 节。

### Boundaries
- 未测 font_scale 1.5/2.0、平板/横屏、逐句 TalkBack 语音听写、逐帧动效录屏；Haze2 仍因启动性能撤回。

## v0.9.0-compose（撤回候选，2026-12-20）· Haze 2.3 Glass

本候选曾短暂发布 latest 并通过 35/35 QA/OTA，但性能隔离显示在 SwiftShader AVD 上每次冷启动 `Skipped 350–372 frames`（~5.8s）并出现 ANR；v0.8.1 基线为 109 frames，去掉 `hazeGlass` 后 65 frames。`HazePerformanceMode.Performance`、`expandLayerBounds=false`、`depth=0` 均未改善。

已撤回：main 通过 `3c449e4`/`4116ab7` revert 回 v0.8.1；GitHub release `v0.9.0-compose` 标为 pre-release；latest/`update.json` 恢复 v0.8.1。Haze2 源码与证据保存在分支 `glass2-eval`（`113af20`、`ad5e7fd`）。详情与重新进入 v0.9.0 的性能门槛见 `docs/V0.9.0-HAZE2-ROLLBACK.md`。

## v0.8.1-compose · 2026-12-20 · OTA 更新摘要可读化与首次授权返回刷新

### Fixed
- 在线升级页不再直接显示 `update.json.notes` 原始 Markdown：新增 `iosOtaSummaryLines`，只取第一个 `##` 小节的列表，剥离反引号/`**`/链接语法，过滤 `.apk`、SHA-256、applicationId、GitHub Release 元数据，每条 ≤150 字，最多 5 条；显示为「更新摘要」圆点列表。
- `IosUpdateScreen` 增加 `canInstall` 状态与 `LocalLifecycleOwner` 的 `ON_RESUME` 观察者：从系统「安装未知应用」授权页返回后自动刷新权限；未授权时提示，授权后提示「安装权限已允许」并可用「继续安装」直接拉起系统安装器。已下载并校验的 APK 路径保留，不重复下载。
- `versionCode 34` / `versionName 0.8.1-compose`；APK 33,670,368 bytes / SHA-256 `3aca2566c664c12010c48643cbe3bdc926b28a6b1ccd4bdb7337553ff936296c`；同包名/签名。
- 暗色模式、页面转场、Haze 1.7.3、Inter、弹簧/触感、adjustResize 与发送即收起全部保留。

### Verification
- 独立只读 AVD 5558：`tools/qa-whatsapp-ios-v081.ps1 -Fresh` → 35/35 断言通过、无 FATAL；截图 223–240。
- OTA 发布后实测通过：官方 v0.8.0 → v0.8.1 一键升级（241–243）；同源 QA code33 无权限→系统授权→返回 ON_RESUME 刷新→继续安装→code34（244–249）。详见 `docs/QA-WHATSAPP-IOS-V081.md`。
- 5554 的 v0.5.0 linked 实例未动。

### Released
- GitHub Release `v0.8.1-compose`（非 pre-release，latest）；资产 APK + `update.json`（versionCode 34）。
- 文档：[docs/V0.8.1-OTA-POLISH.md](docs/V0.8.1-OTA-POLISH.md) · QA：[docs/QA-WHATSAPP-IOS-V081.md](docs/QA-WHATSAPP-IOS-V081.md)。

### Boundaries
- 一键升级仍必须经 Android 系统安装器确认；不改桥协议；无 SF Pro/苹方/灵动岛/系统手势；Haze 1.7.3 无完整 AGSL 折射/色散。
- 真实账号在 v0.8.1 上未重验历史/发送/ACK/重连（5554 未升级）；长列表和成功发送专项仍为 QA Mock。

## v0.8.0-compose · 2026-12-20 · 系统暗色模式 / 页面转场 / GitHub 在线一键升级

### Added
- **系统跟随暗色模式**：`IosPalette`（light/dark）+ `LocalIosPalette`，23 个原有色值变成 `@Composable @ReadOnlyComposable` getter；暖黑纸面、深色气泡、深色 Haze tint/sheen/edge；`CtomallPalette` + Material `darkColorScheme` 同时覆盖旧版 AI 审阅与诊断页；`WindowCompat` 同步状态栏/导航栏图标。覆盖全部 iOS shell 页面、动作表、输入栏/空态与旧诊断。截图 205–211。
- **页面推入/返回转场**：overlay stack 用 `AnimatedContent`，`navForward` 区分 push/pop；300ms 水平滑动 + fade；tab 切换保持瞬切；保留 BackHandler 与 IME 修复。
- **iOS「在线升级」页**：`IosOverlay.Update` / `IosUpdateScreen`（我 → 更新、缓存与诊断）。进入自动检查 GitHub latest；发现新版后一个「一键升级」完成下载 → SHA-256/大小校验 → 拉起系统安装器；无未知来源权限时引导系统设置，返回「继续安装」不重复下载；旧版诊断保留在右上角和底部入口。
- QA-only `tools/mock-bridge.mjs 8788 long`：16 个 QA 长列表会话，滚动内容穿到底部 Haze 玻璃下被实时模糊；截图 212/213。
- `versionCode 33` / `versionName 0.8.0-compose`；APK 33,670,368 bytes / SHA-256 `c3aacc9e28e2baef728c07792db1494d9f336cb7a77a857d8f92bbeeb5faadd9`；同包名/签名。

### Verification
- 独立只读 AVD 5558：`tools/qa-whatsapp-ios-v080.ps1 -Fresh` → 35/35 断言通过、无 FATAL；截图 187–204（202 为新在线升级页，203 为旧版诊断入口）。
- 暗色 205–211；长列表 Haze 212/213；转场路径在 QA push/pop 流程中全程通过。
- `aapt2`: versionCode 33 / 0.8.0-compose / label Ctomall AI；保留 `windowSoftInputMode=adjustResize`；签名同主 App。
- 5554 的 v0.5.0 linked 实例未动；OTA 发布后实测：v0.7.1 旧入口经 GitHub latest 升级到 code33（214–217），v0.8.0 新页用同源 QA code32 包一键升级到 code33（218–222）；详见 `docs/QA-WHATSAPP-IOS-V080.md`。

### Released
- GitHub Release `v0.8.0-compose`（非 pre-release，latest）；资产 APK + `update.json`（versionCode 33）。
- 文档：[docs/V0.8.0-DARK-TRANSITIONS-OTA.md](docs/V0.8.0-DARK-TRANSITIONS-OTA.md) · [docs/QA-WHATSAPP-IOS-V080.md](docs/QA-WHATSAPP-IOS-V080.md)。

### Boundaries
- 没有 SF Pro/苹方、灵动岛或 iOS 系统手势；Haze 1.7.3 没有完整 AGSL 折射/色散；转场未做共享元素/滑动返回。
- 一键升级不能绕过 Android 系统安装确认；首次需未知来源权限。
- 真实账号历史/发送/ACK/重连未在 v0.8.0 上回归；长列表和成功发送专项是 QA Mock。

## v0.7.1-compose · 2026-12-20 · 修复键盘弹起时整页被平移 / 发送后空输入栏残留

### Fixed
- `AndroidManifest.xml` 的 `MainActivity` 显式 `android:windowSoftInputMode="adjustResize"`。v0.7.0 未声明软键盘模式，部分机型/OEM 取默认 `adjustPan` 把整个窗口上移：Haze 顶栏被推出屏幕、消息贴状态栏、输入栏悬在键盘上方。修复后保留 `enableEdgeToEdge()` + `imePadding()`，由 Compose 随 IME inset 重排。
- `IosThreadScreen.sendDraft()` 点击发送时**立即**取 `draft.trim()` 并清空 `draft`（不再等 `/api/send` 返回后才清）；失败照旧走 outbox「待发送」bubble，成功仍 `trackSent` + 重拉 `/api/messages`。空白草稿提交直接清空。
- `IosComposerGlass.submitComposer()` 统一处理：触感 → `editing=false` → `focusManager.clearFocus(force=true)` → `keyboard?.hide()` → `onSend()`；发送按钮和 IME 共用。`KeyboardOptions(imeAction=ImeAction.Send)` + `KeyboardActions(onSend=…)`，Gboard 发送键可用。空 draft 时发送箭头 38% 透明。
- `versionCode 32` / `versionName 0.7.1-compose`；APK 33,637,600 bytes / SHA-256 `27c9b844e98c72211ea26d275757fe8e2b0aa69c874fcb090f32ddb48e7f6a1b`；同签名/同包名。

### Verification
- 独立只读 AVD `emulator-5558`：`tools/qa-whatsapp-ios-v071.ps1 -Fresh` → 34/34 断言通过，无 FATAL（截图 166–182）。
- QA Mock 成功发送专项：输入 `Phase 0 POC test reply` 点界面发送 → bubble delivered/read，输入栏立刻折叠+键盘关闭（183）；再次打开空输入栏，头栏仍在屏内、输入栏贴键盘（184、186）；`IME send test` 用 Gboard 发送 → 同样成功（185）。
- `aapt2 dump xmltree`：`windowSoftInputMode=0x00000010`（adjustResize）；`aapt2 dump badging`：versionCode 32 / versionName 0.7.1-compose。
- `emulator-5554` 的 v0.5.0 linked 实例未重装、未清数据；仍是 linked=true，4 个会话（3 seed + 真实 `ctomall-well` 2 条消息）。
- 未在本地 AVD 重现用户实机的 adjustPan 画面（该环境默认已 resize）；修复是标准 `adjustResize` + 输入态加固，实机仍待用户验证。

### Released
- GitHub Release `v0.7.1-compose`（非 pre-release，latest）；资产 APK + 更新后的 `update.json`（versionCode 32）。
- 文档：[docs/V0.7.1-IME-FIX.md](docs/V0.7.1-IME-FIX.md) · QA：[docs/QA-WHATSAPP-IOS-V071.md](docs/QA-WHATSAPP-IOS-V071.md)。

### Boundaries
- 成功发送专项用 QA Mock，不是真实 WhatsApp 账号；5554 的真实会话未在本版重验。
- Haze 1.7.3 真实背景模糊沿用；没有完整 AGSL 折射/色散；无 SF Pro/苹方、灵动岛或系统手势。

## v0.7.0-compose · 2026-12-20 · Liquid Glass 质感增强（Haze 真实背景模糊 / Inter / 弹簧触感）

### Changed
- 新增 `dev.chrisbanes.haze:haze:1.7.3`（Apache-2.0）依赖；`iosGlass` modifier = `shadow + clip + hazeEffect(source) + IosGlassSheen 高光 + IosGlassEdge 描边`。`HazeStyle`：24dp 模糊、0.035 noise、半透明米白 tint；`fallbackTint` 给旧系统降级。
- 首页/所有 top-level tab：`WhatsAppIosShell` 的 `tabHaze` 捕获 tab 内容，`IosBottomTabBar`（无文字浮动五图标）在 Haze 上采样并叠加。列表/设置滚动内容穿过底栏时被真实模糊。
- 线程：`threadHaze` 采样全屏涂鸦背景；返回圆钮、头像/姓名胶囊、视频/电话胶囊与 `IosComposerGlass` 输入栏均用 Haze 玻璃 + 高光。Haze 1.7.3 在 Android 12+ 默认真实模糊（RenderEffect），旧系统自动走 fallback。
- 引入开源 **Inter** 可变字体（`res/font/inter_variable.ttf` + `docs/licenses/Inter-OFL.txt`），注册 400/500/600/700，经 `CompositionLocalProvider(LocalTextStyle…)` 全壳生效；中文 fallback 系统 Noto Sans SC；不打包 SF Pro/苹方。
- 动效/触感：底部 tab 图标按压 `spring(dampingRatio=0.55, stiffness=720)` 缩至 0.86f + `HapticFeedbackType.TextHandleMove`（无 Material 水波纹）；顶部圆钮/动作表/发送/麦克风也触发触感；输入栏空态↔输入态 `animateContentSize(spring(0.82, 560))`。
- `versionCode 31` / `versionName 0.7.0-compose`；APK 33,637,576 bytes，SHA-256 `f98e76063483be363f83d5fb8816d3a129a0b8647c8b12ebf4e295da6cb9c5e7`；同包名/同 RSA 3072 签名。

### Verification
- 在独立只读 AVD `emulator-5558`（`whaleness-clean`, 1080×2400, Android 16）上 34/34 断言通过、App pid 无 FATAL；`tools/qa-whatsapp-ios-v070.ps1 -Fresh`；截图 148–164 + 165 玻璃局部裁切。
- 5558 无互联网（network=dns failed）仍可返回 `status=qr` 并显示 QR；QA 放宽为不需要 `tcp ok`。`emulator-5556` 被别的会话切到 `dev.dsh.webnative.debug`，未再占用；5554 的 `linked=true` 会话与中继保持未动。
- 文档：[docs/V0.7.0-LIQUID-GLASS.md](docs/V0.7.0-LIQUID-GLASS.md)、[docs/QA-WHATSAPP-IOS-V070.md](docs/QA-WHATSAPP-IOS-V070.md)；licenses：`docs/licenses/Inter-OFL.txt`、`docs/licenses/Haze-1.7.3-LICENSE.txt`。

### Released
- GitHub Release `v0.7.0-compose`（非 pre-release，latest）— 2026-12-20；资产 `CtomallAI-v0.7.0-compose.apk`（33,637,576 bytes）+ `update.json`。
- latest 清单：<https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json> → versionCode 31 / versionName `0.7.0-compose` / SHA-256 `f98e7606…c5e7`；main 已推送。

### Boundaries
- 真实背景模糊已接入，但**没有完整 AGSL 折射/色散 shader**；高光/描边为自绘近似；未打包 SF Pro/苹方、无灵动岛/系统手势；仍是 Compose 原生实现。
- 无 arm64 真机/帧率功耗/Android 8-11 降级实测；真实 `linked=true` 运行态、真实历史/发送/ACK/重连、AI key、OTA 实际升级本轮未回归；QA 仍用 `/api/demo/seed`。

## v0.6.0-compose · 2026-12-20 · Android 原生 Compose 还原最新 iOS 版 WhatsApp（Liquid Glass）

### Changed
- **参考修正**：App Store 展示图为旧版大标题 + 文字 tab；用户指出不是最新后，改以 WABetaInfo 2026-11-27 无文字 tab bar、2026-12-18 重做聊天栏、2026-07 更圆气泡、2026-09 全量 Liquid Glass 的 iOS 截图/说明为准。参考图仅分析用，未入库。
- 新文件 `WhatsAppIosUi.kt`（全 Compose，Android 原生，无 WebView）；`MainActivity.CtomallComposePreview()` → `WhatsAppIosShell()`，旧 `WhatsAppBridgeUi.kt` 保留回退；`WaSeenStore` 改 internal；`MainActivity` 旧边界文案同步为 v0.6.0 / code 30。
- 首页：居中「聊天」、`…` 和绿色 `+` 圆按钮；「我的状态 / 本机桥」48dp 状态圆；搜索胶囊；`全部 / 未读` chip + 筛选按钮（动作表含群组、全部、未读）；平色圆头像 46dp、未读 badge；seed 标签；E2E footer；**浮动半透明无文字五图标底栏**（更新/通话/联系人/聊天/我，后者圆形头像进入设置）。
- 线程：壁纸全屏延伸到顶底；玻璃质感浮动返回圆钮 / 姓名头像胶囊 / 视频电话胶囊；`IosBubbleShape` 22dp 圆角+尾巴；outgoing `#2FAE67` 绿底白字、incoming 白底黑字；白色半透明日期药丸；保留 2s 轮询/自动滚底。
- 统一玻璃输入栏：空态单行（+/输入消息/贴纸/相机/麦克风），输入后两行（上方扩展 BasicTextField，下方 +/贴纸/绿色发送）；空态点击占位区经 `FocusRequester` 获得焦点；发送后 `keyboard.hide()` 再清输入；保留 `sendMessage`/outbox/重试/移除/退避/ACK。
- 更新/通话/联系人 tab 与「我」设置 tab（iOS grouped 列表）：桥 / 关联设备 / 桥状态 / AI 审阅 / 更新诊断 / 版本；搜索、新聊天、关联设备、AI/关于外层统一居中导航与 iOS 圆角/分组视觉。
- `iosQaSeedJids`：即使 `linked=true` 也给 `/api/demo/seed` 的 3 个会话固定打 `seed` 并显示来源提示，修复 v0.5.0 扫码后 seed 标记消失。
- `versionCode 30` / `versionName 0.6.0-compose`；APK 33,102,976 bytes，SHA-256 `63988d4cbfed3708e1decb2484a97094facdbf2e179d4843ed3c228cbeeab3cb`；同 `com.ctomall.ai` 包名与 RSA 3072 签名。

### Verification
- `:app:assembleRelease -PcomposeMain=true` 成功；`adb -s emulator-5556 install -r` → Success；aapt2：code 30 / 0.6.0-compose；apksigner 同证书；native-code 4 ABI 未变。
- 新 `tools/qa-whatsapp-ios-android.ps1 -Serial emulator-5556 -ForwardPort 18789 -Fresh` → **34/34 断言通过**，App pid 无 FATAL；截图 `131…147-apk-v060-ios-*.png`；证明自动桥启动、真实 QR（5556 进入 status=qr）、seed 标注持久、筛选/搜索/输入态/失败待发→重试 attempts 1→移除、设置/关联设备/AI/诊断/新聊天入口。
- **不碰 5554**：保留 v0.5.0 真实扫码后的 linked 会话（`linked=true`、`status=open`、`me=256766432426:35@s.whatsapp.net`、截图 129/130）与中继；QA 的 `-Fresh` 只在 5556 清数据。
- 文档：[docs/V0.6.0-IOS-WHATSAPP.md](docs/V0.6.0-IOS-WHATSAPP.md)、[docs/QA-WHATSAPP-IOS-ANDROID.md](docs/QA-WHATSAPP-IOS-ANDROID.md)。

### Released
- GitHub Release `v0.6.0-compose`（非 pre-release，latest）— 2026-12-20；资产 `CtomallAI-v0.6.0-compose.apk` + `update.json`。
- latest 清单：<https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json> → versionCode 30 / versionName `0.6.0-compose` / size 33,102,976 / SHA-256 `63988d4c…ab3cb`。
- main 已推送；5554 上 v0.5.0 linked 会话仍未升级，不代表设备已自动安装 v0.6.0。

### Boundaries
- 高阶 iOS Liquid Glass 用半透明米白 + 白描边 + 阴影近似，非系统级实时背景模糊；无 SF Pro 字体/灵动岛/官方图标/壁纸/头像素材；头像平色首字母/群组图标。不是逐像素复制。
- 2026-12-18 新聊天栏当时在 TestFlight 逐步放量，iOS 侧未升级用户可能看到前一个聊天栏。
- 本轮 QA 用 `/api/demo/seed`，未完成真实历史同步/发送成功/ACK/重连；v0.5.0 仅证实扫码 linked=true。AI key、App 内 OTA 实际下载安装、arm64 真机未重跑。

## v0.5.0-compose · 2026-12-20 · WhatsApp 风格界面 + Rust 桥冷启动接入

### Changed
- 新增 `WhatsAppBridgeUi.kt` 主壳；`CtomallComposePreview()` 改为 `WhatsAppBridgeShell()`。旧 AI 审阅、更新/诊断、OTA、Keystore、缓存、outbox 代码保留并从新菜单可达（`LegacyAiPreviewScreen` / `LegacyProfileScreen` wrapper）。
- 聊天首页按 Android WhatsApp 浅色语言重做：纸白底、`WhatsApp` 顶栏 + 搜索/更多菜单；`全部 / 未读 / 群组` chips 真实生效；圆形渐变头像、时间、绿色未读 badge、FAB `新聊天`；底部四 tab `聊天 / 更新 / 社群 / 通话`，选中态浅绿胶囊。未读是本地 `WaSeenStore` 的 unseen 差值（不是官方未读数）；群组按 `@g.us`。
- 线程：手绘浅米色涂鸦背景、白 incoming / 浅绿 outgoing 气泡、日期 chip、5/16dp 圆角；`/api/messages` 的 read → 蓝双勾、delivered → 灰双勾、其他 fromMe → 单勾；圆角输入栏（表情/附件/相机/语音/发送）；新内容自动滚底。
- 失败/待发：`/api/send` 失败仍写 outbox，但输入框清空并显示琥珀色 `等待发送 · 点击重试或移除` 气泡；点击打开「立即重试 / 移除 / 关闭」对话框；重试 attempts+1、显示下次自动重试时间；成功回写才用 bridge 的 ACK 映射。保留 `linked=true` 时 15/30/60/120/300s 自动退避与 2s 线程轮询。
- 桥接：冷启动若 8788 不可达且 `WaNative` 已加载，自动 `BridgeService.start()` 并延迟刷新；若 8788 已被其他服务（例如 QA Mock）占用则不抢占。更多 → 设置：显示 native 版本、在线/linked/status/会话数；关联设备页轮询 `/api/qr.png` 显示真实 QR；提供启动/刷新状态按钮。
- 更新/社群/通话 tab 采用 WhatsApp 风格空状态并明确说明桥当前没有状态/社群/通话接口，不伪造数据。
- 自绘绿色自适应启动图标（`mipmap-anydpi-v26/ic_launcher*.xml` & `ic_wa_launcher_foreground.xml`），替代默认 Android 图标。
- `versionCode 29` / `versionName 0.5.0-compose`；APK 32,971,904 bytes，SHA-256 `71fc7f950435bba41df8bf62e1c3df90e78ccb5c57de834753cade43a6a10f57`；同 `com.ctomall.ai` 包名与 RSA 3072 签名。

### Verification
- `:app:assembleRelease -PcomposeMain=true` 成功；`adb install -r` 到 Android 16 x86_64 `emulator-5554` → Success。
- 新增 `tools/qa-whatsapp-android.ps1`（UTF-8 BOM）。`-Fresh` 自动清模拟器数据、启动 App、等桥 `/api/session` settle 后注入 QA seed；**41/41 断言通过**，当前 App pid 无 `FATAL EXCEPTION`。覆盖筛选、未读清除、群组、线程、搜索、新聊天、设置、关联设备、AI/诊断、更新/社群/通话空态、`not connected` 失败 → 待发 → 重试 attempts=1 → 移除。
- aapt2：`com.ctomall.ai` / code 29 / `0.5.0-compose` / label `Ctomall AI`；apksigner 证书 SHA-256 `f6163de8add6e07da70f95dd6f187d0ad96a2a81285f1825fb6cc1c91d6a78a3`。截图 107–128；无 `tools/_wa-*`/旧 `_current-*` 临时文件。
- 记录见 [docs/V0.5.0-WHATSAPP-BRIDGE.md](docs/V0.5.0-WHATSAPP-BRIDGE.md) 与 [docs/QA-WHATSAPP-ANDROID.md](docs/QA-WHATSAPP-ANDROID.md)。

### Boundaries
- 高保真界面/交互还原，**不是像素级复制**；未使用官方字体/图标/壁纸，设置/关于页标注非官方、与 Meta 无关联。不同 WhatsApp 版本布局可能不同。
- 未真实扫码：`linked=false`，3 会话来自 `/api/demo/seed`，不是真实 WhatsApp；本轮未重跑 QR relay 到 `hasQr`、真实历史同步、发送成功、ACK、重连；真实 AI key / GitHub OTA / arm64 真机未重测。
- 更新/社群/通话、媒体、语音、联系人/建聊接口未接入；仅显示诚实空态/提示。`update.json` 是待发布草稿，**未推送 / 未发布 GitHub Release**。

## v0.4.4-compose · 2026-12-20 · H5 搜索页与系统返回键

### Changed
- 消息首页搜索 icon 从视觉占位改为可点：H5 风格 `ChatSearchScreen`（ArrowBack + 圆角描边搜索框 + placeholder「搜索会话和消息」+ 分隔线 + `会话` 结果计数 + 空 query / 无结果提示）。
- 本地内存搜索当前 chats：name / lastText / jid 子串匹配（ignoreCase，trim）；结果复用 ChatRow 渐变头像/tag/条数；不请求 bridge、不改数据。
- `BackHandler`：搜索页系统返回关闭搜索回消息首页（键盘显示时第一次先收键盘）；线程页系统返回回消息列表，不再退出 Activity。
- versionCode 28 / versionName `0.4.4-compose`；APK 32,872,052 bytes，SHA-256 `db2f9fded44b29e06fd64d9077ee3d339f5f6b0942c1208a58efc9237af239b3`。

### Verification
- v0.4.3 code27 → adb install -r v0.4.4 code28 Success；cache 3 会话 / AI 配置保留；截图 105 搜索页空状态、106 输入 `8613912` → 1 个结果 阿哲（`861` 为 2 个结果）。
- 系统返回：键盘先收、再退出搜索回消息首页；线程内系统返回回首页；aapt2 code28 / 0.4.4-compose；apksigner 同证书；logcat 无 FATAL；无 forward/reverse；总截图 106（APK 80）。

### Boundaries
- 搜索只匹配已加载 chats 的 name / lastText / jid，不是全部历史全文；无 H5「消息 · N」独立结果区；搜索页仍显示底部 dock。未重跑 AI 生成审批 / OTA / QR 全量回归；真实账号 / 真实 AI 仍 blocked。

## v0.4.3-compose · 2026-12-20 · H5 视觉还原收尾（线程涂鸦 / AI 徽标 / 查看会话）

### Changed
- 线程消息区 `drawBehind` 重画 H5 `.chat-scroll` 160dp 涂鸦 tile（#007A60 约 8%、1.4dp 圆头描边；+ / 圆圈 / 波浪 / × / 气泡 / chevron / 拱形）底色 #EEF4EA。
- H5BottomDock AI 位置增加橙色 pending badge：读 `PreviewAiReceiptStore` 的 `decision=="pending"` 数量（本轮设备=1）；无 pending 隐藏，>99 显示 99+。
- 消息首页 `查看 N 个会话 →` 变为可点：`rememberLazyListState` + `animateScrollToItem` 滚到会话区（内容不够长时为最大滚动位）；截图 102。
- 我的账号卡副标题压缩为 `com.ctomall.ai · 0.4.3 · code 27` 单行。
- versionCode 27 / versionName `0.4.3-compose`；APK 32,872,052 bytes，SHA-256 `935abee0015800645a5b65b263252b5d2dded179e0fc9adde0b81b150f9121d5`。

### Verification
- v0.4.2 code26 → adb install -r v0.4.3 code27 Success；cache 3 会话 / AI 配置保留；截图 100（主屏 AI badge=1）、101（线程涂鸦 pattern、dock 隐藏）、102（点查看会话后的滚动位置）；aapt2 package/code27/name 0.4.3-compose；apksigner 同证书；logcat 无 FATAL；总截图 102。

### Boundaries
- 后续功能回归：消息首页 `打开审阅台 →` 可进 AI 审阅；QA Mock 8791 生成草稿成功（截图 103）；我的 OTA 检查真实 GitHub HTTPS → 已是最新 0.4.3-compose code27（截图 104）；生成后切 tab AI badge 1→2（真实 pending）。清理 reverse/force-stop/停 mock；无 FATAL；总截图 104。
- 仅做视觉 + 草稿生成/OTA 检查回归；未点批准/拒绝、未重跑 QR relay；AI badge 非 Flow（切 tab 后刷新）；涂鸦为近似重画；woff2 字体未迁；chips / 搜索仍视觉；通话 / 客户仍占位；真实账号 / 真实 AI 仍 blocked。

## v0.4.2-compose · 2026-12-20 · 按 H5 原稿恢复 Compose 主客户端视觉

### Changed (user chose A — keep Compose, restore H5 look)
- H5 design tokens 回填：Bg #F5F8F2 / Surface #FCFEFA / Ink #10241D / Ink2 #3F554C / Ink3 #63776D / Green #007D63 / Deep #005B47 / Mint #DFF2E8 / Soft #EBF1E9 / Needs #B54D19 / Amber #FBEBDE / ChatBg #EEF4EA / BubbleOut #D8F1DF。
- Scaffold bottomBar 从 Material NavigationBar 改为 H5 悬浮圆角 dock：消息 / 通话 / AI / 客户 / 我的（5 项、选中墨绿 pill）；聊天线程隐藏 dock；通话/客户为诚实占位。
- 消息首页：InboxTopBar 品牌/AI badge/搜索/M 头像；InboxHero 日期 + `N 条 AI 草稿，等你过目。`（pending 回执实数，橙色数字）+ CTA + 说明；InboxFilterRail；InboxBridgeLine；SectionHeading；ChatRow 46dp 渐变头像 / tag / 条数 pill / 分隔线。
- 线程：ArrowBack/头像/刷新 icon 顶栏；ChatBg；5/16dp 圆角气泡 + 边框；24dp 圆角输入 + 圆形发送 icon。
- ScreenTitle 改为 H5 的 eyebrow + 34sp ExtraBold 标题 + subtitle；AI `你点头，才算数。`；我的 `信任，要看得见。` + H5 账号卡；InfoCard/ProfileCard 圆角描边。
- versionCode 26 / versionName `0.4.2-compose`；APK 32,872,052 bytes，SHA-256 `c5622f684408d290a115bb5585f12a7feb8af45d3c80e0ed34eb1d1139724771`。

### Verification
- v0.4.1 code25 → adb install -r v0.4.2 code26 Success；原 cache 3 会话 / AI 配置保留。
- 消息 / 我的 / AI / 线程（截图 96–99）均按 H5 框架渲染；打开阿哲线程时 uiautomator 无 bottom dock labels（已隐藏）；通话、客户占位页可打开（uiautomator 文案）；logcat 无 FATAL；无 forward/reverse；总截图 99。

### Boundaries
- 非像素级：H5 的 woff2 字体未迁 Compose（系统字体），聊天背景涂鸦 pattern 未复刻；chips / 搜索 icon 为视觉；`查看 N 个会话` 静态文字；AI 配置/回执与我的诊断卡片内部仍 Compose 组件。
- H5 的完整通话/客户/客户详情等页面未迁入（占位页明确标注）；未重跑 AI 生成审批 / OTA / QR relay 全量回归；真实账号验证 / 真实 AI key 仍 blocked；安全配置沿用 v0.4.1。

## v0.4.1-compose · 2026-12-20 · 收紧 cleartext（仅 loopback）与 allowBackup=false

### Changed
- 新 `res/xml/network_security_config.xml`：base-config `cleartextTrafficPermitted=false`；仅 `127.0.0.1` / `localhost` domain-config 允许 cleartext（内嵌桥 / QA Mock / 本机模型）。
- AndroidManifest：`usesCleartextTraffic=false`，`networkSecurityConfig=@xml/network_security_config`，`allowBackup=false`。
- ProfileScreen 当前状态版本动态读取（替换写死 v0.4.0-compose 文案；最终 versionName 0.4.1-compose code25）。
- versionCode 25 / versionName `0.4.1-compose`；APK 32,855,668 bytes，SHA-256 `50d4812520900860ef79d619592cbea6d350a00d05a33417f01d9d2c9fb07a3e`。

### Verification
- v0.4.0-compose(code24) → adb install -r v0.4.1-compose(code25) → Success；启动仍显示迁移缓存 3 会话。
- aapt: package com.ctomall.ai / code25 / 0.4.1-compose / label Ctomall AI；xmltree: allowBackup=false、usesCleartextTraffic=false、networkSecurityConfig=@0x7f0b0000；apksigner Verifies 同证书。
- 我的页 `0.4.1-compose · code 25 · Compose 原生主客户端`（截图 93）。
- 点启动本机桥 → 约 6s：`在线 · status=idle · linked=false · 3 个会话`（loopback HTTP 在 cleartext=false + networkSecurityConfig 下仍可用）。
- **后续回归**：QA Mock model(8791) → AI 审阅生成草稿成功（qa-mock 草稿 + 引用依据 + risk；截图 94）；我的页 GitHub OTA 检查（真实 HTTPS）→ `已是最新：清单 0.4.1-compose (code 25) ≤ 当前 code`（截图 95）；loopback AI gateway 与外部 HTTPS 都仍可用。
- 总截图 95；logcat 无 FATAL；无 forward/reverse。

### Boundaries
- 真实账号验证仍 blocked：linked=false；未用户测试号扫码、无真实历史 / 收发 ACK / 断线重连；3 seed 会话不是真实 WhatsApp。
- 仅验证 manifest 属性与 loopback 可用；未做外部 cleartext HTTP 拒绝实测；后续回归已验证 AI QA Mock 草稿生成 & GitHub OTA 检查，QR relay 未重跑。
- AI endpoint/model、回执、outbox、cache 仍未加密；API key 用 Android Keystore；allowBackup=false 不等于加密；无真实 provider key。

## v0.4.0-compose · 2026-12-20 · Compose 原生主客户端上线 GitHub 主 OTA

### Released
- `versionName=0.4.0-compose` / `versionCode=24` / applicationId `com.ctomall.ai` / label Ctomall AI / 同一签名证书；APK 32,855,072 bytes / SHA-256 `0223c8a14cd515192a467c63eb66974a01dcd0cc7daf663783d6e97e213c2f5d`。
- GitHub Release `v0.4.0-compose` 非 pre-release（latest），资产 APK + update.json；root update.json versionCode24 / versionName 0.4.0-compose / size 32855072 / sha256 `0223c8a1…` / apkUrl v0.4.0-compose。
- 主 OTA latest 从 WebView v0.3.6 code10 切到 Compose 主客户端；WebView release 保留历史。
- 继承 candidate.2 全部：Compose 消息 / outbox 退避 ACK 回执 / 缓存 / AI 网关草稿审核 / 运行回执 / Keystore / 内嵌 whatsapp-rust 桥 / 真实 QR 显示 / OTA / 旧 ai_gateway + DomainStore + outbox 一次性迁移。

### Verification
- `gradlew -PcomposeMain=true :app:assembleRelease`；aapt → package com.ctomall.ai / code24 / 0.4.0-compose / label Ctomall AI；apksigner Verifies 同证书 f6163de8…。
- candidate.2 (code23) → adb install -r v0.4.0-compose → Success；dumpsys versionCode24 versionName0.4.0-compose；启动仍显示迁移缓存 3 会话；我的页 `0.4.0-compose · code 24 · Compose 原生主客户端`（截图 89）。
- 发布后验证 /releases/latest tag v0.4.0-compose；/releases/latest/download/update.json = code24 / 0.4.0-compose / 32855072 / 0223c8a1…；release asset 同 size/sha。
- 本轮未在正式包重跑 AI / OTA / Keystore / QR 全量回归；同源 candidate.2 与 preview 的验证作参考。当轮总截图 89。
- **后续 QA**：降级回旧 WebView v0.3.6 → 启动自动检查 latest → 发现 v0.4.0-compose → 立即更新 → 下载 32,855,072 bytes → SHA-256 → 系统 installer → App installed → Compose code24。截图 90–92；总截图 92。（详见 [V0.4.0-COMPOSE-OTA-UPGRADE.md](./docs/V0.4.0-COMPOSE-OTA-UPGRADE.md)）

### Boundaries
- **v0.4 真实账号验证仍未完成**：linked=false；无用户专用测试号扫码，无真实历史 / 收发 ACK / 断线重连；QR 仅 QA-only relay 下生成显示过，未扫码。
- 3 seed 会话 / QA Mock 不是真实 WhatsApp；AI 仅 QA Mock，无真实 provider key。
- 旧 WebView v0.3.6 → 真实 GitHub 主 latest → 系统安装 → 0.4.0-compose 的完整端到端已在后续 QA 补测通过（截图 90–92）。
- `usesCleartextTraffic=true` 仍临时；AI endpoint/model、回执、outbox、cache 未加密；迁移 best-effort；Compose 未使用统一 DomainStore。

## v0.4.0-compose-candidate.2 · 2026-12-20 · 主 App 旧数据迁移到 Compose（未 promote）

### Added
- `LegacyUpgradeImport.kt`（MainActivity.onCreate 调用；仅 package com.ctomall.ai）：一次性迁移旧 v0.3.6 数据；`compose_preview_migration.legacy_main_v1` flag；旧文件保留。
- 旧 `ai_gateway` → Compose `compose_preview_ai`：endpoint/model；旧 Keystore alias `ctomall_ai_gateway_aes_v1` / AAD `ctomall-ai-gateway` 解密 → 新 alias `ctomall.compose.ai.api_key.v1` 重加密；Compose 已有 config 则跳过。
- 旧 SQLite `ctomall_domain.db` read-only → 3 chats + 4 messages 导入 PreviewCache（max synced_at）；5 条 outbox read 回执 → `OutboxStore.importLegacy`（id 去重，保留 state/attempts/bridgeMsgId）。
- versionCode 23 / versionName `0.4.0-compose-candidate.2` / APK 32,855,080 bytes / SHA-256 `ebf5b9ae95dc09021f709188b41e7175bf79940e7a62e258b80ef8a25728e551`。

### Verification
- 清空主包 compose_preview_*.xml（保留 ai_gateway / ctomall_domain.db / shell）模拟首次从 WebView 升级；安装 candidate.2(code23) → Success。
- 启动（桥未启动）：`桥暂不可用 · 显示本地缓存`、`本地缓存 · 3 个会话 · 同步于 00:15`、阿哲/妈妈/设计组（来自旧 DomainStore），截图 87。
- compose_preview_ai：endpoint 127.0.0.1:8791、model qa-mock、apiKeyCipher/IV 非空；AI 页显示 API key Android Keystore AES-GCM（已保存）、上下文 4 条 linked=false seed（截图 88）。
- compose_preview_cache 含 3 chats + 4 messages；compose_preview_outbox 5 items 全 read；migration flag true。阿哲线程 4 条消息 + 发送回执面板（view 内 3 条 read，prefs 5 条）。
- 强制停止 / 无 forward/reverse；logcat 无 FATAL。总截图 88。

### Boundaries
- **未 promote**：update.json / 主 latest 仍 v0.3.6 code10；preview 包不执行迁移。
- 仅本机旧 QA 数据迁移测试；未真实扫码 / linked=true / 历史 / ACK / 断线重连；本轮未开 relay/QR。
- best-effort：失败仍置 flag 不重试；不删旧数据；已有 Compose config/cache 则跳过对应项；未测旧明文 apiKey fallback；未在候选包重跑 AI 生成审批 / OTA / Keystore / QR 全量回归。
- Compose 仍用 prefs，非统一 DomainStore；旧 outbox 全 read 无 queued；未替换线上 WebView；cleartext 仍临时。

## v0.4.0-compose-candidate · 2026-12-20 · Compose 主客户端候选（同包名 / 同签名；未 promote）

### Added
- Gradle 属性 `-PcomposeMain=true`：applicationId `com.ctomall.ai`、versionCode 22、versionName `0.4.0-compose-candidate`、label `Ctomall AI`；缺省预览仍 `com.ctomall.ai.compose` / code 21 / `0.3.17-compose-preview`。
- Manifest label 由 `${appLabel}` placeholder 决定；ProfileScreen 包名 / 版本动态读取包管理器，主包显示「Ctomall AI · Compose」「Compose 主客户端候选」「已替换 WebView 入口」；副本地界文案明确未 promote。
- 修复消息列表在线但 0 chats 时回退 demo：以 bridgeConnected（online/cached）为准，0 会话显示解释而非 demo；demo 只在未连接时显示。文案改指 Compose 我的页「启动本机桥」。
- APK `release/CtomallAI-v0.4.0-compose-candidate.apk` 32,838,692 bytes，SHA-256 `5936537bdcabde3672d90ea1c0b8c01161bbfccd9af9b29106f9d00da1b490de`。

### Verification
- 构建 `gradlew -PcomposeMain=true :app:assembleRelease` 成功；aapt：package com.ctomall.ai / code22 / 0.4.0-compose-candidate / label Ctomall AI；apksigner 同证书 f6163de8…。
- 模拟器原有主 App v0.3.6 code10 → adb install -r 候选 Success；dumpsys versionCode22；启动 `com.ctomall.ai/com.ctomall.ai.compose.MainActivity` → Compose 主界面；我的页显示 com.ctomall.ai / code22 候选（截图 84）。
- 我的 → 启动内嵌桥 → 约 7s：`在线 · status=idle · linked=false · 3 个会话`；/api/session sqlite/encrypted/tcp ok hasQr false；/api/chats → 阿哲 / 妈妈 / 设计组（旧 v0.3.6 glass.db seed store 被读出）；消息 tab 3 会话（截图 85–86），阿哲线程 4 条旧 seed 消息加载成功。
- 缺省 `-PcomposeMain` 重新构建确认预览仍 com.ctomall.ai.compose / code21 / 0.3.17-compose-preview。
- 清理 forward，force-stop；logcat 无 FATAL；总截图 86。

### Boundaries
- **未 promote**：update.json / 主 latest 仍 v0.3.6 code10；候选仅 pre-release。
- 仅 smoke：启动 / 我的 / 桥 / 旧 store / 消息；未在候选包重跑 AI / OTA / Keystore / QR 全量回归。
- 3 会话是旧 seed / 回放，linked=false，不是真实 WhatsApp 账号；未扫码；无真实历史 / 收发 ACK / 断线重连。
- 0 会话 demo 回退修复只有代码审阅，本轮 bridge 有 3 会话未现场走到 0 会话分支；cleartext 仍临时；AI 仅 QA Mock。

## v0.3.17-compose-preview · 2026-12-20 · Compose 真实配对二维码（QR 显示）

### Added
- `BridgeSnapshot.hasQr`（`/api/session.hasQr` 与 `WaNative.status().hasQr` 合并）；`BridgeApi.loadQrPng()` GET `/api/qr.png`。
- 「我的」页 `EmbeddedBridgeCard(snapshot, onRefresh)`：`hasQr=true` 显示「扫码配对 · 手机 WhatsApp → 已关联的设备 → 关联设备」，用 BitmapFactory / Image + contentDescription「WhatsApp 配对二维码」渲染；每 1.6s 重取 `/api/qr.png`，hasQr 变 false 清空。
- 「我的」tab 且 snapshot online 时顶层每 1.6s `loadSnapshot` 刷新 status / hasQr。
- versionCode 21 / versionName `0.3.17-compose-preview`；APK 32,838,700 bytes，SHA-256 `1d1afaaae5fa0635edd25c462d832e9be3f40bcc91ca2e10d52c6cf29ac4ae2e`。

### Verification
- v0.3.16(code20) → v0.3.17(code21) adb install -r；Gradle assembleRelease 成功；logcat 无 FATAL。
- QA relay（host 9443→proxy 7897；adb reverse 9443；iptables DNAT 443/5222）+「启动本机桥」→ 约 7s：`在线 · status=qr · linked=false · 0 个会话`；UI 显示 QR（截图 83，uiautomator content-desc 存在）。
- host forward 8788：`/api/session` status=qr / hasQr=true / linked=false / sqlite / encrypted / tcp ok 104.244.43.136:443；`/api/qr.png` 200 image/png 171,888 bytes，sha 前缀 be895f37…。
- 约 25s 后再取：QR bytes / hash 未变（未观察到轮换）；session 仍 qr / linked=false。
- 清理：删除 iptables 两规则（只剩 -P OUTPUT ACCEPT）、移除 reverse/forward、force-stop、停 relay。总截图 83。

### Boundaries
- **未扫码、linked=false、me=null、0 会话**；未验证历史 / 真实收发 / ACK / 断线重连。
- QR 由内嵌桥在 QA-only relay + NAT 网络垫片下生成（不编入 APK）；未观察到轮换。
- 独立预览未替换 WebView / 主 OTA；共用 8788 需二选一；无停止按钮；cleartext 仍临时；仍无真实 AI。

## v0.3.16-compose-preview · 2026-12-20 · Compose 内嵌 whatsapp-rust 桥（可手动启动）

### Added
- 带进 Compose Gradle 源码：`com.glass.chat.WaNative`、`com.glass.chat.StoreKey`、`com.ctomall.ai.BridgeService`（通知 PendingIntent 改指 `com.ctomall.ai.compose.MainActivity`）。
- `sourceSets.main.jniLibs` 引用 `android/jniLibs` 的 arm64-v8a（8.2MB）/ x86_64（10.1MB）`libglassbridge.so`；APK 32,838,704 bytes。
- Manifest 加 `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_DATA_SYNC` / `POST_NOTIFICATIONS` 和 `com.ctomall.ai.BridgeService` service。
- 「我的」页内嵌桥卡：`native: glassbridge 0.2.0 (android x86_64)`、lib loaded true、端口 8788；「启动本机桥」→ BridgeService.start → 4.5s 后 refresh snapshot。
- versionCode 20 / versionName `0.3.16-compose-preview`；SHA-256 `2d7519a562d585360d040277a0447dbf01d13ed459aab87dcc778c356b8f9033`。

### Verification
- v0.3.15(code19) → v0.3.16(code20) adb install -r；Gradle assembleRelease 成功（去 BOM 后 javac 通过）；logcat 无 FATAL。
- 打开「我的」：native glassbridge 0.2.0 (android x86_64)、lib loaded true。
- 点启动本机桥 → 6s 后 `在线 · status=idle · linked=false · 0 个会话`；adb forward 8788 → `/api/session` HTTP200（sqlite / encrypted / tcp ok / hasQr false）、`/api/chats` 0。截图 82；总截图 82。
- 清理：移除 forward、force-stop 预览；8788 不可达，无 reverse。

### Boundaries
- 还没 QR 展示 / 扫码 / 历史 / 真实 ACK / 断线重连；`hasQr=false`，`/api/qr.png` 404；未真实登录。
- 新 package 的 filesDir 是空 store（不是主 App 种子）；与主 App / QA Mock 共用 8788 需二选一；无停止按钮（只能 force-stop）；未请求通知权限。
- arm64-v8a 只打包未真机运行；glassbridge 0.2.0 是主 App v0.3.6 基线（Cargo 未改）；仍未替换 WebView / 主 OTA；cleartext 仍临时。

## v0.3.15-compose-preview · 2026-12-20 · Compose OTA 检查 / 下载 / SHA-256 校验

### Added
- `PreviewUpdater.kt`：`PreviewOtaConfig`（manifestUrl prefs，默认 GitHub 主 latest update.json）；`check`（重定向 ≤6、HTTPS / 仅 localhost HTTP、清单 ≤256KB、versionCode / sha256 / apkUrl 校验、code 比较）；`download`（filesDir/ota temp → SHA-256 + size → update-<code>.apk）；`canInstall` / `openInstallPermission` / `install`。
- `PreviewApkProvider`（authority `${applicationId}.apk` = `com.ctomall.ai.compose.apk`，exported=false，grantUriPermissions）只服务 filesDir/ota 的 update*.apk；AndroidManifest 加 `REQUEST_INSTALL_PACKAGES`。
- 「我的」页 OTA 卡：当前版本 / 清单 URL / 检查更新 / 新版本+notes / 下载并校验 / 未授权提示 / 安装更新。
- versionCode 19 / versionName `0.3.15-compose-preview`；APK 13,664,733 bytes，SHA-256 `ede28a949369847c357a802d8f4e2de1a8035f77d275fb79487ce95d102a9d70`。

### Verification
- v0.3.14(code18) → v0.3.15(code19) adb install -r；Gradle assembleRelease 成功（修掉 Intent.setClipData 链不能 addFlags）；logcat 无 FATAL。
- QA localhost server 8792 + adb reverse；预写 compose_preview_ota.xml；QA manifest code99 / 0.3.99-qa-ota / 13664733 bytes / sha ede28a…；检查更新 → 新版本显示；下载并校验 → files/ota/update-99.apk 13,664,733 bytes，sha256sum 与清单一致（截图 80）。
- adb appops 允许未知来源 → 刷新 → 安装更新 → 系统 Installer 「Do you want to update this app?」（截图 81）→ App installed.，仍 versionCode 19 / 0.3.15（同版本重装，数据保留）。
- 清理：appops 恢复 default、移除 reverse、删除 QA OTA prefs + update-99.apk、停 server。总截图 81。

### Boundaries
- 独立预览不替换 WebView / 主 OTA；无正式 Compose update 渠道；默认 URL 是主 App latest 0.3.6 code10 → 显示 Latest。
- QA 清单 99 仅测试数字，实际安装的是 v0.3.15 code19 APK；未验证真实跨版本升级。
- 仅测 QA localhost manifest；未测真实 GitHub 网络、SHA 不符、404、重定向、大清单；安装授权通过 adb appops 不是 UI 设置。
- 无断点续传 / 后台下载 / 通知 / 旧包清理；仍仅 QA Mock 模型；无真实账号；usesCleartextTraffic 仍临时。

## v0.3.14-compose-preview · 2026-12-20 · Android Keystore 加密 AI API key

### Added
- `PreviewSecretStore`（在 `PreviewAi.kt`）：AndroidKeyStore alias `ctomall.compose.ai.api_key.v1`；AES-256-GCM + AAD `ctomall-compose-ai-key-v1`；`apiKeyCipher` / `apiKeyIv` 存 `compose_preview_ai`，不再写明文 `apiKey`。
- `PreviewAiConfigStore.load()` 改读 `PreviewSecretStore.readKey(context)`；发现旧明文 `apiKey` 自动 `encryptAndPersist` 并 `remove("apiKey")`。`save()` 的新 key 走 `saveKey`（与迁移共用 `encryptAndPersist`）。
- AI 网关卡新增「API key：Android Keystore AES-GCM（已保存）」。
- versionCode 18 / versionName `0.3.14-compose-preview`；APK 13,648,233 bytes，SHA-256 `6af9d71227ac12290ec6294e4f5d9658c1c03695860d379a6eed87279882e1b3`。

### Verification
- 从 v0.3.13 preview(code17) 覆盖；Gradle assembleRelease 成功；logcat 无 FATAL。
- 安装前 `compose_preview_ai.xml`：`apiKey=qa-key` 明文；打开 AI 审阅后：无 `apiKey`，出现 `apiKeyCipher` / `apiKeyIv`；UI 显示 Android Keystore AES-GCM 提示。
- QA Mock bridge+model（8788/8791）：点生成 → 草稿成功（解密出的 key 用于 Bearer）→ 截图 79。
- force-stop 后重启预览 → AI 审阅仍显示 Keystore 已保存 + qa-mock（跨进程解密）。总截图 79。

### Boundaries
- 只加密 AI key：endpoint/model、AI 回执、outbox、预览缓存仍是明文 SharedPreferences。
- Keystore 别名无用户认证 / 无生物识别；卸载 / 签名变化可能丢 key；配置 UI 手输保存未单独自动测试（本轮验证旧明文自动迁移）。
- 独立预览不替换 WebView / OTA；无 BridgeService/JNI；仍只用 QA Mock 模型；无真实账号 / 真实 ACK / 真实 AI。

## v0.3.13-compose-preview · 2026-12-20 · Compose AI 运行回执

### Added
- `PreviewAiReceipts.kt`：`PreviewAiReceipt`（id / createdAt / chatJid / chatName / model / endpointHost / reply / evidenceIds / risk / rejectedEvidence / decision / decisionAt / outboxId / error）与 `PreviewAiReceiptStore`（SharedPreferences `compose_preview_ai_receipts`，最多 50 条）。
- 状态：生成成功 pending、生成失败 error、拒绝 rejected、批准 approved + outboxId（发送失败同时写 error）。
- AI 审阅页底部「AI 运行回执 · 最近 N 条」：最近 10 条 pill / model+时间 / 草稿摘要 / 引用数·host·outbox 短 id / error。
- versionCode 17 / versionName `0.3.13-compose-preview`；APK 13,631,849 bytes，SHA-256 `163dd1c757ef0fd5f1a8d0b669986251a9e6fab9cca78b74df4879f8d08c9fe3`。

### Verification
- 从 v0.3.12 preview(code16) 覆盖；Gradle assembleRelease 成功（修掉 `add` 只读 List 编译错误）；logcat 无 FATAL。
- QA Mock bridge + model（8788/8791 reverse）：生成 → prefs `decision=pending`；批准 → prefs `decision=approved`, `outboxId=5bce735a-e1c0-42ce-b12a-69887de61e51`；再生成 → 拒绝 → prefs 两条 rejected / approved。
- 向上滚动 AI 审阅页 → 截图 78「AI 运行回执 · 最近 2 条」：已拒绝 / 已批准 + outbox 5bce735a。总截图 78。

### Boundaries
- 本轮只测 pending→approved 与 pending→rejected；`error` 回执、发送失败入 outbox 的 approved 路径未自动验证。
- 回执 / AI 配置 / outbox / cache 均未加密 SharedPreferences；最多 50 条；无清理 UI；无 Keystore。
- 独立预览不替换 WebView / OTA；无 BridgeService/JNI；仅 QA Mock 模型；无真实账号 / 真实 ACK / 真实 AI。

## v0.3.12-compose-preview · 2026-12-20 · Compose AI 网关、草稿与人工批准

### Added
- `PreviewAi.kt`：`PreviewAiConfigStore`（SharedPreferences `compose_preview_ai`: endpoint / model / apiKey）；`PreviewModelGateway.requestDraft` 调用 OpenAI 兼容接口（Bearer、`withContext(Dispatchers.IO)`）；最近 10 条消息 + 最后 3 条 incoming 原文作 sources；输出 JSON `{reply,evidence,risk}`；只接受 sources 内 id 证据。
- Compose AI 审阅页：网关卡 / 配置字段保存、上下文卡（selectedChat 或第一个会话；QA Mock 标记）、用 AI 起草、草稿卡（可编辑正文 / 证据 / 风险 / 无效引用计数）、拒绝（不发送）、批准并发送（才调用 `/api/send`；成功 trackSent、失败入 outbox）。
- 修复首次测试 `NetworkOnMainThreadException`：HTTP 迁入 Dispatchers.IO；最终 APK SHA 为 f40c99…（9b72af… 是修复前中间构建，不发布）。
- versionCode 16 / versionName `0.3.12-compose-preview`；APK 13,631,849 bytes，SHA-256 `f40c99ce03914cba591c9285cff2a0bd93962762924e4b7e35491309858eb804`。

### Verification
- 从 v0.3.11 preview(code15) 覆盖；Gradle assembleRelease 成功；logcat 无 FATAL。
- QA Mock bridge(8788) + QA Mock model(8791) 经 adb reverse；adb root 预写 AI prefs（endpoint http://127.0.0.1:8791/v1/chat/completions、qa-mock、qa-key）。
- 生成日志 `POST /v1/chat/completions` / `auth=Bearer present` / `answered with source=m:mock-in-2`；UI 显示草稿 + 证据 + risk（截图 76）。
- 批准并发送：mock 消息 4→5，最后一条为草稿正文；notice「已批准并发送…」；回消息页后新消息读回执 read（截图 77 为批准通知）。
- 再生成 → 拒绝 → notice「已拒绝 AI 草稿，没有发送。」；mock 消息仍 5。总截图 77。

### Boundaries
- 独立预览，不替换 WebView/OTA；无 BridgeService/JNI、AI 回执落盘、Keystore、OTA updater；AI 配置 / outbox 为明文 SharedPreferences。
- 仅 QA Mock 模型验证；无真实 provider key；配置 UI 未在界面手输保存（adb root 预写）；正文可编辑但未自动化验证改后批准。
- 未真实登录；usesCleartextTraffic 仍临时；compose-ui active。

## v0.3.11-compose-preview · 2026-12-20 · Compose outbox ACK 映射与发送回执

### Added
- `PreviewOutboxItem.state`（queued / sent / delivered / read）与 `bridgeMsgId`；`add` 仅在 queued 中按 jid+body 去重。
- `trackSent` / `markSent`：发送成功后行保持为 sent 回执；手动 / 自动重试成功也转 sent。
- `reconcile(context,jid,messages)`：线程每条 `/api/messages` 成功后按 fromMe + 同 text + `ts>=createdAt−2000ms` 匹配；status=read → read，否则 delivered；写 bridgeMsgId。
- 线程新「发送回执 · ACK 映射」卡（已送达 / 已读 + message id + 清除回执）；queued outbox 卡只展示 queued；自动退避只处理 queued。
- versionCode 15 / versionName `0.3.11-compose-preview`；APK 13,615,465 bytes，SHA-256 `4b56ce41b542dca40bb76c3583a4a4ce2b753670df632c0c4188435291471d22`。

### Verification
- 从 v0.3.10 preview(code14) 覆盖；Gradle assembleRelease 成功；logcat 无 FATAL。
- QA Mock linked=true（host mock-bridge + adb reverse 8788）发送 `QA compose ack`：约 2.5s 后气泡 delivered + 回执「已送达 (delivered) · mock-out-1-1797699114386」（截图 74）；6s 后变 read + 回执 read 同 id（截图 75）。
- 拉 SharedPreferences：`state=read`, `attempts=1`, `bridgeMsgId=mock-out-1-1797699114386`。总截图 75；清理 reverse / mock / 预览。
- 本轮未重跑 v0.3.10 自动退避与「清除回执」按钮；真实账号仍 blocked。

### Boundaries
- 独立预览未替换 WebView/OTA；无 BridgeService/JNI、AI 审核 / 回执 / Keystore / OTA updater。
- ACK 来自 QA Mock；不是真实 WhatsApp ACK；规则同主 App，仅 fromMe+text+时间窗，不处理编辑/媒体/重复歧义。
- 自动 flush / 轮询只在线程页；无后台网络回调；outbox 在未加密 SharedPreferences；cleartext 仍临时。

## v0.3.10-compose-preview · 2026-12-20 · linked=true 时自动退避重试

### Added
- `PreviewOutboxItem.nextRetryAt`（旧数据缺失默认 0）；`markFailure` attempts+1 并设置 `nextRetryAt = now + 15s/30s/60s/120s/300s`；attempts≥5 停自动。
- 线程页 `autoFlush = snapshot.online && snapshot.linked`；`LaunchedEffect(autoFlush,outbox)` 在到期时自动 `POST /api/send`：成功删行并重载线程，失败 markFailure 等待下次；`sending` 期间等待，避免和手动发送并发。
- 面板显示「尝试 N 次 · 下次自动 HH:mm · lastError」；attempts≥5 显示「自动重试已暂停」；仍可手动重试 / 移除。
- versionCode 14 / versionName `0.3.10-compose-preview`；APK 13,615,465 bytes，SHA-256 `3b55227f6fd5003f9c6eb9fccf16db98205429fd121ef7b086cb04b4733fd1e8`。

### Verification
- 从 v0.3.9 preview(code13) 覆盖安装；Gradle assembleRelease 成功；logcat 无 FATAL。
- QA Mock linked=true（host mock-bridge + adb reverse 8788）；发送 `FAIL auto test`：手动失败入 outbox → auto attempts1 · 下次自动 00:47（截图 72）；约 16s 后**无手动操作** → attempts2 · 下次自动 00:48（截图 73）；随后拉 SharedPreferences 显示 attempts3 / nextRetryAt。
- 点「移除」后 outbox 面板消失；清理 adb reverse 与 mock。
- 截图 72–73；总截图 73。

### Boundaries
- 仍是独立预览，不替换 WebView / OTA；无 BridgeService/JNI、AI / 回执 / Keystore / OTA。
- 自动 flush 只在进入线程页运行；不后台；不重读 session；无 ACK→outbox 映射、无 in-flight 取消。
- attempts 上限 5 的最后一档未等到实测；未真实登录 / 未真实 AI；缓存/outbox 未加密；cleartext 仍临时。

## v0.3.9-compose-preview · 2026-12-20 · Compose 本地缓存回退与 outbox 移除

### Added
- `PreviewCache.kt` + SharedPreferences `compose_preview_cache`：缓存 `/api/chats` 快照（chatsAt / mock / linked）与每个线程 `/api/messages`（at）。`BridgeApi.loadSnapshot(context)` / `loadMessages(context,jid)` 成功写缓存，失败有缓存时返回 `fromCache=true`。
- Compose UI 缓存回退：列表「桥暂不可用 · 显示本地缓存」「本地缓存 · 3 个会话 · 同步于 HH:mm」；线程黄色条「桥暂不可用，显示本地缓存 · 同步于 HH:mm」仍显示缓存消息；不回到 demo 列表或 error 卡。QA Mock 缓存仍带 mock 标记。
- `OutboxPanel` 新增「移除」；只删 SharedPreferences 中 queued 项，不发网络；notice「已从待发队列移除（未发送）」。
- versionCode 13 / versionName `0.3.9-compose-preview`；APK 13,599,081 bytes，SHA-256 `ddda84e07d36a3665659c56cd4901562bb86bda0827e198538d496f16d9aa15a`。

### Verification
- 覆盖安装自 v0.3.8 preview(code 12)；Gradle `assembleRelease` 成功；logcat 无 FATAL。
- 主桥在线加载 3 会话 + 阿哲 4 条消息 → force-stop 主 App（桥停）→ 线程仍显 4 条 + 缓存条（同步于 00:41），无 error 卡；返回刷新列表显示「桥暂不可用 · 显示本地缓存」+「本地缓存 · 3 个会话 · 同步于 00:41」，未回退 demo。
- 缓存线程 `QA remove` 发送失败入 outbox → 点「移除」→ outbox 面板消失；notice 经 uiautomator 确认。
- 截图 70（缓存线程）/71（缓存列表）；总截图 71。

### Boundaries
- 独立预览仍不替换 WebView 主 OTA；未打包 BridgeService/JNI、自动退避/取消/ACK→outbox 映射、AI/回执/Keystore/OTA。
- SharedPreferences 缓存/outbox 未加密、无 TTL/容量/清空；仅上次成功快照；未单独测试预览进程重启后的缓存恢复。
- 未真实登录 / 真实 AI；seed 缓存不是真实 WhatsApp 消息；`usesCleartextTraffic=true` 仍临时。

## v0.3.8-compose-preview · 2026-12-20 · Compose 发送、失败 outbox 与手动重试

### Added
- Compose 线程页新增 `OutlinedTextField` +「发送」；`BridgeApi.sendMessage(jid,text)` 走 `POST /api/send`；2 秒轮询 `/api/messages`（`delay(2000)`）；成功后清空草稿并等回写；失败则入本机 outbox。
- 新 `OutboxStore.kt`：`SharedPreferences("compose_preview_outbox")` 存 JSON（id/jid/body/createdAt/attempts/lastError）；按 jid+body 去重；`markFailure` attempts+1；成功删除；手动重试。
- `session.mock=true` → `BridgeSnapshot.mock`；状态卡显示「QA Mock · 非真实账号 · linked=true」与「不是真实 WhatsApp 账号 / 消息」。
- versionCode 12 / versionName `0.3.8-compose-preview`；APK 13,599,081 bytes，SHA-256 `53ae05adbac205f6f670367e60b4a2bdacd6dead8605bc1c17a99af2d4c2ccc8`。

### Verification
- Gradle assembleRelease 成功；logcat 无 FATAL；与 v0.3.7 preview(code 11) 覆盖安装。
- 主桥 linked=false：`QA compose send` → HTTP 400 not connected → outbox attempts=0 / lastError；force-stop 重启预览仍存在（uiautomator 确认）。
- 切 QA Mock（host mock-bridge + adb reverse 8788）：线程轮询读 mock 消息；点重试 → mock `POST /api/send` accepted，气泡 `QA compose send` 出现（delivered），outbox 消失；列表刷新显示 QA Mock · linked=true、1 会话 5 条。
- 直接发送 `QA compose direct` 成功：草稿清空，气泡出现，无 outbox。截图 64–67；总截图 69。
- 清理：移除 adb reverse 8788、CDP forward、停止 mock bridge，force-stop 预览/主 App。

### Boundaries
- 仍是独立预览 `com.ctomall.ai.compose`，未替换 WebView / 主 OTA；未打包 BridgeService/JNI、自动退避/取消/ACK→outbox 映射、聊天缓存、AI 网关/回执/Keystore、OTA updater。
- 所有 linked=true / 发送成功来自 QA Mock 桥，不是真实 WhatsApp；主桥未登录 still not connected。预览 `usesCleartextTraffic=true` 临时未收窄。

## v0.3.7-compose-preview · 2026-12-20 · Kotlin + Compose 原生 UI 预览（不替代主 App）

### Added
- 新独立 Gradle 工程 `compose-preview/`：Gradle 9.6.0 wrapper、AGP 9.5.3、Kotlin 2.3.21、Compose BOM 2026.11.01、Material3 1.6.0-alpha01、activity-compose 1.13.0；compileSdk 37.2 / targetSdk 35 / minSdk 26。
- 原生 Compose `MainActivity.kt`：消息列表、消息线程、我的 + AI 审阅入口占位；三个底部导航 tab；输入只读。
- 只读接本机桥：`GET /api/session`、`/api/chats`、`/api/messages`（127.0.0.1:8788）；桥离线时回退 demo 列表并说明。
- 独立包 `com.ctomall.ai.compose`，versionCode 11 / versionName `0.3.7-compose-preview`，label「Ctomall Compose 预览」，与主 App 并存；从同一 `android/signing/keystore.properties` 签名。

### Verification
- `.\gradlew.bat --no-daemon :app:assembleRelease` 成功（最终 rebuild 41s）；aapt2：package com.ctomall.ai.compose / versionCode 11 / versionName 0.3.7-compose-preview / min 26 / target 35 / compileSdk 37.2。
- APK `release/CtomallAI-Compose-preview-v0.3.7.apk` 13,582,697 bytes，SHA-256 `c6509a736f0bc49bd3e9d42969ee97d962a0b0125bd9763a0b008a3c36486aeb`；apksigner Verifies（v2），证书 SHA-256 `f6163de8…d6a78a3` 与主 App 相同。
- 主 App v0.3.6 先起 live bridge → 预览消息页显示「本机桥在线 · idle · linked=false」+ `/api/chats` 3 个 seed 会话；点阿哲 `/api/messages` 加载 4 条消息，uiautomator 确认文本；AI 页面不调用模型；我的页显示包名 / 同签名 / OTA 仍属 v0.3.6。截图 60–63；logcat 无 FATAL。

### Boundaries
- 预览不替换 WebView；不打包 BridgeService/JNI、发送、outbox、ACK、AI 审核 / 回执、凭据配置、OTA updater。需要主 App 的桥服务先运行；否则只显示离线 demo。
- 预览 `usesCleartextTraffic=true` 是全局临时放开（用于 127.0.0.1），生产切换前必须收窄。
- 无真实账号 / 真实 ACK / 真实 AI；seed 回放不是真实消息。Compose 里程碑保持 active；主 App 仍是 v0.3.6 / code 10。

## v0.3.6 · 2026-12-20 · whatsapp-rust 0.9.0 升级（glassbridge 0.2.0）

### Changed
- `whatsapp-rust` / `whatsapp-rust-sqlite-storage` 从旧 git 基线 `d1e0791…` 切到 crates.io **精确 `=0.9.0`**；`Cargo.lock` 的 whatsapp-rust / sqlite-storage / tokio-transport / ureq-http-client 均为 0.9.0。
- 上游 `v0.9.0` tag commit `8574c261646cdfce780f0bb8a67dd592291852d2`；`whatsapp-rust 0.9.0` crate checksum `2fcea2d0…`。`glassbridge` 包版本 `0.2.0`。
- `cargo ndk -t arm64-v8a -t x86_64 … build --release`（cargo 1.100.1 / rustc 1.100.1 / cargo-ndk 4.1.2 / NDK 29.0.14206865）成功；新 .so：
  arm64-v8a 8,599,752 bytes `fc88c9d85dca8248f6a1c2d3de83c8bc643d77eefddbe08473044a1d668a3f91`；
  x86_64 10,565,768 bytes `e43e67b30bcee6c64563c797fda031d47cf0e99fb08a0871b0c3834f6f78ae3f`。

### Verification
- APK `0.3.6 (10)`，9,688,386 bytes，SHA-256 `777a13468aaf3a637a5a98b05c6f93f744e33973081a691df2c36cdc7ccce472`；覆盖安装自 v0.3.5（code 9）；logcat 无 FATAL。
- `CtcomallNative.getBridgeVersion()` → `glassbridge 0.2.0 (android x86_64)`。
- `realBridgeSession()`：`status=idle, linked=false, hasQr=false, storeMode=encrypted, storeKind=sqlite, storeBytes=4096, chats=3, messages=6, net=tcp ok …:443`；旧 0.1.0 加密 store 在 0.9.0 下保持可读。
- 真实消息页显示 3 个 seed 会话；打开「阿哲」4 条消息、无错误；未登录 `/api/send` 仍返回 `not connected`。
- **0.9.0 QR 生成重验**：QA-only relay（host 7897 → relay 9443 → adb reverse / DNAT 443/5222）后约 1s 状态变为 `status=qr, hasQr=true`；`realBridgeQr()` 非空 229,206 字符；页面显示真实 QR 与 glassbridge 0.2.0（截图 59）；**未扫码，linked 仍 false**。测试后已删除 iptables / reverse / relay。
- H5 QA 56 条断言通过；截图 57（Live bridge 显示 glassbridge 0.2.0）/58（桥内 3 会话）/59（0.9.0 真实 QR）；总截图 61。

### Boundaries
- **0.9.0 真实 QR 生成已重验，但未扫码 / 无 linked=true**；真实历史 / 真实收发 / ACK / 断线重连仍属 v0.4 blocked（需要专用测试号）。
- arm64-v8a 只编译并打包，未真机运行；运行时验收为 x86_64 Android 16 模拟器。
- 0.9.0 新特性（PQXDH、scheduled messages、VoIP 等）未启用/未实测；仅沿用现有 mobile companion API。
- 仍非 Compose；seed 回放不是真实 WhatsApp 消息；非官方协议风险不变。

## v0.3.5 · 2026-12-19 · Keystore 加密 API key + AI 运行回执

### Added
- **Android Keystore AES-GCM**：`ModelGateway` 使用 `AndroidKeyStore` alias `ctomall_ai_gateway_aes_v1`（AES-256-GCM / no padding / AAD）加密 API key；SharedPreferences 只存 `apiKeyCipher` + `apiKeyIv`，删除旧 `apiKey` 明文；旧版明文自动迁移。`aiConfigGet` 只返回 hasKey / `keyStorage:"android-keystore-aes-gcm"`。保存时空 key 沿用原密文。
- **AiReceiptStore.java**：`ctomall_ai.db` v1 `ai_receipts`（id/created_at/updated_at/chat_jid/chat_name/model/endpoint_host/source_ids/reply/evidence/risk/rejected_evidence/decision/decision_at/outbox_id/duration_ms/error）。
- **回执闭环**：模型合法 JSON → `aiReceiptCreate` pending；拒绝 → `aiReceiptDecide(rejected)`；批准 → approved + outbox id；`!ok` / 非法 JSON → error 回执。NativeBridge 新方法 `aiReceiptCreate / aiReceiptDecide / aiReceiptList`。
- **H5**「我的 → AI 运行回执」sheet（最近 30 条，状态 / 时间 / 草稿摘要 / model / endpoint host / 引用数 / outbox 前缀 / error）。配置 sheet 文案改为 Keystore 加密。

### Verification
- APK `0.3.5 (9)`，9,045,314 bytes，SHA-256 `3f79c1f31e6cc93094b0c36d9ac21f0e0df85222a70b9d30a518fff91b6fb614`；覆盖安装自 v0.3.4；logcat 无 FATAL。
- 迁移前 prefs `apiKey` 明文存在；安装后调 `aiConfigGet`，再拉 XML：hasPlainApiKey=false / hasCipher=true / hasIv=true / plaintextPresent=false；`keyStorage=android-keystore-aes-gcm`。
- Mock model 加 Bearer 校验后重新请求：日志 `auth=Bearer present` → `answered with source=m:mock-in-2`；生成 pending 回执，duration=87ms，evidence 1 条。
- 拒绝：DB `decision=rejected`；批准：`decision=approved, outbox_id=c325fed5…`，outbox 最终 `state=read, bridge_msg_id=mock-out-1-1797695532455`。
- QA `BADJSON` 触发 mock 返回 `not valid json` → 错误卡 + DB error 回执；最终 4 条回执 rejected/approved/rejected/error；强杀重启后 hasKey=true、回执数 4（持久化）。
- H5 QA 56 条断言通过；截图 54–56；总截图 58。

### Boundaries
- 未配置/未调用真实模型 provider；qa-mock 仍不是 DeepSeek 推理。真实账号仍未登录（linked=false）。
- Keystore 未要求用户认证 / 生物识别；回执 SQLite 含草稿正文未额外加密；无导出 / 删除 / 保留期。HTTP 错误（401 / 429 / 超时）路径代码有但本轮只实测非法 JSON 错误回执。

## v0.3.4 · 2026-12-19 · 真实 AI 网关、草稿审核闭环

### Added
- **ModelGateway.java**：OpenAI 兼容 `POST {endpoint}`（Bearer key、model、messages、stream:false）；默认 `https://api.deepseek.com/chat/completions` / `deepseek-chat`；endpoint 仅允许 https 或本机 QA http；配置存 App 私有 SharedPreferences；`aiConfigGet` 不回显 key / 留空 key 沿用原值。
- **Native 异步 AI 调用**：`NativeBridge.aiConfigGet / aiConfigSave / aiDraft`；`aiDraft` 在后台线程请求，完成后 `webView.evaluateJavascript` 回调 `CTOMALL.onAiDraftResult`。
- **H5**：「我的 → 真实 AI 网关」配置 sheet；真实线程「用真实 AI 起草回复」→ loading / error / pending 草稿卡。上下文最近 10 条消息 + 最近 3 条 incoming 文本为 sources；只接受 sources 内 id 的证据；textarea 可改；「拒绝」不发送；「批准并发送」才调 `realBridgeSend`，成功 `trackSent` → ACK 映射，失败入 outbox。
- **QA Mock 模型** `tools/mock-model.mjs`（host-only，不编进 APK）：OpenAI 兼容 envelope，`qa-mock`，按最后 source 返回固定 JSON 草稿 + evidence，明示不是 DeepSeek 推理。

### Verification
- APK `0.3.4 (8)`，9,041,218 bytes，SHA-256 `d577c98ee32cdfe5acc02f11c45893b5fcd48baa2ba81c22859810e07d1114eb`；覆盖安装自 v0.3.3；logcat 无 FATAL。
- 通过 sheet 配置 QA endpoint `http://127.0.0.1:8791/v1/chat/completions`、model `qa-mock`、key `qa-key`；`aiConfigGet` 只返回 hasKey=true。截图 49。
- 生成：mock model 日志 `POST /v1/chat/completions`、`answered with source=m:mock-in-2`；草稿卡有 reply / `m:mock-in-2` 证据原文 / risk / 模型 `qa-mock`。截图 50。
- 批准：mock bridge `/api/send` 成功，outbox delivered attempts=1 bridge_msg_id=mock-out-1-1797695072062 → 约 5s 后 read。截图 51。
- 拒绝：messages 仍 5 条、无新 outbox；notice 显示已拒绝未发送。截图 52。
- 在 textarea 改正文（插入「已人工修改」）→ 批准：mock messages 收到修改后正文；outbox delivered bridge_msg_id=mock-out-2-1797695133056 → 之后 read。截图 53。
- H5 QA 56 条断言通过；总截图 55。

### Boundaries
- **无真实模型 credential**：本轮没调用真实 DeepSeek 或任何真实 LLM；所有 AI 返回来自 `qa-mock`，不代表真实模型质量 / JSON 合规 / 延迟 / token 成本。
- API key 原型为 SharedPreferences 明文（未 Keystore 加密）；不要用生产 key 测试。
- 仍无真实 WhatsApp 登录（linked=false）；真实历史 / 真实 ACK 仍属 v0.4 blocked。无流式 / 重试 / 成本限制 / run receipt；未做 prompt injection 安全审计；非 Compose，仍是旧 whatsapp-rust 基线。

## v0.3.3 · 2026-12-19 · outbox 自动重试、ACK 映射与移除

### Added
- **DomainStore schema v2**：outbox 增 `next_retry_at`、`bridge_msg_id`（v1→v2 用 `ALTER TABLE` 迁移，不清数据）。
- **自动 flush / 退避**：`realOutboxAutoFlush` 仅在 `/api/session` 返回 `linked:true` 时由消息页轮询调用；到期行 attempts+1，失败间隔 15s→30s→60s→120s→300s，attempts≥5 停自动（手动重试仍可）。`markOutboxAttempt` 保存 next_retry_at；`dueOutbox` 只取到期 queued。
- **ACK 映射**：`/api/send` 成功后 `trackSent` / `markOutboxAttempt` 置 `sent`；`saveMessages` 每次取 `/api/messages` 时按 fromMe + 相同 text + ts≥created_at−2s 匹配 → `delivered`，桥 status=read → `read`，并写 `bridge_msg_id`。
- **移除**：`realOutboxCancel` 只删除 queued 行；outbox 卡片有「移除 / 重试」按钮。
- **QA Mock 桥（host only，不入 APK）**：`tools/mock-bridge.mjs`；`/api/session` 返 `linked:true, mock:true`，成功 send 先 delivered、5s 后 read；含 FAIL 的文本返 400；H5 用「QA Mock · 非真实账号」徽标，不冒充真实账号。

### Verification
- APK `0.3.3 (7)`，9,033,026 bytes，SHA-256 `7eacbf70d69ff11c4c9ed1ce7310a799f9d32bf07accaba80bdb0b223536d2df`；覆盖自 v0.3.2；logcat 无 FATAL。
- v1→v2 迁移后旧 `QA outbox test`（queued attempts=1）：mock linked=true 时自动 POST `/api/send` 成功 → DB `state=sent, attempts=2` → 开聊读取消息 → `state=read, bridge_msg_id=mock-out-1-…`。
- 新发 `QA ack flow`：1.2s 时 `delivered attempts=1 bridge_msg_id=mock-out-2-…` → 7.2s 时 `read`。
- `FAIL cancel test`（mock 400）：attempts 1 / next_retry +15s；约 17.6s 后**无手动操作** attempts=2、next 约 +30s；点移除后该 queued 行删除，已 sent/read 记录保留。
- H5 QA 56 条断言通过；截图 44–48；总截图 50。

### Boundaries
- 真实账号仍未扫码登录（linked=false）；本轮发送成功 / delivered / read 全部来自 QA Mock 桥，不是真实 WhatsApp ACK。真实账号验证仍属 v0.4（blocked）。
- 自动 flush 依赖用户打开真实消息页轮询；无系统网络回调 / 后台 Job；真实历史同步 / 真实 ACK 格式尚未验证；不是 Compose；仍是旧 whatsapp-rust 基线。

## v0.3.2 · 2026-12-19 · 修复 APK 双层顶部

### Fixed
- **双层顶部**：Android 原生 shell 的 HTML 根节点加 `native-shell`，隐藏 H5 的模拟状态栏（15:40 / 5G / 电池），只保留真实 Android 系统状态栏；浏览器 H5 / `?preview` 继续显示模拟状态栏。
- 顶部安全区只计一次：`--status-h: env(safe-area-inset-top)`；inbox topbar 留在 `top:0` 并把 `env(safe-area-inset-top)` 加进自身 `padding-top`，其余 tab 的 `.view` 加安全区 padding。修掉了中间尝试里 topbar 下移 90px、banner 被盖住的问题。

### Verification
- APK：`0.3.2 (6)`，9,028,930 bytes，SHA-256 `7757f56f4a919a7984f8e7b9f45891167a38d4ef8245950958411715ba5abd89`；覆盖自 v0.3.1；logcat 无 FATAL。
- Android WebView CDP 实测：`html=native-shell`、`.status display:none`、`env=45`、`topbarTop=0 / bottom=107`、`bannerTop=112`（不重叠）；Me 页 `paddingTop=45px`。
- 截图 [43-apk-v032-single-top.png](screenshots/43-apk-v032-single-top.png)；H5 QA 56 条断言通过；截图总数 45。

### Boundaries

- 用户截图来自 v0.3.0 真机；本修复在 Android 16 模拟器以 WebView CDP + 实拍验证。最终仍需用户在真机装 v0.3.2 确认（顶部不应再有 15:40 模拟状态栏）。
- 未改真实桥、登录、发送或 AI 状态；仍未扫码登录，边界同 v0.3.1。

## v0.3.1 · 2026-12-19 · 本地缓存与持久 outbox

### Added
- **DomainStore（SQLite）**：`android/java/com/ctomall/ai/DomainStore.java`，表 `chats` / `messages` / `outbox`；成功读取 `/api/chats`、`/api/messages` 时写入本机快照。JNI `realBridgeChats` / `realBridgeMessages` 在桥回环请求失败且本地有快照时回退返回 `cached:true, syncedAt`。
- **持久 outbox**：`realOutboxAdd`（相同 jid + text 的 queued 行只保留一条）、`realOutboxList`、`realOutboxRetry`（真实再次 POST `/api/send`，记录 attempts 与 last_error；成功才标 sent）。
- **H5 待发队列 UI**：发送失败自动入队、保留草稿，显示「待发队列 / 未发送 · 本机持久保存」、尝试次数、最后错误与重试按钮；列表显示「待发 N」；桥不可用回退时显示「显示本地缓存 · 同步于 …」。
- 版本 / 文案更新至 v0.3.1；未新增权限、未改签名。

### Verification
- APK：`0.3.1 (5)`，9,028,930 bytes，SHA-256 `f6e63cad94ac8dfa15dd4f33abdea443cc05cab37f5370253e93d498574cd54e`；从 v0.3.0 覆盖安装；logcat 无 FATAL。
- SQLite（adb pull 后用 node:sqlite 检查）：`chats=3`, `messages=4`（`status` 列 2 条 read、2 条空），`outbox`：发送 `QA outbox test` 后 1 行 queued attempts=0；点重试后 attempts=1；强杀重启后仍为同 1 行且 attempts=1。
- 阻断回环 8788（`iptables -A OUTPUT -o lo -p tcp --dport 8788 -j REJECT`）后点刷新，界面显示「桥暂不可用，正在显示本地缓存 · 同步于 12-19 23:15」并仍渲染 4 条消息与待发队列；移除规则后恢复实时。
- 幂等：同样 jid+text 再次发送失败，outbox 行数仍为 1，attempts 仍为 1。
- H5 QA 56 条断言全过、0 console error；截图 38–42；截图总数 44。

### Boundaries
- 仍未扫码登录（`linked=false`）；3 个会话是 `/api/demo/seed` 桥内回放，不是真实 WhatsApp 消息。
- 已实现并验证的是失败发送的持久排队 / 重试 / 去重；**成功发送、ACK 映射、重连自动 flush、真实历史同步仍未验证**。没有真实 AI；不是 Compose；无实体 arm64 手机测试。

## v0.3.0 · 2026-12-19 · 真实桥内消息读路径

### Added
- **真实消息（桥内）**：`我的 → 真实消息（桥内）` 新屏幕（`realinbox`），直读本机 Rust 桥 `/api/chats`、`/api/messages?chat=…`；会话列表 + 线程 + 每 2 秒轮询；显示真实状态、`linked` 徽标、桥时间戳与 `status` 字段。
- **原生 JNI 桥方法**：`CtcomallNative.realBridgeChats()`、`realBridgeMessages(jid)`、`realBridgeSend(jid, text)`；发送走 `BridgeApi.post("/api/send", …)`。
- **真实发送失败路径**：未登录账号时 `/api/send` 返回 `HTTP 400 {"error":"not connected"}`，页面显示该错误并保留草稿，不插入伪造的已发送气泡。
- **H5 QA 边界文案**：屏幕头部 / 正文 / 线程横幅都写明 `linked=false` 时是「桥内回放」，不是 WhatsApp 同步的真实消息。

### Verification
- APK：`0.3.0 (4)`，9,024,834 bytes，SHA-256 `c3b57dac2810a14e61033d275bf3fa1264bf5743b859306f44b7a56e2ddef10e`；从 v0.2.0 覆盖安装；`versionCode=4 versionName=0.3.0`；logcat 无 FATAL。
- 桥 `/api/chats` 在 QA `POST /api/demo/seed` 后返回 3 个会话 / 6 条消息（阿哲 4、妈妈 1、设计组 1）；App 的「真实消息（桥内）」页读到并渲染；`/api/messages?chat=…` 返回四条交替 fromMe 的消息。截图 34–37。
- 在真实桥线程里发送 `QA bridge test` → UI 显示 `发送失败：HTTP 400: {"error":"not connected"}`；未伪造成功。截图 37。
- H5 QA 仍 56 条断言全过、0 console error；截图总数 39。

### Boundaries
- 没有真实扫码登录（`linked=false`）；3 个会话是桥自带 `/api/demo/seed` 的测试种子，不是真实联系人 / 真实 WhatsApp 消息；没有历史同步、真实成功发送、ACK、outbox、Domain Store 或 AI 真调用的验收。
- 本轮未开代理 relay，`/api/session` 为 `idle`；v0.2 的真实二维码需要 relay，见 v0.2 文档。
- 主消息 tab 仍为演示；不是 Compose；真实桥仍是旧 whatsapp-rust 基线；无实体 arm64 手机验证。

## v0.2.0 · 2026-12-19 · 真实 whatsapp-rust 桥接垂直切片

### Added
- **真实桥接进入 APK**：并入既有 `libglassbridge.so`（arm64-v8a 7.93 MB / x86_64 9.66 MB）、JNI `com.glass.chat.WaNative`、`StoreKey`、`BridgeApi`；新增 `com.ctomall.ai.BridgeService`（`dataSync` 前台服务，Keystore 存储密钥，桥回环 `127.0.0.1:8788`）。
- **真实桥接页面**：`我的 → WhatsApp 真实桥接 → 连接真实 WhatsApp`；显示真实桥版本（`glassbridge 0.1.0`）、状态、网络、SQLite 加密存储、真实回环 API 回包；显示 `/api/qr.png` 的**真实配对二维码**并约每 1.6s 刷新（二维码轮换自动换图）；`network_security_config` 只对 loopback 放行明文 HTTP。
- **H5 新入口与状态机**：`livebridge` 屏幕、真实/演示边界文案、banner 改为「真实桥接 v0.2.0 · 扫码 / 状态为真；会话与 AI 仍为演示数据」。
- **QA 网络垫片（仅测试用）**：`tools/whatsapp-relay.mjs`；宿主代理 + adb reverse + iptables DNAT 仅用于让模拟器原生 socket 走代理。

### Verification
- APK：`0.2.0 (3)`，9,020,738 bytes，SHA-256 `b53f8567d1156f1a70346d43fc18b59004a3ae0e54346e38401f245531cec61f`；同一签名覆盖安装自 v0.1.1 (code 2)；日志无 FATAL。
- 真实桥：`WaNative.version()` = `glassbridge 0.1.0 (android x86_64)`；启动后 `/api/session` 从 `status=idle` 到 `status=qr, hasQr=true, storeKind=sqlite, storeMode=encrypted, linked=false`；桥日志 `companion session ready` → `qr received (239 chars)`；App 显示真实二维码（截图 32）。`/api/qr.png` 的 SHA-256 在约 28 秒后变化，App 自动更新。
- H5 QA 仍 56 条断言通过、0 console error；截图总数 34。

### Preview boundaries
- 只打通真实**扫码二维码 / 桥接状态**；没有扫码登录（`linked=false`），因此没有真实 chats/messages、历史同步、发送、ACK、outbox 验证。
- 消息 / 客户 / 通话 / AI 草稿与依据仍是演示数据；没有真实 AI 调用，不是 Compose 原生 UI，也没有实体 arm64 手机测试。
- 本版真实库是旧 whatsapp-rust 基线（自报 glassbridge 0.1.0），**不是** 0.9.x；升库属于后续。

## v0.1.0 · 2026-12-19 · 首个 Android 预览版

### Added
- **Ctomall AI 可交互 H5 原型**：消息首页结论条、会话 AI 草稿卡（稳妥 / 推进 / 简短三版口吻、修改、依据、发送）、AI 审阅台（待审 / 运行条 / 历史回执 / 用量）、客户线索与档案、通话摘要、桥接诊断（模拟断线与恢复）、二维码 / 8 位配对码、搜索、安全提醒折叠（链接移除）。
- **Android 原生外壳（Java Activity + WebView）**：沉浸式全屏、原生返回键交给 H5 状态机、启动自动检查更新、`我的 → 检查更新` 手动入口、设计预览标识（不会把演示误当真实桥接）。
- **GitHub OTA**：`update.json`（versionCode / versionName / size / sha256 / apkUrl / notes）、启动静默检查、更新对话框、进度下载、HTTPS + 重定向校验、SHA-256 校验、`ApkProvider` 交系统安装器、未知来源授权后回到 App 自动继续安装。
- **签名 APK**：`release/CtomallAI-v0.1.0.apk`；RSA 3072，APK Signature Scheme v2 + v3；`com.ctomall.ai`，minSdk 26 / targetSdk 35。
- **产品 / 设计 / 架构文档**：`docs/PRODUCT.md`、`docs/DESIGN.md`、`docs/ARCHITECTURE.md`、`docs/ANDROID.md`、`.workbench/spec.md`。
- **自动验收**：`tools/qa.mjs` 驱动本机 Chrome，真实 DOM 点击，56 条断言全通过；26 张 H5 截图 + 3 张 APK 模拟器截图。

### Preview boundaries
- 本版**未接入 whatsapp-rust**，没有启动 Rust 桥 / 原生库；界面里的「在线 / 42 ms / 消息 / AI 用量」全部是演示数据，并在 App 内明确标注「设计预览」。
- 没有真实 AI 调用；没有真实 WhatsApp 账号登录；WebView 只是设计预览容器，不是最终生产 UI。
- 安装与 OTA 属于真实 Android 行为；需要 Android 8.0+，在线更新需要能访问 github.com。

### Verification
- 浏览器 H5：56 条断言通过，0 console error；390×844 与 375×667 无横向溢出，可见 view / tab 按钮命中区均 ≥44px。
- APK：`aapt2 dump badging` version 0.1.0 (1)，minSdk 26 / targetSdk 35；`apksigner verify` v2/v3 true；模拟器 Android 16 (API 36) 安装、启动、截图、AI tab 切换、返回键回到消息页均成功；点击检查更新读到线上 GitHub manifest 并显示「已是最新版本 v0.1.0」；无 FATAL。
- OTA 端到端已实测（内部验证版 `v0.1.1`，versionCode 2，内容同 v0.1.0）：v0.1.0 设备检查更新 → 「发现新版本 v0.1.1」→ 下载进度 → SHA-256 校验 → 系统安装器「Do you want to update this app?」→ Update → `dumpsys package` 显示 versionCode 2 / 0.1.1 → 重开后 preview banner 显示 v0.1.1。临时 v0.1.1 Release 与 tag 验证后撤下，Latest 仍为 v0.1.0；截图 28/29/30。
- 发布注意：本次测试中刚替换 Release 资产时曾出现一次短暂 HTTP 404，手动重试即恢复；自动检查失败时会静默，不把“检查不到”当成“已是最新”。
- SHA-256：`f907707d0833d3461ff08c0b0652eb19f17487f25c5491b4259d14815ca21b69`（349,274 bytes）。

## 下一步
- v0.4：用专用测试号扫码（`linked=true`）实测历史同步、真实收发与 ACK；补 ACK 映射 / 重连自动 flush；把真实会话接入 AI；升 whatsapp-rust 0.9.x；Compose 原生 UI。

完整发布说明与下载地址见 [docs/ANDROID.md](docs/ANDROID.md) 与 GitHub Release。
