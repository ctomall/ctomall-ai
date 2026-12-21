# Ctomall AI

> **每一条询盘，都接得住。**
>
> Android 原生聊天客户端 **v1.15.1-compose**：**Demo 语音 fixture + 语音播放运行时验收**——纯 Kotlin 生成 1.6s WAV，Demo Maya 会话注入 PTT 消息；proto 在 5554 实测点击后 `正在播放…`/暂停图标、完成后自动恢复 `播放语音 · 2s`、无 FATAL（[QA-WHATSAPP-V1151.md](docs/QA-WHATSAPP-V1151.md)）。保留 v1.15.0 出站文件名、OTA 跨版本实测等全部既有能力。
> 交付物：产品定义 · 可点击高保真 H5 原型 · 桥接 / AI 架构规范 · 真实桥内消息与自动验收。

![Ctomall AI v1.0.0-compose 原生会话首页](screenshots/v100-release-migrated.png)

## Android APK（v1.15.1-compose · Demo 语音播放运行时验收）

**下载**：[CtomallAI-v1.15.1-compose.apk](https://github.com/ctomall/ctomall-ai/releases/download/v1.15.1-compose/CtomallAI-v1.15.1-compose.apk)（本地副本在 `release/CtomallAI-v1.15.1-compose.apk`；GitHub Release `v1.15.1-compose`，latest）
**上一版**：[v1.15.0-compose](https://github.com/ctomall/ctomall-ai/releases/tag/v1.15.0-compose) · [CtomallAI-v1.15.0-compose.apk](https://github.com/ctomall/ctomall-ai/releases/download/v1.15.0-compose/CtomallAI-v1.15.0-compose.apk)
**仓库**：<https://github.com/ctomall/ctomall-ai> · **更新清单（latest）**：<https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json>
**版本**：`1.15.1-compose (87)` · Android 8.0+ · 69,522,042 bytes · SHA-256 `7f2815306701616620070d847c329da337e4a653e911738b4c461c574f22cbb2` · applicationId `com.ctomall.ai` / 同主 App RSA 3072 签名（与 v1.15.0/v1.14.4/v1.14.3/v1.14.2/v1.14.1/v1.14.0/v1.13.1/v1.13.0/v1.12.1/v1.12.0/v1.11.1/v1.11.0/v1.10.0/v1.9.0/v1.8.0/v1.7.1/v1.7.0/v1.6.1/v1.6.0/v1.5.0/v1.4.0/v1.3.2/v1.3.1/v1.3.0/v1.2.2/v1.2.1/v1.2.0/v1.1.3/v1.1.2/v1.1.1/v1.1.0/v1.0.3/v1.0.2/v1.0.1/v1.0.0/v0.8.17 相同）

> **v1.7.0-compose**：①数据模型：`MessageReaction`、`WebMessage.isRevoked/reactions`、`MessageChanged.revoked/reactions`；cache 加密持久化 edited/isRevoked/reactions。②桥：`WhatsAppBridge.revokeMessage/editMessage/sendReaction`；Wupp 解析 serverId/senderJid/fromMe 调 `Whatsbridge.sendReaction/revokeMessage/editMessage`，本地回写+emit（echo 幂等）；消费原生 `MESSAGE_EDIT/MESSAGE_REVOKE/MESSAGE_REACTION`（targetId 映射、chat 解析、摘要/持久化/emit）。③UI：长按菜单 `👍 表情反应/取消 👍`、仅自己 `撤回/编辑`、`删除（仅本地）`；编辑 AlertDialog；气泡显示 `此消息已撤回` 斜体与 reactions 聚合。单测 **27/27**（WebClientStoreTest 新增消息操作链路）。发布后 OTA/真实 QA 群操作/重启持久化结果见 [QA-WHATSAPP-V170.md](docs/QA-WHATSAPP-V170.md)。限制：对方入站 edit/revoke/reaction 未由第二客户端真实触发；删除仅本地；reaction 固定 👍；编辑/撤回无历史版本；QR terminal 待用户真机；环境项如实保留。

> **v1.7.1-compose（code71）**：真实 LoggedOut 401 自动恢复**实测通过**——5554 实测服务端 401 注销只通过 BRIDGE_LOG 上报、未发 CONNECTION_STATE，导致 UI 停旧首页不出 QR。修复后启动日志 `LoggedOut 401 detected; auto-resetting…` → `terminal session … resetting…` → `Disconnected` → `native event QR len=250`；UI 自动切 Link 页并渲染二维码与 `Refresh QR`；重建 `wa_rust.db`/companion config，保留 cache 16539B/server-id 255B。**5554 当前停在 fresh QR 页等待重新扫码**；本版因旧版已切 Link 无更新入口，用 `adb install -r` 同签名安装（v1.7.1 应用内 OTA 未测）。详见 [QA-WHATSAPP-V171.md](docs/QA-WHATSAPP-V171.md)。**v1.7.0 真实消息操作端到端待重配后复测（当前由 27 单测+Demo/UI 逻辑覆盖）。**

> **v1.8.0-compose（code72，最新）**：媒体真实下载/展示 MVP——`WhatsAppBridge.requestMediaDownload`→Wupp `Whatsbridge.requestMediaDownload(chatId,senderJid,serverId,ts)`；消费 `MEDIA_DOWNLOAD_STATUS/MEDIA_DOWNLOADED` 更新 `mediaState/localPath/mediaError` 并加密持久化；气泡显示 `正在下载…/下载失败…点按重试/点按下载媒体`，IMAGE/GIF/STICKER 本地缩略图（≤720px 采样）；长按菜单下载/重试；单测 **29/29**。未实现出站媒体发送/语音播放；真实媒体下载因 5554 未重新扫码未实测；详见 [QA-WHATSAPP-V180.md](docs/QA-WHATSAPP-V180.md)。

> **v1.9.0-compose（code73，最新）**：联系人/新建聊天接桥——`WhatsAppBridge.verifyPhoneNumbers/syncContacts/fetchGroupSummary`；Wupp 调 `verifyNumbersOnWhatsApp/syncContactsAndAvatars/getGroupInfoJson`；`ContactRules` 纯 Kotlin 解析（JVM 单测）；Store contactLookup/contactSyncing；StartChatSheet 手机号输入、查询结果、同步联系人按钮；`ContactRulesTest` 3 项，总 **32/32**。真实号码查询/同步/群资料及 OTA 因 5554 未重新扫码未实测；群资料 UI/新号码建会话未做；详见 [QA-WHATSAPP-V190.md](docs/QA-WHATSAPP-V190.md)。

> **v1.10.0-compose（code74，最新）**：`/ui-motion` 第一期 Reaction Pop（CMT-01 推导，非原版提示词）——`MotionTokens`（scaleFrom .72、spring 500/0.55、180ms ease-out）、`ReactionSummary` 仅 graphicsLayer scale/alpha、`LocalReduceMotion`（animator scale 0→瞬时终态）；`MotionTest` 2 项，总 **34/34**。运行时视觉因 5554 未重配未实测；详见 [QA-WHATSAPP-V1100.md](docs/QA-WHATSAPP-V1100.md)。

> **v1.11.0-compose（code75，最新）**：手机底部导航 `HomeTab Chats/Updates/Settings` + `WaBottomNav`（Bottom Tab Pop：MotionTokens NAV scaleFrom .92、spring 500/0.62、alpha 200ms；LocalReduceMotion）；compact `HomeSurface` 底栏（聊天打开隐藏）；`UpdatesPane`（自动检查提示/手动检查/下载并校验/系统安装器）；`SettingsPane`（版本/桥、同步联系人、自动更新/隐私/关于说明）；宽屏仍 Rail；原 ⋮ RealAccountSheet 保留。单测 34/34；运行时因 5554 未重配未实测；详见 [QA-WHATSAPP-V1110.md](docs/QA-WHATSAPP-V1110.md)。

> **v1.11.1-compose（code76，最新）**：群资料 UI 接桥——Store `groupSummary/loading/error` + `loadGroupSummary/clearGroupSummary`；ChatScreen 群聊 ChatActionStrip 新增 `群资料` chip → GroupInfoSheet（subject/成员数/管理员数/简介/成员 JID 前60位/管理员 badge/错误重试/关闭）；`WebClientStoreTest` 新增群资料测试 → 总 **35/35**。5554 未重配 → 群资料运行时未实测；详见 [QA-WHATSAPP-V1111.md](docs/QA-WHATSAPP-V1111.md)。

> **v1.12.0-compose（code77，最新）**：出站图片——附件“照片”→系统选图→复制 cache→`Store.sendMedia` 乐观本地缩略图气泡→`WhatsAppBridge.sendMedia`→Wupp `Whatsbridge.sendMediaMessage`（messageId、serverId↔localId 映射、加密持久化、MessageChanged Sent；失败 Failed）；`outgoingImageIsOptimisticAndAdvancesOnlyByEvents`→总 **36/36**。真实选图/发送因 5554 未重配未实测；详见 [QA-WHATSAPP-V1120.md](docs/QA-WHATSAPP-V1120.md)。

> **v1.12.1-compose（code78，最新）**：已下载语音本地播放——`isAudioMediaType(PTT/AUDIO)`；ChatScreen 内 MediaPlayer play/stop（同消息再点停止、完成自动释放、DisposableEffect 切聊天释放、失败 Snackbar）；气泡显示 `播放语音[ · Ns]`⇄`正在播放…`（Play/Pause 图标、可访问描述）；总 36/36；真实音频播放因 5554 未重配未实测；详见 [QA-WHATSAPP-V1121.md](docs/QA-WHATSAPP-V1121.md)。

> **v1.13.0-compose（code79，最新）**：/ui-motion 第三期 底部 Tab 内容切换（AnimatedContent fadeIn 220ms + scaleIn 0.985→1，fadeOut 120ms；LocalReduceMotion→tween(0)）；`MotionTest` 参数预算断言→37/37；运行时未实测（5554 未重配）；详见 [QA-WHATSAPP-V1130.md](docs/QA-WHATSAPP-V1130.md)。

> **v1.13.1-compose（code80，最新）**：群成员名称解析——`resolveParticipantNamesJson` 解析（name→savedName→pushName）、`resolveParticipantNames` 接桥、`Store.loadGroupSummary` 富化成员名、GroupInfoSheet 姓名+小号 JID；测试 38/38；运行时因 5554 未重配未实测；详见 [QA-WHATSAPP-V1131.md](docs/QA-WHATSAPP-V1131.md)。

> **v1.14.0-compose（code81，最新）**：文件/文档发送——附件“文件”→GetContent("*/*")→copyPickedFileToCache（pdf/docx/xlsx/zip/txt等扩展名）→Store.sendMedia 按 MIME 归类 DOCUMENT + `📄 文件`→Wupp sendMediaMessage；新单测→39/39。运行时因 5554 未重配未实测；详见 [QA-WHATSAPP-V1140.md](docs/QA-WHATSAPP-V1140.md)。

> **v1.14.1-compose（code82，最新）**：附件草稿 caption 随图片/文件发送并清空；Wupp `onMessage` 自己的原生回显按 `pendingServerToLocal` 去重（ring `SKIP_MESSAGE own_echo`）；新单测→40/40；运行时因 5554 未重配未实测；详见 [QA-WHATSAPP-V1141.md](docs/QA-WHATSAPP-V1141.md)。

> **v1.14.2-compose（code83，最新）**：DemoWhatsAppBridge 群资料（Design Crew 5 成员/2 管理员、姓名+JID）；proto 在 5554 运行时实测群资料 panel 正常、无 FATAL（截图 screenshots/v142-demo-group-info.png）；单测 40/40；真实 Wupp 群资料/成员名仍待重配验证；详见 [QA-WHATSAPP-V1142.md](docs/QA-WHATSAPP-V1142.md)。

> **v1.14.3-compose（code84，最新）**：DemoWhatsAppBridge.sendMedia 接受并异步 Sent→Delivered→Read；proto 运行时实测 Maya Chen 会话 输入 caption→Attach→Photos & videos→系统 Photopicker 选测试 PNG→气泡显示 `Runtime caption sixteen,` + 图片、EditText 清空、ticks content-desc `Read`、无 FATAL（截图 screenshots/v143-demo-outgoing-image.png）。单测 40/40；真实 Wupp/OTA 仍待重配；详见 [QA-WHATSAPP-V1143.md](docs/QA-WHATSAPP-V1143.md)。

> **v1.14.4-compose（code85，最新）**：DemoWhatsAppBridge.verifyPhoneNumbers 返回确定性结果；proto 在 5554 实测 StartChatSheet：手机号 EditText 输入 `15551234567` → 结果 `15551234567 · 在 WhatsApp · Demo on WhatsApp`、无 FATAL（截图 screenshots/v144-demo-phone-query.png）；单测 40/40；真实 Wupp/OTA 仍待重配；详见 [QA-WHATSAPP-V1144.md](docs/QA-WHATSAPP-V1144.md)。

> **v1.15.0-compose（code86，最新）**：出站文件保留原始文件名——OpenableColumns.DISPLAY_NAME→Store.sendMedia(fileName)→MessageBubble DOCUMENT 显示 `📎 runtime-note.txt`；proto 运行时实测 + ticks `Read`、无 FATAL（截图 screenshots/v150-demo-doc-name.png）；单测 40/40；真实 Wupp/OTA 仍待重配；详见 [QA-WHATSAPP-V1150.md](docs/QA-WHATSAPP-V1150.md)。

> **v1.15.1-compose（code87，最新）**：Demo 生成的 1.6s WAV 语音 fixture；proto 运行时实测 Maya 会话点击播放 → 正在播放…/暂停语音 → 完成后自动恢复 `播放语音 · 2s`、无 FATAL；`DemoVoiceNoteTest` → 41/41；真实 Wupp/OTA 仍待重配；详见 [QA-WHATSAPP-V1151.md](docs/QA-WHATSAPP-V1151.md)。

**v1.15.1-compose：Demo 语音播放运行时验收（最新）**

**v1.15.0-compose：出站文件原始文件名 + 运行时验收（上一版）**

**v1.14.4-compose：Demo 号码查询 + 运行时验收（上一版）**

**v1.14.3-compose：Demo 出站媒体事件 + 运行时验收（上一版）**

**v1.14.2-compose：Demo 群资料 + 面板运行时验收（上一版）**

**v1.14.1-compose：附件 caption + 自己回显去重（上一版）**

**v1.14.0-compose：附件发送（文件/文档）（上一版）**

**v1.13.1-compose：群成员名称解析接桥（上一版）**

**v1.13.0-compose：/ui-motion · 底部 Tab 内容切换（上一版）**

**v1.12.1-compose：已下载语音本地播放（上一版）**

**v1.12.0-compose：出站媒体 · 系统选图发送图片（上一版）**

**v1.11.1-compose：群资料 UI 接桥闭环（上一版）**

**v1.11.0-compose：底部导航 聊天/更新/设置（上一版）**

- 详细见 [QA-WHATSAPP-V1110.md](docs/QA-WHATSAPP-V1110.md)。

**v1.10.0-compose：/ui-motion · Reaction Pop（上一版）**

- 详细见 [QA-WHATSAPP-V1100.md](docs/QA-WHATSAPP-V1100.md)。

**v1.9.0-compose：前端↔协议桥第 4 阶段 · 联系人与新建聊天（上一版）**

**v1.8.0-compose：前端↔协议桥第 3 阶段 · 媒体真实下载/展示 MVP（上一版）**

- 详细见 [QA-WHATSAPP-V180.md](docs/QA-WHATSAPP-V180.md)。

**v1.7.1-compose：消息操作 + 原生事件 + LoggedOut 自动 fresh QR（上一版）**

> **v1.7.0-compose（code70，上一版）**：消息操作接桥 + 原生事件——长按菜单 `👍 表情反应/取消 👍`、仅自己 `撤回/编辑`（AlertDialog）、`删除（仅本地）`；Wupp `sendReaction/revokeMessage/editMessage` + 消费 `MESSAGE_EDIT/MESSAGE_REVOKE/MESSAGE_REACTION`、加密持久化；单测 27/27；详见 [QA-WHATSAPP-V170.md](docs/QA-WHATSAPP-V170.md)。

**v1.7.0-compose：前端↔协议桥第 2 阶段 · 消息操作 + 原生事件**

- 详细见 [QA-WHATSAPP-V170.md](docs/QA-WHATSAPP-V170.md)；v1.6.1 见 [QA-WHATSAPP-V161.md](docs/QA-WHATSAPP-V161.md)。

**v1.6.1-compose：会话操作 + 重启持久化修复（上一版）**

**v1.6.1-compose：会话操作 + 重启持久化修复**

- 详细见 [QA-WHATSAPP-V161.md](docs/QA-WHATSAPP-V161.md)；v1.6.0 见 [QA-WHATSAPP-V160.md](docs/QA-WHATSAPP-V160.md)。

**v1.6.0-compose：前端↔协议桥 · 会话操作（上一版）**

**v1.6.0-compose：前端↔协议桥 · 会话操作（置顶/免打扰/归档）**

- 详细见 [QA-WHATSAPP-V160.md](docs/QA-WHATSAPP-V160.md)；v1.5.0 见 [QA-WHATSAPP-V150.md](docs/QA-WHATSAPP-V150.md)。

**v1.5.0-compose：通知直达会话 + 更新面板/横幅（上一版）**

**v1.5.0-compose：通知直达会话 + 更新面板/横幅**

- 详细见 [QA-WHATSAPP-V150.md](docs/QA-WHATSAPP-V150.md)；v1.4.0 见 [QA-WHATSAPP-V140.md](docs/QA-WHATSAPP-V140.md)。

**v1.4.0-compose：不出二维码修复 + 自动检查更新（上一版）**

**v1.4.0-compose：不出二维码修复 + 自动检查更新**

- 详细见 [QA-WHATSAPP-V140.md](docs/QA-WHATSAPP-V140.md)；v1.3.2 见 [QA-WHATSAPP-V132.md](docs/QA-WHATSAPP-V132.md)。

**v1.3.2-compose：冷启动优化维护版（上一版）**

**v1.3.2-compose：冷启动优化维护版**

- 详细见 [QA-WHATSAPP-V132.md](docs/QA-WHATSAPP-V132.md)；v1.3.1 见 [QA-WHATSAPP-V131.md](docs/QA-WHATSAPP-V131.md)。

**v1.3.1-compose：加密迁移修复维护版（上一版）**

**v1.3.1-compose：加密迁移修复维护版（映射回写加密）**

- 详细见 [QA-WHATSAPP-V131.md](docs/QA-WHATSAPP-V131.md)；v1.3.0 见 [QA-WHATSAPP-V130.md](docs/QA-WHATSAPP-V130.md)。

**v1.3.0-compose：最终加固（上一版）**

**v1.3.0-compose：最终加固（加密缓存/映射 + 通知隐私）**

- 详细见 [QA-WHATSAPP-V130.md](docs/QA-WHATSAPP-V130.md)；v1.2.2 见 [QA-WHATSAPP-V122.md](docs/QA-WHATSAPP-V122.md)。

**v1.2.2-compose：媒体占位 MVP + server-verdict 恢复（上一版）**

**v1.2.2-compose：媒体占位 MVP + server-verdict 恢复**

- 详细见 [QA-WHATSAPP-V122.md](docs/QA-WHATSAPP-V122.md)；v1.2.1 见 [QA-WHATSAPP-V121.md](docs/QA-WHATSAPP-V121.md)。

**v1.2.1-compose：后台保活 + 入站/READ 通知（上一版）**

**v1.2.1-compose：后台保活 + 入站/READ 通知**

- 详细见 [QA-WHATSAPP-V121.md](docs/QA-WHATSAPP-V121.md)；v1.2.0 见 [QA-WHATSAPP-V120.md](docs/QA-WHATSAPP-V120.md)。

**v1.2.0-compose：READ-after-restart 闭环 + manifest cache-bust（上一版）**

**v1.2.0-compose：READ-after-restart 闭环 + manifest cache-bust**

- 详细见 [QA-WHATSAPP-V120.md](docs/QA-WHATSAPP-V120.md)；v1.1.3 见 [QA-WHATSAPP-V113.md](docs/QA-WHATSAPP-V113.md)。

**v1.1.3-compose：READ 回执/映射持久化修复（上一版）**

**v1.1.3-compose：READ 回执/映射持久化修复**

- 详细见 [QA-WHATSAPP-V113.md](docs/QA-WHATSAPP-V113.md)；v1.1.2 见 [QA-WHATSAPP-V112.md](docs/QA-WHATSAPP-V112.md)。

**v1.1.2-compose：回执规则/回归测试维护版（上一版）**

**v1.1.2-compose：回执规则/回归测试维护版**

- 详细见 [QA-WHATSAPP-V112.md](docs/QA-WHATSAPP-V112.md)；v1.1.1 见 [QA-WHATSAPP-V111.md](docs/QA-WHATSAPP-V111.md)。

**v1.1.1-compose：READ_SELF 回执语义修复（上一版）**

**v1.1.1-compose：READ_SELF 回执语义修复**

- 详细见 [QA-WHATSAPP-V111.md](docs/QA-WHATSAPP-V111.md)（含真实应用内 OTA：v1.1.0 code56→v1.1.1 code57 已通过、cache 6/44、CONNECTED）；v1.1.0 综合 QA 见 [QA-WHATSAPP-V110.md](docs/QA-WHATSAPP-V110.md)。

**v1.1.0-compose：最终收尾版（上一版）**

**v1.1.0-compose：最终收尾版**

- 综合 QA/累计版本验收/限制见 [QA-WHATSAPP-V110.md](docs/QA-WHATSAPP-V110.md)（含真实应用内 OTA：v1.0.3 code55→v1.1.0 code56 已通过，6会话/44消息保留+CONNECTED）；v1.0.3 见 [QA-WHATSAPP-V103.md](docs/QA-WHATSAPP-V103.md)。

**v1.0.3-compose：无障碍/性能基线/arm64 等效验证（上一版）**

**v1.0.3-compose：无障碍/性能基线/arm64 等效验证**

- 详细见 [QA-WHATSAPP-V103.md](docs/QA-WHATSAPP-V103.md)；v1.0.2 见 [QA-WHATSAPP-V102.md](docs/QA-WHATSAPP-V102.md)。

**v1.0.2-compose：真实模式 UI 清理 + 内置更新入口（上一版）**

- 真实模式 More options/我 → RealAccountSheet（无 Demo controls）；检查更新读取 GitHub latest，可用时下载/SHA校验/FileProvider 安装器；mock manifest 已验证 Available→下载→校验→安装器；新增 bridge_events_ring.log。

**v1.0.2-compose：真实模式 UI 清理 + 内置更新入口**

- 详细见 [QA-WHATSAPP-V102.md](docs/QA-WHATSAPP-V102.md)；v1.0.1 自动迁移见 [QA-WHATSAPP-V101.md](docs/QA-WHATSAPP-V101.md)。

**v1.0.1-compose：旧聊天历史自动迁移（上一版）**

- APK 内嵌旧 `libglassbridge.so`+`LegacyExportService`（独立 `:legacyexport` 进程），首次升级无 seed/cache 时用旧 Keystore/旧桥本机 API 自动导出 `ctomall_seed_v1.json` 后杀 helper；主 MIT 桥异步 watcher 发现 seed 后自动合并进 UI（不阻塞首启）。5554 实测自动导出 `chats=6 messages=43`、发送 Delivered、重启保留/重连。自动导出只适用于从旧 app 直接升级；导出含旧 QA seed 会话。

**v1.0.1-compose：旧聊天历史自动迁移**

- 详细改动/日志/限制见 [QA-WHATSAPP-V101.md](docs/QA-WHATSAPP-V101.md)；v1.0.0 记录保留在 [QA-WHATSAPP-V100.md](docs/QA-WHATSAPP-V100.md)。

**v1.0.0-compose：新原生 WA Web 界面 + 真实 MIT whatsbridge 桥**

- v1.0.0 = 并行 `waweb` 原生 Compose 界面（`com.ctomall.waweb` 原型）接入真实 MIT whatsbridge；release 采用 `com.ctomall.ai` code52/`1.0.0-compose`、Ctomall AI 品牌、x86_64+arm64 双 ABI、与 v0.8.17 相同 release 签名。
- 真实桥：`CONNECTION_STATE/QR/CHAT_META_UPDATE/HISTORY_SYNC_BATCH/MESSAGE_UPSERT/RECEIPT` → `BridgeEvent`；发送 clientId↔serverId；SENDER/DELIVERED/READ 推进；`ctomall_cache_v1.json` 持久化；旧 `wa_mobile.db`+`phone_id` 自动迁移；fresh install 自动创建 companion config 并生成真实 QR。
- 验证：`WebClientStoreTest` 5/5；最终 release fresh QR 截图 `screenshots/v100-release-final-qr.png`；release 迁移首页 `screenshots/v100-release-migrated.png`；真实测试群 Delivered 双勾 `screenshots/waweb-group-test-sent-round35.png`；重启持久化 `screenshots/waweb-persisted-round33.png`。

**v0.8.17-compose：UI Motion NAV-03 · 再点回顶 / 回到顶部圆钮**

- **功能**：首页滚动离开顶部后，Dock 右上方出现黑色 ↑ “回到顶部”圆钮（40dp，end 18dp/bottom 104dp）；点圆钮或再次点击 Dock 当前“聊天”tab 时调用 `animateScrollToItem(0)` 回顶，回顶后按钮消失；`animator_duration_scale=0` 时 `scrollToItem(0)` 瞬时回顶。
- **动机**：解决真实账号中已观察到的问题——新入站把会话插到顶部，LazyColumn 保持滚动锚点使顶部会话暂时藏在视口上方，只能手动滑回顶部。此为 `ui-motion` NAV-03“再点回顶”（库外推导，非原视频提示词），新增单动效。
- **验证**：长列表 mock 专项：初始无按钮→下滚出现→点圆钮回顶且消失；滚动后 Dock 恢复标签，再点“聊天”回顶；`animator=0` 瞬时回顶；录屏 `docs/motion/696-scroll-to-top-demo.mp4`、截图 760–762。常规 QA 在隔离 **5560** 上 36/36 无 FATAL（770–788）；不再使用 5558（并行任务 `com.ctomall.waweb` 干扰，非候选崩溃）。**发布后 OTA 实测通过**：官方 v0.8.16 code50 → latest v0.8.17 code51 → 系统安装器 → 已是新版（790–793）。**发布后追加矩阵**：独立 `glassx-smoke`/5564 上 font_scale 1.3、animator=0、系统深色各 **36/36**（[QA-A11Y-MATRIX-V0817.md](docs/QA-A11Y-MATRIX-V0817.md)）。
详情：[docs/QA-WHATSAPP-IOS-V0817.md](docs/QA-WHATSAPP-IOS-V0817.md)

### v0.8.16-compose（上一版）· 滚动性能修复

**v0.8.16-compose：滚动性能修复**

- **发现的回退**：v0.8.15 全屏径向光晕/渐变背景 + 滚动时仍在的 Dock 10dp/AI 8dp 阴影，使 5558 长列表滚动暖机 Jank 84.21%、FPS 16.8、p95 101ms（v0.8.5 历史 34.63%/27.0/57ms）。见 `docs/perf/v0815-warm/` 与 `v0816-A/B/C/D/`。
- **修复**：首页背景改回纯色 `IosBackground`（移除全屏渐变绘制）；搜索/筛选背景不透明；滚动中 Dock 用实色 `#FCFCFA`、去掉阴影，AI 按钮实色 `#F7A84A` + elevation 0，停止 400ms 恢复渐变/阴影；Dock 落槽 `graphicsLayer` 仅在动画进行时创建。
- **结果**：最终 v0.8.16 暖机 **Jank 52.05%、FPS 22.4、p95 73ms**（比 v0.8.15 暖机 84.21%/16.8/101ms；仍低于 v0.8.5 27fps，不宣称达标）。启动 skip 69–119，无 ANR。
- **验证**：5558 `qa-whatsapp-ios-v0816.ps1 -Fresh` → **36/36**，无 FATAL（截图 730–748）；未重跑三组矩阵/TalkBack；**发布后 OTA 实测通过**：官方 v0.8.15 code49 → latest v0.8.16 code50 → 系统安装器 → 已是新版（750–753）。
- **取舍**：首页失去 v0.8.13 的渐变光晕（换回性能）；AI 搜索胶囊/黑白筛选/圆角提示卡/渐变 Dock/线程页渐变视觉/Dock 落槽动效保留。
详情：[docs/QA-WHATSAPP-IOS-V0816.md](docs/QA-WHATSAPP-IOS-V0816.md)

### v0.8.15-compose（上一版）· 线程页视觉 + Dock 落槽回弹动效

**v0.8.15-compose：线程页视觉 + Dock 落槽回弹动效**

- **线程页视觉（v0.8.14）**：暖米色聊天底加柔和纵向渐变 + 右上冷绿/左下暖色径向光晕；涂鸦纹理降到约 72%；消息气泡加 0.7dp 细描边 + 极轻纵向高光/底部微暗渐变；待发送气泡同步细描边；不加阴影/模糊。
- **Dock 动效（v0.8.15，`ui-motion` NAV-03 弹球落槽·库外推导）**：仅 Dock 新选中项的 25dp 图标，从 86% 大小、下移 5dp，用 `damping=0.48 / stiffness=560` spring 弹入落位并轻微过冲后停稳；标签/布局/点击区不动；只动 transform（scale/translationY）；参数集中在 `IosDockMotionSpec`；`animator_duration_scale=0` 时静止。保留原按压缩放。
- **验证**：v0.8.14 静态视觉 QA 36/36（670–688，截图已存）；v0.8.15 `qa-whatsapp-ios-v0815.ps1 -Fresh` → **36/36**，无 FATAL（700–718）；动效录屏 `docs/motion/690-dock-settle-demo.mp4` / `695-…slow3x.mp4`，中途帧 48×49 下移 1px → 落定 50×50；`animator=0` 切 tab 正常。按用户要求只跑一次常规 QA，不重复三组矩阵；**发布后 OTA 实测通过**：官方 v0.8.13 code47 → latest v0.8.15 code49 → 系统安装器 → 已是新版（720–723）。
详情：[docs/QA-WHATSAPP-IOS-V0815.md](docs/QA-WHATSAPP-IOS-V0815.md)

### v0.8.13-compose（上一版）· 首页整体视觉改版

**v0.8.13-compose：首页整体视觉改版**

- **视觉**：首页柔和竖向渐变 + 右上冷绿/左侧暖色光晕；“聊天”23sp Bold；白玻璃圆角搜索框 + 绿色 `✨ AI` 胶囊（大字体不挤压）；选中筛选黑白胶囊；圆角 18dp 琥珀提示卡（闪光图标+胶囊按钮）；Dock 收窄到 84%、图标 25dp、白→浅雾渐变与 10dp 软阴影；中央 AI 按钮橙色渐变；线程页提示条同步。
- **保留**：Dock 五栏与 AI 入口、浅色 chrome 顶栏/输入栏、真实账号名称防污染（`ctomall-well`）、未读/seed 语义。
- **验证**：5558 `qa-whatsapp-ios-v0813.ps1 -Fresh` → **36/36**，无 FATAL（截图 630–648）；设计预览冒烟通过；font_scale 1.3 预览 `screenshots/623-apk-v0813-design-preview-font13.png` 无溢出。按用户要求本次不跑三组矩阵/性能，只做一次集中常规 QA；**发布后 OTA 实测通过**：官方 v0.8.12 code46 → latest v0.8.13 code47 → 系统安装器 → 已是新版（650–653）。
详情：[docs/QA-WHATSAPP-IOS-V0813.md](docs/QA-WHATSAPP-IOS-V0813.md)

### v0.8.12-compose（上一版）· 真实账号重连后多会话同名污染修复

**v0.8.12-compose：真实账号重连后多会话同名污染修复**

- **真实账号发现**：5554 模拟器进程保留 AVD 数据冷重启后恢复 linked/open（net=tcp ok），但 `/api/chats` 把 3 个非电话会话（2 个 `@lid` + 新 `@g.us`）都返回 `Ctomall`，此前恢复的 `ctomall-well` 被覆盖；只读 WAL 里 `ctomall-well` 仍出现 5 次。
- **修复**：`ChatNameMemory.apply` 统计非 `@s.whatsapp.net` JID 的重复 wire name；同名 >1 时视为桥接歧义——已记住不同有效名则保留（不再覆盖），否则从只读 WAL 最早存活记录恢复不同名称（`ctomall-well`）；唯一直名照常更新，电话簿联系人不受启发式影响。未写原生 DB、未发送消息、未改桥。
- **验证**：5554 保留数据安装 v0.8.12 → linked/open、net=tcp ok；首页正确区分 `ctomall-well` 与两个 `Ctomall`，`compose_chat_names.xml` 已写回 `ctomall-well`；force-stop 重启后 14s 重新 linked/open，名称仍保持恢复状态（期间真实新入站 1 条，本轮未发送）。5558 `qa-whatsapp-ios-v0812.ps1 -Fresh` → **36/36**，无 FATAL（截图 590–608）；**追加矩阵** font_scale 1.3 / animator=0 / 系统深色各 **36/36**（`docs/a11y-eval/{font13,anim0,dark}-v0812/`，详见 [QA-A11Y-MATRIX-V0812.md](docs/QA-A11Y-MATRIX-V0812.md)）。**发布后 OTA 实测通过**：官方 v0.8.11 code45 → latest v0.8.12 code46 → 系统安装器 → 已是新版（610–613）。
详情：[docs/QA-WHATSAPP-IOS-V0812.md](docs/QA-WHATSAPP-IOS-V0812.md)

### v0.8.11-compose（上一版）· 底部 Dock 按参考图重设计

**v0.8.11-compose：底部 Dock 按参考图重设计**

- **新 Dock**：固定浅色（不透明暖白 `#FCFCFA`）大圆角浮动胶囊，8dp 软阴影+细白描边；5 个等距栏位，图标在上、文字在下：`聊天`（保留未读角标）、`通话`、**中央橙色圆形 `AI 助手`**（56dp、上浮 13dp、白色星芒、点击打开既有 AI 审阅页）、`联系人`、`我`。选中项黑色/加粗，其余中灰；保留 Role.Tab/selected、触感与按压缩放，减弱动效 snap。
- **入口变化**：Dock 不再有“更新”；`更新/状态` 仍从首页“我的状态”进入（在该页 Dock 仍高亮“聊天”），设置中“更新、缓存与诊断”不变。
- **验证**：5558 `qa-whatsapp-ios-v0811.ps1 -Fresh` → **36/36**，无 FATAL（截图 560–578；新增“Dock 中央 AI 助手打开 AI 审阅”）；**发布后 OTA 实测通过**：官方 v0.8.10 code44 → latest v0.8.11 code45 → 系统安装器 → 已是新版（580–583）。首页新 Dock 截图 [screenshots/560-apk-v0811-ios-inbox.png](screenshots/560-apk-v0811-ios-inbox.png)。测试为稳定等待线程异步加载，在原文断言前 `Wait-Text`，不是功能变更。
- **5554 说明**：v0.8.11 安装后 Android system_server 多次重启、重启后网络 `Active default network: none`，bridge 仍 `linked=true/status=idle`；未清数据、未发新消息。Dock 最终视觉验收以 5558 QA 截图 560/577 为准；5554 网络恢复另行继续。
详情：[docs/QA-WHATSAPP-IOS-V0811.md](docs/QA-WHATSAPP-IOS-V0811.md)

### v0.8.10-compose（上一版）· 修复深色模式顶栏/输入栏变黑

**v0.8.10-compose：修复深色模式顶栏/输入栏变黑**

- **问题**：系统深色模式下，线程顶栏与输入栏使用深色 Haze 色板（tints/fallback 接近纯黑）；亮色下正常。
- **修复**：线程顶栏（返回、主信息、通话胶囊）与输入栏局部切到 `IosLightPalette`，并将 `iosGlass(..., blurEnabled = false)`——固定浅色实底 fallback + sheen/edge（浅色 frosted chrome），不再受深色 Haze 影响；消息区/键盘仍跟随系统暗色。顶栏内容（38dp 头像、名称、时区/UTC、国家/时间）与编辑态占位/麦克风/发送箭头/键盘滚底保持 v0.8.9。
- **验证**：5558 亮色 `qa-whatsapp-ios-v0810.ps1 -Fresh` → **35/35**（530–547）；系统深色重跑 → **35/35**（`docs/a11y-eval/dark-v0810/`，深色截图 534 顶栏/输入栏浅色、536 编辑态无白块）；**发布后 OTA 实测通过**：官方 v0.8.9 code43 → latest v0.8.10 code44 → 系统安装器 → 已是新版（550–553）。5554 深色模式实测顶栏/输入栏为浅色玻璃、消息区深色；已恢复亮色、未发新消息、linked/open。原生发送阻塞仍在，v1.0.0 继续暂缓。
详情：[docs/QA-WHATSAPP-IOS-V0810.md](docs/QA-WHATSAPP-IOS-V0810.md)

### v0.8.9-compose（上一版）· 线程顶栏重设计

**v0.8.9-compose：线程顶栏重设计**

- **顶栏布局**：返回胶囊 + 主玻璃胶囊（38dp 头像、16sp 联系人名称、第二行 `IANA 时区 · UTC 偏移`、右侧国家中文名 + `HH:mm`）+ 视频/语音胶囊。当前真实测试会话显示 `CT` 头像、`ctomall-well`、`Asia/Shanghai · UTC+8`、`中国 / 20:40`（每 30 秒刷新）。
- **时区解析**：`ContactLocales` 解析号码：`@s.whatsapp.net` 直接取本地数字；`@lid` 只读查询本应用 `wa_mobile.db.lid_pn_mapping`。按最长国家呼叫码匹配内置 70+ 国家/默认时区（+86→中国/Asia/Shanghai；另有港/台/澳/日韩/东南亚/欧美/中东/非洲/拉美等）。多时区大国仅默认时区；未收录/群组/seed/mock 不显示时间，保留原状态副标题（QA seed 仍标 QA seed）。只读本机文件、不联网、不改原生 DB。
- **验证**：5558 `qa-whatsapp-ios-v089.ps1 -Fresh` → **35/35**，无 FATAL（490–507）；**发布后 OTA 实测通过**：官方 v0.8.8 code42 → latest v0.8.9 code43 → 系统安装器 → 已是新版（510–513）。5554 保留数据安装 v0.8.9（未发新消息），真实会话顶栏显示头像+名称+`Asia/Shanghai · UTC+8`+`中国 20:40`；裁切证据 [screenshots/508-apk-v089-thread-header.png](screenshots/508-apk-v089-thread-header.png)。原生发送阻塞仍在，v1.0.0 继续暂缓。
详情：[docs/QA-WHATSAPP-IOS-V089.md](docs/QA-WHATSAPP-IOS-V089.md)

### v0.8.8-compose（上一版）· 修复用户截图标记的问题

**v0.8.8-compose：修复用户截图标记的问题**

- **真实联系人名称**：新增 `ChatNameMemory` 持久记忆可信名称；桥返回空名时先查记忆，再只读扫描本应用 `glass.db-wal` 的 SQLite record 历史页，优先取最早有效名（本机恢复 `ctomall-well`，不采用后续被原生污染的其他会话名）。`@lid` 空名不再回退成 `+lid数字`（显示“未命名会话”）；只读私有文件，不写原生 DB、不发消息。5554 首页/线程顶栏实测恢复 `ctomall-well`；限制：WAL 被完全 checkpoint 且无旧记忆时无法凭空恢复。
- **编辑态输入栏**：`iosGlass(..., blurEnabled = !showEditor)`，编辑态走实色 fallback+sheen/edge（不再有 Haze 白色矩形），非编辑态仍 Haze；编辑态空草稿显示占位“输入消息”+麦克风，输入后变发送箭头；线程滚动监听 `composerEditing` 与 `WindowInsets.ime.getBottom()`，键盘展开后自动滚到最新消息（截图 466、5554 实测）。
- **验证**：5558 `qa-whatsapp-ios-v088.ps1 -Fresh` → **35/35**，无 FATAL（460–477）；**发布后 OTA 实测通过**：官方 v0.8.7 code41 → latest v0.8.8 code42 → 系统安装器 → 已是新版（480–483）。5554 保留数据安装 v0.8.8（未发送新消息），首页/线程顶栏 `ctomall-well`，输入栏无白块、键盘弹出后最后一条消息完整可见。native `glassbridge 0.2.0` 发送阻塞仍在，v1.0.0 继续暂缓。
详情：[docs/QA-WHATSAPP-IOS-V088.md](docs/QA-WHATSAPP-IOS-V088.md)

### v0.8.7-compose（上一版）· 发送未确认状态（ok ≠ 已送达）

- **20 秒未回写 → 未确认**：`OutboxStore.expireUnconfirmed` 每 2 秒随 `/api/messages` 轮询检查；`/api/send` 返回 ok 后 20 秒没有匹配的 fromMe 回写/ACK，本地气泡从 `sent` 降为 `unconfirmed`，UI 显示 **“未确认送达 · 点击查看或移除”**；点开可看说明、**再试一次 / 移除 / 关闭**。仍不会显示已送达/已读；若稍后回写到达，`reconcile` 仍把 `unconfirmed` 升级为 delivered/read。
- **outbox 细节**：重试/重新交给桥会重置 `createdAt`，避免旧消息刚重试就被判超时；queued 的失败路径、“立即重试/移除”与原 15–300 秒退避不变；直接原生 HTTP 探测不会写本地 outbox。
- **验证**：5558 `qa-whatsapp-ios-v087.ps1 -Fresh` → **35/35**，无 FATAL（截图 430–447）；**发布后 OTA 实测通过**：官方 v0.8.6 code40 → latest v0.8.7 code41 → 系统安装器 → 已是新版（450–453）。5554 上保留数据安装 v0.8.7 code41，**没有发新消息**，旧 `sent` 项自动变为 “未确认送达” 并可打开“发送未确认”说明对话框。原生发送阻塞仍在（v1.0.0 暂缓）。
详情：[docs/QA-WHATSAPP-IOS-V087.md](docs/QA-WHATSAPP-IOS-V087.md) · 原生取证：[docs/BRIDGE-SEND-INVESTIGATION-2026-12-20.md](docs/BRIDGE-SEND-INVESTIGATION-2026-12-20.md)

### v0.8.6-compose（上一版）· 真实账号回归修复：空名称可读回退

**v0.8.6-compose：真实账号回归修复**

- **空名称修复**：新增 `iosReadableChatName(rawName, jid)`；name 为 `null`/空白/字面量 `"null"` 时：纯数字 JID → `+号码`，群 → `未命名群聊`，否则本地部分或 `未命名会话`。`BridgeApi.parseChat` 与 `PreviewCache.loadChats` 共用；`lastText:null` 按空串处理。仅改命名解析与版本号，性能/滚动/OTA/语义/布局未动。
- **真实账号验证（授权）**：5554 上 v0.5.0 code29 → v0.8.5 → 候选 → v0.8.6 均保留数据；每次 14–18 秒重新 linked/open，5 个会话/真实测试会话 9 条历史完整；旧版 UI 显示 “null” → v0.8.6 UI 显示 `+61…`、`literal null` 计数 0。5554 仍含 3 个既有 QA seed 假会话，另有 2 个真实 `@lid` 会话。
- **v1.0.0 阻塞**：真实 UI 发送与直接 `/api/send`（`@lid` 目标）、自发送均只得到 `ok`，`/api/messages` 数分钟不回写、无 ACK；outbox 状态 `sent`，UI 仅显示“已交给桥”。不把 `ok` 当作已发送；v1.0.0 暂缓，v0.8.6 作为小补丁 latest。
- **验证**：`qa-whatsapp-ios-v086.ps1 -Fresh` → **35/35**，无 FATAL（截图 400–417）；**发布后 OTA 实测通过**：官方 v0.8.5 code39 → latest v0.8.6 code40 → 系统安装器 → 已是新版（420–423）。未重跑性能/大字体/减弱动效/暗色专项（仅命名解析改动，v0.8.5 证据仍有效）。
详情：[docs/QA-WHATSAPP-IOS-V086.md](docs/QA-WHATSAPP-IOS-V086.md) · 真实账号记录：[docs/REAL-ACCOUNT-REGRESSION-2026-12-20.md](docs/REAL-ACCOUNT-REGRESSION-2026-12-20.md) · 就绪清单：[docs/V1.0.0-READINESS.md](docs/V1.0.0-READINESS.md)

### v0.8.5-compose（上一版）· 第三轮性能优化：滚动无 HazeEffect 快路径

**v0.8.5-compose：滚动快路径（无 HazeEffect 节点、无阴影）**

- **快路径**：`iosGlass` 在 `blurEnabled=false`（首页滚动中）时不再创建 `hazeEffect` 节点，也不画 `shadow(2.dp)`；只画 `clip + background(fallbackTint) + sheen + edge`。非滚动/其它页面仍用原 Haze16 + shadow；v0.8.4 的 `collectLatest` 400ms 去抖与移除 `hazeSource(tabHaze)` 保持不变，停止滚动 400ms 后恢复完整 Haze。
- **实测（5558 SwiftShader 三轮 expG/G2/final）**：长列表 Janky **34.63–36.62%**（v0.8.4 41.62–47.75%，v0.8.1 基线 59.41–60.62%）；FPS **27.0–27.2**（v0.8.4 23.4–25.5）；p50 38–40ms、p90 53ms、p95 53–61ms、p99 65–69ms。Jank≤40% 达成；FPS≥28 差约 1 FPS；仍未达 60fps。
- **启动（预热后两轮）**：fresh skip **82–84**、warm **79–88**；fresh/warm maxDavey **1439–1650 / ≤1671ms**；warm TotalTime 1459–1543ms。仍未达 skip≤60（冷机 expG 的首轮启动不计入）。
- **验证**：`qa-whatsapp-ios-v085.ps1 -Fresh` → **35/35**，无 FATAL（截图 370–387）；0 新 App ANR。**OTA 实测通过**：官方 v0.8.4 → v0.8.5 → 系统安装器 → code39（390–393）。滚动暂停/恢复截图 `docs/perf/v085-final-scroll-paused.png` / `v085-final-scroll-settled.png`。详见 [V0.8.5-PERF-SCROLL-FASTPATH.md](docs/V0.8.5-PERF-SCROLL-FASTPATH.md)。
- **边界**：只对首页长列表；滚动中底栏不实时模糊是性能取舍；线程列表/font13/anim0/TalkBack 专项未重跑；真机 GPU/耗电待测；Haze2 仍撤回。
详情：[docs/V0.8.5-PERF-SCROLL-FASTPATH.md](docs/V0.8.5-PERF-SCROLL-FASTPATH.md) · QA：[docs/QA-WHATSAPP-IOS-V085.md](docs/QA-WHATSAPP-IOS-V085.md)

### v0.8.4-compose（上一版）· 第二轮性能优化：滚动感知 Haze 暂停

- **性能策略**：首页聊天列表 `isScrollInProgress` → 立即暂停底栏 Haze 模糊、移除 `hazeSource(tabHaze)`；底栏显示 Haze fallbackTint（约 90% 不透明的浅灰）+ 原 sheen/edge；停止滚动 **400ms** 后恢复实时模糊与高光。`collectLatest` 去抖避免滑动手势间隙反复重建；离开首页/切换 tab 重置状态。默认 `iosGlass(..., blurEnabled = true)`，线程/其它页面不受影响。
- **实测（5558 SwiftShader 三轮）**：长列表 Janky **41.62–47.75%**（v0.8.3 为 52.05–57.23%，v0.8.1 基线 59.41–60.62%）；FPS **23.4–25.5**（v0.8.3 21.8–23.0）；p50 44–46ms、p90 61ms、p95 65ms、p99 125–150ms。已接近 no-blur 下限（40.32%/24 FPS）；仍未达到 60fps。启动与 v0.8.3 大致同档，未宣称本轮改善启动。
- **验证**：`qa-whatsapp-ios-v084.ps1 -Fresh` → **35/35**，无 FATAL（截图 340–357）；新 ANR 0。**OTA 实测通过**：官方 v0.8.3 → v0.8.4 → 系统安装器 → code38（360–363）。滚动暂停/恢复截图见 `docs/perf/v084-expF3-scroll-paused.png`、`v084-expF3-settled.png`。实验数据 `docs/perf/v084-*`，详见 [V0.8.4-PERF-SCROLL.md](docs/V0.8.4-PERF-SCROLL.md)。
- **边界**：只在首页长列表实现；滚动中不实时模糊是刻意 UX 取舍（若不可接受可回退 v0.8.3）；线程列表、font13/anim0/TalkBack 专项未重跑；真机硬件 GPU/耗电待测；Haze2 仍撤回。
详情：[docs/V0.8.4-PERF-SCROLL.md](docs/V0.8.4-PERF-SCROLL.md) · QA：[docs/QA-WHATSAPP-IOS-V084.md](docs/QA-WHATSAPP-IOS-V084.md)

### v0.8.3-compose（上一版）· 第一轮性能优化（启动 + Haze 成本收敛）

- **Haze 成本**：两套色板 `blurRadius 24dp→16dp`、`noiseFactor 0.035→0`；`hazeEffect { expandLayerBounds = false }`。保留 Haze 1.7.3 真实模糊与 sheen/edge；拒绝 `inputScale=0.75`（更慢）、blur12（无额外改善）、关闭模糊（只作下限分析）。
- **native 加载去主线程**：两个 UI shell 自动启动前用 `withContext(Dispatchers.IO)` 初始化 `WaNative`；`BridgeService` 的 `StoreKey.hex` 与 `WaNative.start` 保持在 `ctomall-bridge-start` 后台线程（setKey→start）；日志确认 `.so` 在工作线程加载。
- **实测（5558 SwiftShader，多轮）**：启动 fresh skip **82–89** / warm **78–102**（基线 108–114 / 109–136），fresh/warm max Davey **≤1611/≤1785ms**（基线 1990/≤2322ms），warm TotalTime 1.45–1.55s（基线 1.59–1.81s）；长列表 Janky **52–57%**（基线 59–61%）、FPS 21.8–23.0、p50 48–53ms、p99 133–200ms（波动）。**启动改善明确，长列表仅温和改善，仍不流畅**。
- **验证**：最终 APK 上 `qa-whatsapp-ios-v083.ps1 -Fresh` → **35/35**，无 FATAL（截图 310–327）；无新 ANR。**OTA 实测通过**：官方 v0.8.2 → v0.8.3 → 系统安装器 → code37（330–333）。逐项实验（A–E、no-blur 下限、被拒绝方案）与原始数据见 [V0.8.3-PERF-OPTIMIZATION.md](docs/V0.8.3-PERF-OPTIMIZATION.md) / `docs/perf/v083-*`。
- **边界**：SwiftShader AVD 数据不能外推真机；本版未含 Haze2；未重跑 font13/减弱动效/TalkBack 三组专项（逻辑未改，证据在 v0.8.2）；长列表优化继续。
详情：[docs/V0.8.3-PERF-OPTIMIZATION.md](docs/V0.8.3-PERF-OPTIMIZATION.md) · QA：[docs/QA-WHATSAPP-IOS-V083.md](docs/QA-WHATSAPP-IOS-V083.md)

### v0.8.2-compose（上一版）· 大字体布局 + TalkBack 语义 + 减弱动效

- **大字体**：线程顶栏外框由固定 44/46dp 改为 `heightIn(min=…)` + 内边距，`font_scale=1.3` 下「阿哲 / QA seed · 非真实消息」不再被裁切；底栏未读角标与行未读徽标改为最小高度、显式行高、单行不换行，角标数字保持可见。
- **TalkBack**：底栏 5 个 tab 增加 `Role.Tab` + `selected`；未读角标读出「N 条未读」；会话行 `Role.Button`，头像文本从语义树移除避免重复读「阿」；筛选 chip 提供 `checked` 选中状态；补全图标按钮描述（更多/新聊天/搜索/筛选/返回/视频/语音/输入/发送等）与动作表/设置行按钮角色。
- **减弱动效**：应用读取系统 `Settings.Global.ANIMATOR_DURATION_SCALE`（ON_RESUME 刷新，夹在 0–1）；为 0 时页面转场用 `EnterTransition.None / ExitTransition.None`，底栏按压 spring 与输入栏 `animateContentSize` 用 `snap()`；0<scale<1 时转场时长按比例缩短。触感反馈保持系统开关控制。
- **验证**：`qa-whatsapp-ios-v082.ps1 -Fresh` **正常字体 35/35**（截图 280–297）；**font_scale 1.3 全套 35/35**（`docs/a11y-eval/font13/280…297`）；**animator_duration_scale=0 全套 35/35**（`docs/a11y-eval/reduced-motion/280…297`）；TalkBack 16.0.0 服务绑定且焦点框可见，UI 树含选中/未读语义。**OTA 实测通过**：官方 v0.8.1 → v0.8.2 → 系统安装器 → code36（300–303）。详见 [QA 文档](docs/QA-WHATSAPP-IOS-V082.md)。
- **边界**：只验了 1080×2400 / 420dpi / font_scale 1.3，不是 1.5/2.0 或平板；TalkBack 未做逐句语音听写；减弱动效通过代码路径+全量 UI QA 验证，未做逐帧录屏；Haze2 仍因启动性能撤回，不在本版。
详情：[docs/V0.8.2-A11Y-MOTION.md](docs/V0.8.2-A11Y-MOTION.md) · QA：[docs/QA-WHATSAPP-IOS-V082.md](docs/QA-WHATSAPP-IOS-V082.md)

> **v0.9.0 Haze2 Glass 候选已撤回（2026-12-20）**：在 SwiftShader AVD 上每次冷启动 `Skipped 350–372 frames`（约 5.8s）并出现 ANR，未过性能门槛；当时恢复 v0.8.1，当前 latest 为 v0.8.17，Haze2 原型仍在分支 `glass2-eval`。详见 [docs/V0.9.0-HAZE2-ROLLBACK.md](docs/V0.9.0-HAZE2-ROLLBACK.md)。

**性能基线（v0.8.1，2026-12-20）**：5558 SwiftShader AVD 两轮实测，启动 `TotalTime` 1.6–1.8s 但仍有 108–136 skipped frames / 0 ANR；长列表 12 swipes ≈20.8–22.6 FPS、59–61% Janky、p95 73–77ms、PSS 74–76 MB。脚本、原始数据与 Haze2 重试门槛见 [docs/PERF-BASELINE-V081.md](docs/PERF-BASELINE-V081.md)。

### v0.8.1-compose（上一版）· OTA 说明可读化 + 从系统授权页返回后自动刷新

- **更新摘要**：新增 `iosOtaSummaryLines(notes)`：只取 notes 第一个 `##` 小节的列表项，去掉 Markdown 标记与 `.apk` / SHA / applicationId / GitHub Release 等重复元数据，每条最多 150 字、最多 5 条；在线升级页以圆点摘要显示，不再把原始 Markdown 整段塞进卡片。
- **首次授权返回**：`IosUpdateScreen` 用 `LocalLifecycleOwner` 在 `ON_RESUME` 重新读取 `PreviewUpdater.canInstall(context)`；没权限时提示并引导到系统授权页，下载并校验的 APK 保留，回来后提示「安装权限已允许」，点「继续安装」直接拉起系统安装器、不重复下载。
- **一键升级链保持**：自动检查 GitHub latest → 下载 → SHA-256/大小校验 → 系统安装器（最后确认仍由 Android 完成）；旧版诊断入口、Haze、暗色、转场、键盘修复全部保留。
- **验证**：5558 上 `qa-whatsapp-ios-v081.ps1 -Fresh` → **35/35 通过**，无 FATAL（223–240）；aapt2 = code 34 / 0.8.1-compose。**OTA 实测通过**：官方 v0.8.0 → v0.8.1 一键升级（241–243）；QA code33 无权限→系统授权→返回自动刷新→继续安装→code34（244–249）。详见 [QA 文档](docs/QA-WHATSAPP-IOS-V081.md)。
- **边界**：仍是 Android 原生 Compose 的 iOS 风格还原；无 SF Pro/苹方/灵动岛/系统手势；Haze 1.7.3 无完整 AGSL 折射；系统安装确认不可绕过；真实账号回归未在本版重做。
详情：[docs/V0.8.1-OTA-POLISH.md](docs/V0.8.1-OTA-POLISH.md) · QA：[docs/QA-WHATSAPP-IOS-V081.md](docs/QA-WHATSAPP-IOS-V081.md)

### v0.8.0-compose · 系统暗色模式、iOS 风格页面转场与 GitHub 在线一键升级

- **暗色模式**：`isSystemInDarkTheme()` 驱动 `IosPalette` 与旧诊断 `CtomallPalette`；暖黑纸面、深色 incoming/绿色 outgoing 气泡、深色 glass Haze tint、浅色文字；状态栏/导航栏图标随主题切换。覆盖首页、线程、五 tab、设置、搜索、新聊天、关联设备、在线升级、动作表、AI 审阅与诊断页；切换系统夜间模式即可。截图 205–211。
- **页面转场**：`AnimatedContent` + `navForward`：push 从右滑入+淡入，pop 向右退场；tab 切换不动画；保留 `BackHandler`、Haze 与键盘修复。
- **GitHub 在线一键升级**：「我 → 更新、缓存与诊断」现在进入 iOS 风格「在线升级」页：进入自动读 GitHub latest 的 `update.json`；发现新版后一个「一键升级」按钮完成 APK 下载 → SHA-256 校验 → 打开 Android 系统安装器；首次无权限会跳到系统「安装未知应用」设置，返回后再点继续安装。旧版诊断仍可在右上角「旧版诊断」进入。
- **长列表 Haze 验收**：`tools/mock-bridge.mjs … long` 生成 17 个 QA Mock 会话（16 个 QA 长列表），滚动后聊天行从玻璃底栏下穿过并被实时模糊；浅色/暗色截图 212/213，证明不只是壁纸采样。
- **验证**：独立只读 AVD 5558 上 `qa-whatsapp-ios-v080.ps1 -Fresh` → **35/35 通过**，无 FATAL（187–204）；暗色截图 205–211；长列表 212–213。`aapt2`: code 33 / 0.8.0-compose。**OTA 实测通过**：v0.7.1 旧入口经 GitHub latest 升级到 v0.8.0 code33（214–217）；同源 QA code32 包在新在线升级页一次点「一键升级」→ 下载→校验→系统安装器→code33（218–222）。详见 [QA 文档](docs/QA-WHATSAPP-IOS-V080.md)。
- **边界**：暗色仍无 SF Pro/苹方；Haze 1.7.3 无完整 AGSL 折射/色散；一键升级不能绕过 Android 系统安装确认；真实账号在 v0.8.0 上的历史/发送/ACK/重连未回归（5554 仍为 v0.5.0 linked，未动）；成功发送专项与长列表均为 QA Mock。
截图：[187 首页](screenshots/187-apk-v080-ios-inbox.png) · [205 暗色首页](screenshots/205-apk-v080-dark-inbox.png) · [206 暗色线程](screenshots/206-apk-v080-dark-thread.png) · [202 在线升级](screenshots/202-apk-v080-ios-update.png) · [212 长列表穿玻璃](screenshots/212-apk-v080-long-list-haze-light.png) · [213 暗色长列表](screenshots/213-apk-v080-long-list-haze-dark.png)
详情：[docs/V0.8.0-DARK-TRANSITIONS-OTA.md](docs/V0.8.0-DARK-TRANSITIONS-OTA.md) · QA：[docs/QA-WHATSAPP-IOS-V080.md](docs/QA-WHATSAPP-IOS-V080.md)

### v0.7.1-compose（上一版）· 修复键盘弹起时整页被系统平移、空输入栏残留

- **根因**：`MainActivity` 未声明 `windowSoftInputMode`，部分 OEM/机型默认 `adjustPan` 把整窗上移，Haze 顶栏被推出屏幕、输入栏悬在键盘上方。现在 manifest 显式 `android:windowSoftInputMode="adjustResize"`，保留 `enableEdgeToEdge()` + `imePadding()`；系统缩小窗口，顶栏固定、输入栏贴键盘上沿。
- **发送即收起**：点击绿色发送或 Gboard Send 时立刻取走并清空 draft、清除焦点并隐藏键盘（不再等 `/api/send` 返回）；失败仍走 outbox 待发，成功仍等 `/api/messages` 回写。`imeAction=Send` + `KeyboardActions` 让 Gboard 显示发送键；空草稿时发送箭头降到 38% 透明度。
- **验证**：5558 上 34/34 通过（166–182）；QA Mock 成功发送专项：点发送后输入栏立即折叠（183）、重开输入栏顶栏仍在（184）、Gboard Send 成功（185）、空编辑态顶栏在屏内（186）。
- **限制**：修复前 v0.7.0 在本地 AVD 未重现 adjustPan；成功发送专项用 QA Mock 不是 WhatsApp 真号；5554 的 v0.5.0 linked 实例未动。
详情：[docs/V0.7.1-IME-FIX.md](docs/V0.7.1-IME-FIX.md) · QA：[docs/QA-WHATSAPP-IOS-V071.md](docs/QA-WHATSAPP-IOS-V071.md)

### v0.7.0-compose（上一版）· 把 Liquid Glass 从「半透明近似」推进到「真实背景模糊」

- **真实背景模糊**：接入 `dev.chrisbanes.haze:haze:1.7.3`；线程壁纸/聊天列表作为 `hazeSource`，浮动玻璃顶栏、姓名/视频胶囊、玻璃输入栏、无文字底栏用 `hazeEffect` 采样背后内容（Android 12+ 用 RenderEffect，旧系统走 `fallbackTint` 半透明降级）。不再是纯半透明色块。
- **玻璃高光**：在模糊层上叠 `IosGlassSheen` 上缘白色高光、下缘反光与 `IosGlassEdge` 细渐变描边；保留 iOS 26 的悬浮胶囊与浮层构图。
- **字体**：打包开源的 **Inter** 可变字体（OFL，`res/font/inter_variable.ttf` + `docs/licenses/Inter-OFL.txt`），通过 `LocalTextStyle` 全壳生效；拉丁字母/数字更接近 SF Pro；中文 fallback 到系统 Noto Sans SC（不打包苹果苹方）。
- **动效/触感**：底栏图标按压用 `spring(dampingRatio=0.55, stiffness=720)` 缩到 0.86 + `HapticFeedbackType.TextHandleMove`；顶部圆钮、动作表、输入发送/麦克风同样带触感；输入栏空态↔输入态用 `spring(dampingRatio=0.82, stiffness=560)` 的 `animateContentSize` 展开收起。
- **保留 v0.6.0 的 iOS Liquid Glass 布局与全部桥接**：五图标浮动底栏、seed 来源常驻标注、绿色白字 outgoing、搜索/新聊天/关联设备/「我」设置、异步 outbox/重试/ACK 与 AI/OTA 入口不变。
- **验收**：在独立只读 AVD `emulator-5558`（Android 16 x86_64，1080×2400）上 `qa-whatsapp-ios-v070.ps1 -Fresh` → **34/34 断言通过**，无 FATAL；截图 148–165。因为 `emulator-5556` 被另一个会话切走，未再占用；5554 的 linked=true 会话全程未动。
- **边界**：真实背景模糊已实现，但**没有完整 AGSL 光学折射 shader**（玻璃高光/描边为自绘近似）；没有 SF Pro / 苹方、灵动岛或 iOS 系统手势；头像是自绘平色首字母/群组图标。（v0.7.0 已发布，现为上一版；最新为 v0.7.1。）
截图：[148 首页](screenshots/148-apk-v070-ios-inbox.png) · [152 线程](screenshots/152-apk-v070-ios-thread.png) · [154 输入态](screenshots/154-apk-v070-ios-composer-typing.png) · [165 玻璃细节](screenshots/165-apk-v070-ios-glass-detail.png)
详情：[docs/V0.7.0-LIQUID-GLASS.md](docs/V0.7.0-LIQUID-GLASS.md) · QA：[docs/QA-WHATSAPP-IOS-V070.md](docs/QA-WHATSAPP-IOS-V070.md)

### 上一版：v0.6.0-compose · Android 原生 Compose 还原最新 iOS Liquid Glass

- 居中「聊天」、`…` + 绿色 `+`、状态圆/搜索胶囊/筛选按钮、无文字五图标底栏、浮动玻璃 header、22dp 圆角绿/白气泡、统一玻璃输入栏（两行）；seed 来源常驻；`emulator-5556` 上 34/34 断言；v0.6.0 已发布 GitHub Release/latest。
- 详情 [docs/V0.6.0-IOS-WHATSAPP.md](docs/V0.6.0-IOS-WHATSAPP.md) · [docs/QA-WHATSAPP-IOS-ANDROID.md](docs/QA-WHATSAPP-IOS-ANDROID.md) · [Release v0.6.0-compose](https://github.com/ctomall/ctomall-ai/releases/tag/v0.6.0-compose)

### 上一版：v0.5.0-compose · Android 风格 WhatsApp 外壳 + 冷启动桥

- 白底 + 绿色品牌、`全部/未读/群组` chips、四 tab 文字底栏、FAB；41/41 QA 通过；扫码后曾观测 `linked=true`、`status=open` 与账号 `256766432426:35@s.whatsapp.net`（截图 129/130），但仍是 3 条 QA seed，真实历史未同步。
- 详情 [docs/V0.5.0-WHATSAPP-BRIDGE.md](docs/V0.5.0-WHATSAPP-BRIDGE.md) · [docs/QA-WHATSAPP-ANDROID.md](docs/QA-WHATSAPP-ANDROID.md)

### 更早：v0.4.4-compose · H5 搜索页与系统返回键

- 在 H5 视觉还原基础上，把消息首页搜索 icon 接成可用的 H5 风格搜索页；返回键处理键盘、搜索、线程；截图 105–106。
- 详情 [docs/V0.4.4-COMPOSE-H5-SEARCH.md](docs/V0.4.4-COMPOSE-H5-SEARCH.md)

### 上一版（WebView）：v0.3.6 · whatsapp-rust 0.9.0 升级

- 依赖从旧 git 基线 `d1e0791…` 切到 crates.io 精确版本 **`=0.9.0`**（whatsapp-rust / sqlite-storage / tokio-transport / ureq-http-client 全部 0.9.0）；Cargo.lock 记录 checksum，上游 v0.9.0 tag commit `8574c261…`。未改 Java JNI / HTTP / UI 协议。
- 重新构建两 ABI：arm64-v8a 8,599,752 bytes（`fc88c9d8…`）/ x86_64 10,565,768 bytes（`e43e67b3…`）。工具链 cargo 1.100.1、rustc 1.100.1、cargo-ndk 4.1.2、NDK 29.0.14206865。
- 模拟器实测：`getBridgeVersion()` → `glassbridge 0.2.0 (android x86_64)`；`/api/session` `status=idle, linked=false, storeMode=encrypted, chats=3, messages=6, net=tcp ok`；旧 0.1.0 加密 store 仍可读（seed 回放，不是真实消息）；`/api/chats` 3 会话、线程 4 条、无报错；未登录 `/api/send` 仍返回 `not connected`；logcat 无 FATAL。
- **0.9.0 的真实 QR 生成已重验**（QA-only relay → `status=qr, hasQr=true`，`realBridgeQr()` 非空 229,206 字符，截图 59）；**未扫码，linked 仍 false**，真实登录 / 历史 / ACK 仍属 v0.4 blocked。arm64 只编译未真机运行。详见 [docs/V0.3.6-BRIDGE-090.md](docs/V0.3.6-BRIDGE-090.md)。
截图：[57 桥版本 0.2.0](screenshots/57-apk-v036-bridge-090.png) · [58 桥内 3 会话](screenshots/58-apk-v036-real-inbox.png) · [59 0.9.0 真实 QR](screenshots/59-apk-v036-qr-090.png)

### Compose 预览 / 候选历史

线上 latest 为 v0.8.17-compose（已发布）；此前线上主 OTA 到 v0.4.4-compose（v0.5.0 未发 Release）。早期独立预览与候选文档：
[v0.3.17 预览 QR](docs/V0.3.17-COMPOSE-QR.md) · [v0.4.0 candidate.2 迁移](docs/V0.4.0-COMPOSE-MAIN-MIGRATION.md) · [候选 Release v0.4.0-compose-candidate.2](https://github.com/ctomall/ctomall-ai/releases/tag/v0.4.0-compose-candidate.2)

**v0.3.5：把 v0.3.4 的 AI key 与审计补齐**

- **Keystore 加密 API key**：AndroidKeyStore alias `ctomall_ai_gateway_aes_v1`，AES-256-GCM；SharedPreferences 只保存 `apiKeyCipher` / `apiKeyIv`，删明文 `apiKey`。旧版明文自动迁移。`aiConfigGet` 返回 `hasKey` / `keyStorage: android-keystore-aes-gcm` 不回显 key。实测迁移前 prefs 有 `apiKey=qa-key`，迁移后 `plaintextPresent=false`、有 cipher / iv。
- **AI 运行回执**：新库 `ctomall_ai.db` / `ai_receipts`，记录模型、endpoint host、source ids、草稿、证据、risk、耗时、decision（pending/approved/rejected/error）、decision_at、outbox_id、error。生成后 pending；批准写 outbox 关联 id；拒绝不发送；模型非法 JSON 写 error。
- **查看**：「我的 → AI 运行回执」sheet，最近 30 条：状态、时间、草稿摘要、model / host / 引用数、outbox id 前缀、错误。实测 4 条：rejected / approved（outbox c325fed5… → read）/ rejected / error（QA 注入 `BADJSON` 触发 `not valid json`）；强杀重启后 key 仍 hasKey、回执 count=4。
- Mock model 现在要求 `Authorization: Bearer`，日志见 `auth=Bearer present`（证明解密后的 key 真的用于请求）；仍为 **QA Mock 模型**，不是真实 DeepSeek。真实账号仍未登录。
截图：[54 加密配置](screenshots/54-apk-v035-ai-config-keystore.png) · [55 AI 回执](screenshots/55-apk-v035-ai-runs.png) · [56 错误回执 / 错误卡](screenshots/56-apk-v035-ai-error.png) · 详细 [docs/V0.3.5-AI-TRUST.md](docs/V0.3.5-AI-TRUST.md)

**v0.3.4：真实线程接入可配置的 OpenAI 兼容 Model Gateway（本轮用 QA Mock 模型验证，未配置真实模型 key）**

- 「我的 → AI 与数据 → **真实 AI 网关**」配置 endpoint / model / API key；默认 `https://api.deepseek.com/chat/completions` / `deepseek-chat`；`aiConfigGet` 不回显 key，允许 https 或本机 QA http。v0.3.4 当时是 SharedPreferences 明文；v0.3.5 已迁移为 Keystore AES-GCM 密文并自动删除旧明文。
- 真实线程新增「**用真实 AI 起草回复**」：把最近 10 条消息 + 最近 3 条 incoming 文本作为 sources 发到 OpenAI 兼容接口，要求只返回 `{reply,evidence,risk}` JSON。只接受 sources 内 id 的证据，未知引用被忽略并计数。
- 草稿可**修改 / 拒绝 / 批准并发送**：AI 没有 `/api/send` 调用路径；只有用户点击批准才发送，成功走 `trackSent` → ACK 映射，失败进入 outbox。实测生成→批准→delivered→read、拒绝不新增消息、修改后批准收到的是改过的正文。
- **QA Mock 模型** `tools/mock-model.mjs`（host-only，不编进 APK）只返回固定 `qa-mock` 结果，不是 DeepSeek 推理；UI 显示 `qa-mock` 和 QA risk 文案。没有真实 provider key 的验证边界写进 [docs/V0.3.4-REAL-AI.md](docs/V0.3.4-REAL-AI.md)。
- 继承 DomainStore / outbox / ACK / Mock 桥（v0.3.1–v0.3.3）、v0.3.2 单层顶部、v0.2 真桥 QR、v0.1 GitHub OTA；主消息 tab 的演示 AI 不变。
截图：[49 AI 网关](screenshots/49-apk-v034-ai-config.png) · [50 AI 草稿](screenshots/50-apk-v034-ai-draft.png) · [51 批准后](screenshots/51-apk-v034-ai-approved.png) · [52 拒绝](screenshots/52-apk-v034-ai-rejected.png) · [53 修改后批准](screenshots/53-apk-v034-ai-edited.png)

**v0.3.3 把 v0.3.1 的持久 outbox 补成完整状态机**（真实登录仍未完成，成功 / ACK 来自 QA Mock 桥）：

- **自动重试 / 退避**：`realOutboxAutoFlush` 只在 `/api/session` 返回 `linked:true` 时运行；由于 `next_retry_at` 到期才重试，失败 attempts+1，间隔 **15s→30s→60s→120s→300s**，5 次后停自动（仍可手动重试）。DB 实测 `FAIL cancel test` 自动 attempts 1→2（无手动操作）。
- **ACK 映射**：`/api/send` 成功 / 重试成功后 outbox= `sent`；`saveMessages` 每次刷新比对桥的 fromMe 消息（同 text、ts≥created_at−2s）→ `status=read` 则 `read`，否则 `delivered`，写 `bridge_msg_id`。DB 实测 `QA ack flow`: delivered（1.2s）→ read（7.2s）；`QA outbox test`: sent→read。
- **移除 queued**：待发行有「移除」按钮（`realOutboxCancel`），DB 该行删除、已 sent/read 记录保留。
- **QA Mock 桥**：`tools/mock-bridge.mjs`（host-only、无 WhatsApp 连接，**不编进 APK**）返回 `linked:true, mock:true`；H5 显示「**QA Mock · 非真实账号**」并明确「仅验证 outbox / ACK 状态机」。真实账号扫码仍未完成：`linked=false`，不能把这里的 delivered/read 当真实 WhatsApp 回执。详见 [docs/V0.3.3-OUTBOX-ACK.md](docs/V0.3.3-OUTBOX-ACK.md)。
- 继承 v0.3.2 单层顶部修复、v0.3.1 DomainStore 缓存 / 幂等 outbox、v0.2 真桥 QR、v0.1 GitHub OTA；主消息 tab 与 AI 仍是演示数据。
截图：[44 Mock 列表](screenshots/44-apk-v033-mock-open.png) · [45 delivered](screenshots/45-apk-v033-ack-delivered.png) · [46 read](screenshots/46-apk-v033-ack-read.png) · [47 自动退避](screenshots/47-apk-v033-auto-retry.png) · [48 移除待发](screenshots/48-apk-v033-cancelled.png)

**v0.3.2 修复「双层顶部」**：Android APK 的 HTML 加 `native-shell`，不再绘制 H5 的 15:40 / 5G / 电池模拟状态栏；只保留真实 Android 系统状态栏，并用 `env(safe-area-inset-top)` 只留一次安全区。[43-apk-v032-single-top.png](screenshots/43-apk-v032-single-top.png) 是修复后实拍；浏览器 H5（含 `?preview`）仍保留设计用模拟状态栏。

**v0.3.1 在 v0.3.0 的「真实消息（桥内）」上加了本机可靠性基础**：保留 v0.2 的真实二维码 / 状态、v0.1 的 GitHub OTA 与可交互 H5 原型：

- **Domain Store 本地缓存**：成功读取的 `/api/chats`、`/api/messages` 快照写入本机 SQLite；桥暂不可用时页面自动回退本地缓存并标注同步时间。实测缓存 3 个会话 / 4 条线程消息；阻断回环 8788 后仍能显示，并出现「显示本地缓存」提示。截图：[41-apk-v031-local-cache.png](screenshots/41-apk-v031-local-cache.png)。
- **持久 outbox + 幂等 enqueue**：`/api/send` 失败后把消息写入本机 SQLite `outbox` 并保留草稿，不伪造已发送气泡；显示待发队列、尝试次数与最后错误。点「重试」会再次真实调用 `/api/send`，失败则 attempts+1 并保留；强杀重启后仍在；相同 jid+text 重复发送只保留一条 queued。截图：[38-apk-v031-list-outbox.png](screenshots/38-apk-v031-list-outbox.png) · [39-apk-v031-outbox.png](screenshots/39-apk-v031-outbox.png) · [40-apk-v031-outbox-retry.png](screenshots/40-apk-v031-outbox-retry.png) · [42-apk-v031-outbox-persisted.png](screenshots/42-apk-v031-outbox-persisted.png)。
- **仍是未登录的真实边界**：`linked=false`，3 个会话是 `/api/demo/seed` 的桥内回放（阿哲 / 妈妈 / 设计组），不是真实 WhatsApp 消息；`/api/send` 只验证到 `not connected` 的失败与 outbox 留存，没有成功发送 / ACK / 历史同步 / 真实 AI。详见 [docs/V0.3.1-DOMAIN-STORE.md](docs/V0.3.1-DOMAIN-STORE.md) 与 [docs/V0.3-BRIDGE-INBOX.md](docs/V0.3-BRIDGE-INBOX.md)。
- **继承的真实桥能力**：APK 内 `libglassbridge.so`（arm64-v8a + x86_64）+ `BridgeService`；「连接真实 WhatsApp」页显示真实配对二维码 / 状态（v0.2 实测，截图 [31](screenshots/31-apk-v020-me-entry.png) · [32](screenshots/32-apk-v020-real-qr.png)）；主消息 tab 的 6 个演示会话与 AI 仍是演示数据。
- **GitHub OTA**：v0.8.0 起为「我 → 更新、缓存与诊断 → 在线升级」自动检查 GitHub latest + 一键升级（下载 → SHA-256 校验 → 系统安装器；未知来源权限引导，v0.8.1 起返回后自动刷新授权状态）；旧版多步 OTA 入口保留在「旧版诊断」。v0.1.0 → 临时 v0.1.1、v0.7.1 → v0.8.0 均已实测。当前 Latest 为 v0.8.17-compose。
- 支持原生返回键：先关 sheet → 退 screen → 回消息 tab → 退出 App。

模拟器实机截图：[APK 首次启动](screenshots/25-apk-inbox.png) · [APK 内打开 AI 审阅](screenshots/26-apk-ai-review.png) · [真实桥接入口](screenshots/31-apk-v020-me-entry.png) · [真实二维码](screenshots/32-apk-v020-real-qr.png) · [v0.3 我的页入口](screenshots/33-apk-v030-me-entry.png) · [桥内会话](screenshots/35-apk-v030-real-chats.png) · [v0.3.1 待发 outbox](screenshots/39-apk-v031-outbox.png) · [本地缓存回退](screenshots/41-apk-v031-local-cache.png) · [v0.3.2 单层顶部](screenshots/43-apk-v032-single-top.png) · [v0.3.3 read 映射](screenshots/46-apk-v033-ack-read.png)

## 先看什么

| 想看 | 打开 |
|---|---|
| 动手点一点 | **`node tools/serve.mjs`** → 浏览器打开 <http://127.0.0.1:5173/>（也可直接双击 [index.html](index.html)，Chrome 最佳） |
| 安装 Android APK | [Release v0.8.17-compose](https://github.com/ctomall/ctomall-ai/releases/tag/v0.8.17-compose) · [docs/QA-WHATSAPP-IOS-V0817.md](docs/QA-WHATSAPP-IOS-V0817.md) |
| 看 v0.8.1 OTA 摘要 / 授权返回流程 | [docs/V0.8.1-OTA-POLISH.md](docs/V0.8.1-OTA-POLISH.md) · [docs/QA-WHATSAPP-IOS-V081.md](docs/QA-WHATSAPP-IOS-V081.md) |
| 看 v0.8.0 暗色 / 转场 / 一键升级 / 长列表 Haze | [docs/V0.8.0-DARK-TRANSITIONS-OTA.md](docs/V0.8.0-DARK-TRANSITIONS-OTA.md) · [docs/QA-WHATSAPP-IOS-V080.md](docs/QA-WHATSAPP-IOS-V080.md) |
| 看 v0.7.1 键盘/输入栏修复 | [docs/V0.7.1-IME-FIX.md](docs/V0.7.1-IME-FIX.md) · [docs/QA-WHATSAPP-IOS-V071.md](docs/QA-WHATSAPP-IOS-V071.md) |
| 看 v0.7.0 真实背景模糊 / 字体 / 动效边界 | [docs/V0.7.0-LIQUID-GLASS.md](docs/V0.7.0-LIQUID-GLASS.md) · [docs/QA-WHATSAPP-IOS-V070.md](docs/QA-WHATSAPP-IOS-V070.md) |
| 看 v0.6.0 iOS Liquid Glass 还原 / 验证边界 | [docs/V0.6.0-IOS-WHATSAPP.md](docs/V0.6.0-IOS-WHATSAPP.md) · [docs/QA-WHATSAPP-IOS-ANDROID.md](docs/QA-WHATSAPP-IOS-ANDROID.md) |
| 30 秒了解产品 | [docs/PRODUCT.md](docs/PRODUCT.md) |
| 看视觉与交互规则 | [docs/DESIGN.md](docs/DESIGN.md) |
| 看 Rust 桥接与 AI 怎么落 | [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) |
| 看 v0.2 真桥实测与边界 | [docs/V0.2-BRIDGE.md](docs/V0.2-BRIDGE.md) |
| 看 v0.3 桥内消息读路径与边界 | [docs/V0.3-BRIDGE-INBOX.md](docs/V0.3-BRIDGE-INBOX.md) |
| 看 v0.3.1 本地缓存与待发 outbox | [docs/V0.3.1-DOMAIN-STORE.md](docs/V0.3.1-DOMAIN-STORE.md) |
| 看 v0.3.2 双层顶部修复 | [docs/V0.3.2-TOPBAR.md](docs/V0.3.2-TOPBAR.md) |
| 看 v0.3.3 outbox 自动重试 / ACK（Mock 验证） | [docs/V0.3.3-OUTBOX-ACK.md](docs/V0.3.3-OUTBOX-ACK.md) |
| 看 v0.3.4 真实 AI 网关 / 草稿审核（QA Mock 模型） | [docs/V0.3.4-REAL-AI.md](docs/V0.3.4-REAL-AI.md) |
| 看 v0.3.5 Keystore 加密 key / AI 运行回执 | [docs/V0.3.5-AI-TRUST.md](docs/V0.3.5-AI-TRUST.md) |
| 看 v0.3.6 whatsapp-rust 0.9.0 升级 | [docs/V0.3.6-BRIDGE-090.md](docs/V0.3.6-BRIDGE-090.md) |
| 看自动验收结果 | [docs/QA.md](docs/QA.md) |
| 看关键界面 | [screenshots/](screenshots/) · 桌面展示 [00-desktop.png](screenshots/00-desktop.png) |

> 这是**设计原型**：H5 中的客户、价格、通话、消息仍是演示数据，不调用真实 AI；真实的部分是 Android APK 的扫码二维码 / 桥接状态与「真实消息（桥内）」的桥接口读数。**本轮没有登录真实账号**，你看到的 3 个桥内会话是 QA seed 回放（未登录时页面会明确标注）。浏览器 H5 不连接真实 WhatsApp，也不读取你手机上的任何内容。
> 演示时钟锚定在 **2026-12-17 15:40（周四）** 并继续走动；这样「今天 16:00 到期」「等报价已逾期 1 天」等文案互相成立。首屏的日期与状态栏都使用这一演示快照。

## 30 秒走一遍

1. 打开首屏：大号结论条读「**4 条 AI 草稿，等你过目**」，次行「还有 4 位客户等你跟进，其中 1 位已逾期」，右上桥接器在线 42 ms。
2. 点「**打开审阅台**」→ 第一条是 Ayesha Khan 的报价回复。点「**查看 3 个依据**」看到产品目录 C-102、客户原话和国际运费规则；点「修改」可改草稿。
3. 点「**批准并发送**」：卡片收起，待审数从 4→3；回到消息页，结论条同步为「3 条 AI 草稿」；Ayesha 的会话里多了发出的绿色气泡、✓✓ 已送达。
4. 或者点 Ayesha 会话：输入框上方是 AI 草稿卡，可切换「稳妥 / 推进 / 简短」三个口吻、修改、看依据、发送；也可以自己打字发一条。
5. 点底部「**客户**」：到期队列按逾期与 AI 意向排序；点 Lucy 打开客户档案，看到评分依据、原话、下一步和时间线。
6. 点底部「**通话**」：打开 Lucy 的摘要 → 要点 / 待办 → 「确认并加入客户记录」。
7. 点底部「**我的**」→「whatsapp-rust 桥接器」→「**模拟断线**」：桥接器离线、首页出现橙色横幅；离线时发消息会进入「待发」队列；恢复连接后 900ms 自动补发并变为已送达。→「重新配对」可以看二维码与 8 位配对码流程。
8. 在 Peshawari Kitchen 会话里：AI 已把一条「高风险账号，24 小时内点【开始验证】」的疑似钓鱼消息折叠成安全提醒；展开原文时链接也已被移除、不可点击。
9. 点顶部搜索：可搜会话名、消息原文与译文；首屏筛选可切未读 / 高意向 / 待确认 / 已归档。
10. 装 v0.3.6 APK 后：顶部只保留真实系统状态栏；底部「我的」→「连接真实 WhatsApp」查看 whatsapp-rust 0.9.0 桥状态（本轮实测 `glassbridge 0.2.0`，真实 QR 生成经 QA relay 重验；未扫码登录）；再点「真实消息（桥内）」看 `/api/chats` / `/api/messages`。发送失败入本机待发队列，`linked` 时自动退避重试，回写 fromMe 映射 delivered/read。**v0.3.3 的 delivered/read 与 v0.3.4–v0.3.5 的 AI 草稿都来自 QA Mock（不是真实 WhatsApp / 不是实际 DeepSeek 推理）。** 「我的 → 真实 AI 网关」可配置 endpoint / model / key（Keystore AES-GCM 加密），在线程里「用真实 AI 起草回复」；「AI 运行回执」可查看生成 / 批准 / 拒绝 / 错误。

所有状态变化都在同一个页面内真实联动（不是静态切图）：批准 / 拒绝 / 修改 / 换口吻 / 手动回复 / 断线 / 重连 / 配对 / 通话摘要 / 搜索 / 归档都有逻辑。

## 为什么是这款 App

截图里是 Ctomall 的真实 WhatsApp Business 账号：商业会话、通话、工具、归档混在一个标准 WhatsApp 界面里。业务员每天要回答的是：

- 现在该处理谁？哪条询盘是高意向、今天到期、或者已经逾期？
- AI 替我回了什么，我凭什么信？价格、交期、运费有没有来源？
- 我点发送之后，whatsapp-rust 桥接器到底有没有把消息送到？断线时去哪了？

所以这款 App 不是又一个聊天壳，也不是只会聊天的机器人：

- **中国 UI 的习惯 + WhatsApp 的肌肉记忆**：底部五个 tab（消息 / 通话 / AI / 客户 / 我的）、圆形头像、浅色聊天气泡、底部输入栏。
- **首屏结论条**只显示可计算、可行动的数字；没草稿时文案会换成「草稿都处理完了」并给下一步。
- **AI 审阅台**把三种时态放一屏：顶部运行条（未来 / 现在）、待审草稿与三种动作（现在）、运行记录与费用回执（过去）。
- **AI 草稿卡**钉在输入框上方，始终带风险说明、口吻与来源数；**不点批准，什么都不会发出去。AI 没有发送工具权限。**
- **安全提醒**来自你截图里的那条钓鱼消息：识别、折叠、去链接化、指向 WhatsApp 官方入口。
- **桥接器可信感**：在线 / 离线 / 待发队列 / 同步游标 / 心跳都是有出处的变量；断线时绝不假装在线，离线发送显示「待发」而不是假成功。
- **视觉**：薄荷白 + WhatsApp 绿 + 一点柿橙色（表示「等你决定」），深绿墨色，大号编辑式数字；不用紫色 AI 霓虹、玻璃磨砂、星光图标或假人像照片。所有头像都是姓名首字母色块。

## 目录

```
F:\wahtsapp-app
├── index.html                     可点击原型入口（手机 390×844 基准；桌面显示手机框）
├── assets/
│   ├── styles.css                 设计 token + 全部组件样式（含 reduced-motion / safe-area）
│   ├── data.js                    演示数据（聊天 / 消息 / 草稿 / 线索 / 通话 / runs）
│   ├── app.js                     状态机、渲染与交互（零依赖）
│   ├── app-icon.svg
│   └── fonts/                     Geist、Geist Mono、Noto Sans SC 子集 + OFL 许可
├── docs/
│   ├── PRODUCT.md                 产品定义（用户 / 首屏结论条 / 数据地板 / 验收）
│   ├── DESIGN.md                  设计系统、组件、状态、可访问性
│   ├── ARCHITECTURE.md            whatsapp-rust 桥、事件 / outbox / 数据模型、AI Orchestrator、安全
│   ├── ANDROID.md                 APK、原生外壳、GitHub OTA、签名与版本发布
│   ├── V0.2-BRIDGE.md           真实桥垂直切片、实测证据与边界
│   ├── V0.3-BRIDGE-INBOX.md     桥内消息读路径、send 失败边界与实测证据
│   ├── V0.3.1-DOMAIN-STORE.md   Domain Store 缓存、持久 outbox 与实测证据
│   ├── V0.3.2-TOPBAR.md         双层顶部修复、根因与 CDP 验收
│   ├── V0.3.3-OUTBOX-ACK.md    outbox 自动重试/退避、ACK 映射与 Mock QA 证据
│   ├── V0.3.4-REAL-AI.md       真实 AI 网关契约、草稿审核闭环与 QA Mock 模型
│   ├── V0.3.5-AI-TRUST.md      Keystore AES-GCM key 迁移、AI 运行回执与审计证据
│   ├── V0.3.6-BRIDGE-090.md    whatsapp-rust 0.9.0 升级、双 ABI 产物与运行时边界
│   └── QA.md                      自动走查的 56 条断言（tools/qa.mjs 生成）
├── screenshots/                   106 张截图（H5 界面 + 桌面展示 + 80 张 APK 模拟器实拍）
├── tools/
│   ├── cdp.mjs                    零依赖 CDP 驱动（Node 24 内置 WebSocket + 本机 Chrome）
│   ├── qa.mjs                     视觉走查 + 功能断言 + 截图 + 生成 docs/QA.md
│   ├── serve.mjs                  本地静态服务（默认 5173）
│   ├── fix-zip-paths.mjs          修正 aapt2 在 Windows 上生成的 APK asset 反斜杠路径
│   ├── whatsapp-relay.mjs         模拟器 QA 用 host 代理隧道（不属于 APK）
│   └── publish-android.ps1        按 last-build.json 生成 update.json 并发布 GitHub Release
├── android/                       Android 外壳 + JNI 桥（WaNative/StoreKey/BridgeService）+ jniLibs
├── release/                       本地 APK 产物（gitignore；同时上传到 GitHub Release）
├── CHANGELOG.md                   版本记录
├── .workbench/spec.md             定义稿（字段、写入者、页面树、冷启动等）
└── .finesse/log.json              本地构建记录
```

## 原型里能实际操作的东西

| 路径 | 可验证的变化 |
|---|---|
| 审阅台 → 依据 / 修改 | 依据 sheet（3 个来源）；textarea 修改保存 → `edited`；换口吻 → 文本 / 选中态变化 |
| 审阅台 / 会话 → 批准 → 发送 | draft pending → sending → sent；outbox 消息 → delivered；待审数、tab 徽标、首屏结论条 +1/-1 同步；卡片收起 |
| 拒绝 | draft → rejected；不创建消息；toast 说明未发送 |
| 手动发消息 | 新消息入会话、摘要更新；该会话 AI 草稿 `superseded` 并收起 |
| 我的 → 桥接诊断 | 在线 / 离线切换；断线横幅；发送 → 待发；恢复 → 补发；重新配对 → 二维码 → 握手 → 成功自动返回 |
| 8 位配对码 | 手机号校验；生成 `K7M4 92QX`；模拟输入；握手；同步 |
| 客户 | 阶段筛选 / 到期筛选 / 客户档案 / 去聊天（可叠层返回） |
| 通话 | 摘要 sheet；确认加入客户记录；相关 run 从 partial → done；未接来电明确无摘要 |
| 安全提醒 | 折叠 / 展开（链接始终不可点）；显示官方检查入口 |
| 搜索 | 搜「样品」等；会话命中与消息命中；空查询显示最近搜索建议 |
| 我的 → AI 规则 / 用量 / 隐私 / 关于 | FAQ 自动回复与每日摘要 switch 可切换；规则锁定 pill 不可关；用量与预算回执 |
| 附件菜单 | 六个入口只给「原生版才会打开系统选择器」的诚实 toast |

## 自动化验收

```powershell
node tools/qa.mjs
```

- 依赖：Node 24+（使用内置 `WebSocket`）和本机 Chrome；无需 npm install。
- 默认读取 `C:/Program Files/Google/Chrome/Application/chrome.exe`，可用环境变量 `CHROME_PATH` 指定。
- 脚本用真实 DOM 点击在 390×844（DPR 2）手机视口操作，输出 `screenshots/*.png`，并写入 [docs/QA.md](docs/QA.md)。
- 最近一次：**56 条断言全部通过**，0 console error；390×844 与 375×667 均无横向溢出，可见交互按钮无 `<44px` 命中区。

手动预览：

```powershell
node tools/serve.mjs
# http://127.0.0.1:5173/
```
手机与电脑同一 Wi-Fi 时，终端会打印局域网地址；用手机浏览器打开即可。真实 Android 上建议 Chrome；Safari 对 `backdrop-filter` 等有差异（它只是视觉增强，不影响功能）。

## 技术路线（更细见 ARCHITECTURE）

```
Android App（生产 Compose；本次原型 H5）
   │
   ├─ Domain Store（Room/SQLite）：chats · messages · outbox · ai_drafts · leads · runs
   │
   ├─ whatsapp-rust 0.9.x（内嵌 .so / JNI）
   │     MobileCompanion（g.whatsapp.net:443，TCP）
   │     配对 · 历史同步 · E2EE 收发 · ACK / 回执
   │     会话凭据在本机加密 SQLite，Keystore 包裹密钥
   │
   ├─ BridgeService（Android 前台服务）
   │     连接状态机 · 心跳 · 指数退避 · 429 冷却 · 重连补发
   │     本地 API / SSE：seq 事件流、幂等 outbox
   │
   └─ AI Orchestrator（没有任何发送工具）
         上下文 + 本地检索（目录 / 政策 / 原话）
         → Model Gateway（默认 deepseek-chat，可换）→ JSON schema
         → 校验来源 / 价格 / 承诺 → ai_drafts pending_review + evidence
         → 用户批准 → outbox → BridgeService → 客户
```

- 依据：`whatsapp-rust` 0.9.0 是 MIT、Rust 1.95、crates.io 2026-12-18 发布的异步 WhatsApp Web 客户端库，README 自述支持扫码 / 配对码、E2EE 私聊群聊、媒体、回执、历史同步、联系人、隐私与可选通话。**非官方**，可能违反 Meta 服务条款并带来账号限制风险。
- 既有 Ctomall 工程已用 `whatsapp-rust` 做 Android 内嵌 `.so`（前台服务保活，本地 HTTP 回环 + SQLite）；其记录显示目标网络中 `MobileCompanionSession` 可完成真机扫码登录。本项目沿用该路线，并明确要求把历史同步、去重、outbox、AI 审核闭环补齐。
- 原型不是最终 UI 壳；生产 UI 用 Kotlin / Compose，H5 是设计规格与自动验收参照。
- 没有引入服务器端桥：v1 让凭据只留在手机；未来多坐席再拆云端 sidecar；官方 WhatsApp Cloud API 适配器接口保留。
- Android v0.3.6 的真实现状：原生 Activity + WebView 壳 + GitHub OTA + **whatsapp-rust 0.9.0 内嵌桥（glassbridge 0.2.0）**；0.9.0 已编译装载并读取旧加密 store / seed 回放；**0.9.0 的真实 QR 生成已重验（QA relay），但未扫码登录**。v0.3.1 加 SQLite 缓存与持久 outbox；v0.3.2 修双层顶部；v0.3.3 加 outbox 退避 / ACK 映射 / 移除；v0.3.4 加 OpenAI 兼容 Model Gateway 与人工审核草稿；v0.3.5 加 Keystore AES-GCM 与 AI 运行回执——**成功发送 / ACK 仅在 QA Mock 桥验证，AI 生成仅用 QA Mock 模型验证，真实 DeepSeek / 真实账号都未验证**。主消息页与演示 AI 仍是演示；不要把它当作已上线系统。

## Android 构建与在线升级（v0.3.4）

```powershell
# 构建（需要 JDK 17 + Android SDK build-tools 36 + platforms/android-36）
powershell -NoProfile -ExecutionPolicy Bypass -File android\build.ps1 -VersionCode 10 -VersionName 0.3.6
# 产物: release\CtomallAI-v0.3.6.apk

# 发布（先创建好 ctomall/ctomall-ai 仓库并 push main）
powershell -NoProfile -ExecutionPolicy Bypass -File tools\publish-android.ps1 -Tag v0.3.6
```

- 更新检查与下载只认 HTTPS GitHub Release；更新包必须通过清单中的 SHA-256 校验。
- 签名私钥保存在 `android/signing/`（已 gitignore），**不要提交或丢失**；同一密钥才能覆盖升级。
- 上传的 `update.json` 同时放在仓库根与 Release 资产里；App 读取 `releases/latest/download/update.json`。
- 首次打开「检查更新」若网络不可达会明确报错；不会假报「已是最新」。
- 详细接口、安装步骤、验收与下一版路线见 [docs/ANDROID.md](docs/ANDROID.md)。

## 设计与安全边界（摘要）

- **AI 只起草，不发送。** 发送必须由用户点击；草稿有 `evidence[]`（产品目录 / 客户原话 / 规则）；找不到来源就标「需要你确认」。
- **不编造。** 运费与到货承诺未经货代确认，草稿明说会向货代确认；草稿的 risk note 显式提醒；不会在 UI 显示「准确率 98%」这类假精确数字。
- **Prompt injection 防御。** 客户消息 / 目录文本是不可信数据，放在结构化数据区而不是 system；v1 模型没有任何工具；校验器拦截外部链接、账号验证码要求等。
- **隐私。** 凭据不外传、不进模型；只发送当前会话相关片段 + 检索到的知识；数据与隐私 sheet 说明保留与断开方式。
- **非官方协议风险。** 「我的」/ 桥接诊断 / 关于都有显著提示：业务专号、控制频率、不群发不骚扰；上线前需法务评估。
- **原型边界。** H5 没有推送、系统文件选择、真实语音 / 视频通话；真实账号接入需要真机验证与 Phase 1 的桥升级。详见 `ARCHITECTURE.md` 第 10–11 节。

## 设计 / 素材许可

- 界面与代码：本项目产物。
- 拉丁字体 [Geist / Geist Mono](https://fonts.google.com/specimen/Geist)（SIL OFL 1.1；许可在 `assets/fonts/OFL-Geist.txt`）。
- 中文子集字体 Noto Sans SC（SIL OFL 1.1；见 `assets/fonts/OFL-NotoSansSC.txt`）。子集只包含界面使用的汉字，回退到系统中文。
- 图标为项目内联 SVG（自绘线性图标），没有引入图标库或第三方插画；头像为姓名首字母色块，无外部图片。

## 许可 / 声明

这是设计与原型仓库。`whatsapp-rust` 及其相关项目有各自许可；WhatsApp 是 Meta 的商标。Ctomall AI 不是 WhatsApp / Meta 官方产品，也不代表其认可。生产使用前请完成服务条款、数据保护与账号风险的法律评估。
