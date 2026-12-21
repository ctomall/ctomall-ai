# Ctomall AI · 当前状态 / 已发布（v1.15.1-compose，2026-12-21）

> 当前 latest：**v1.13.0-compose (code 79)**：/ui-motion 第三期——底部 Tab 内容切换过渡（AnimatedContent fadeIn/scaleIn + fadeOut，reduced-motion 瞬时；37/37 单测）；累计验收见 [QA-WHATSAPP-V110.md](QA-WHATSAPP-V110.md) … [QA-WHATSAPP-V1130.md](QA-WHATSAPP-V1130.md)。
> 上一版 v0.8.7（code 41）：发送未确认状态；v0.8.6：空名称回退；v0.8.5：滚动无 HazeEffect/阴影快路径；v0.8.4：滚动暂停 Haze；v0.8.3：Haze16/native IO；v0.8.2：大字体/TalkBack/减弱动效。
> `5554`：用户明确授权后，保留数据从 v0.5.0 linked=true 升级到 v0.8.8；未清数据/未删除会话；真实发送阻塞，客户端把无回写的 ok 标为“未确认送达”；真实名称通过本地记忆/WAL 恢复为 `ctomall-well`。

> **v0.9.0-compose Haze2 Glass 是撤回候选，不是 latest**：在 SwiftShader AVD 上首次启动 `Skipped 350–372 frames`（~5.8s）并有 ANR 记录（v0.8.1 为 109 frames/1.8s；去掉 hazeGlass 后 65 frames）；已通过 revert 恢复 main 为 v0.8.1，GitHub v0.9.0-compose 标为 pre-release；当前 latest 为 v0.8.8。完整证据与重试门槛见 [V0.9.0-HAZE2-ROLLBACK.md](V0.9.0-HAZE2-ROLLBACK.md)，原型在 `glass2-eval` 分支。

## 性能基线（2026-12-20，v0.8.1）

两轮 `tools/perf-whatsapp-ios-v081.ps1` 实测（5558 SwiftShader AVD）：启动 TotalTime 1.6–1.8s、108–136 skipped frames、0 ANR；长列表 12 swipes 160–170 帧、20.8–22.6 FPS、59.4–60.6% Janky、p95 73–77ms、p99 150ms；滚动后 PSS 73,896–75,696 KB、RSS 175,664–177,612 KB。耗电无法用本 AVD 电池统计可靠测量（unplug 后仍 Discharge 0 mAh），留待真机。

Haze2 重试最低门槛（不差于基线）：0 ANR；每次启动 skipped ≤180、最长 Davey ≤3000ms、warm median ≤2500ms；长列表 FPS ≥18、Janky ≤65%、p95 ≤100ms、p99 ≤200ms、滚动后 PSS ≤90,000KB。**这是防回归门槛，不是流畅目标**。详见 [PERF-BASELINE-V081.md](PERF-BASELINE-V081.md) 与 `docs/perf/` 原始 JSON/gfxinfo/meminfo。

## 当前最新发布

- **v1.15.1-compose (code 87)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.15.1-compose.apk` · **69,522,042 bytes** · SHA-256 `7f2815306701616620070d847c329da337e4a653e911738b4c461c574f22cbb2`
- GitHub Release：`v1.15.1-compose`（非 pre-release，latest）；`update.json` = versionCode 87 / versionName 1.15.1-compose / size 69522042 / SHA `7f281530…cbb2`。
- 改动：Demo WAV 语音 fixture（DemoVoiceNote 纯 Kotlin 生成 + DemoVoiceNoteTest）；proto 运行时实测播放/正在播放…/完成自动恢复、无 FATAL；单测 41/41；不新增 ui-motion。
- 待验证：真实 Wupp 语音下载/播放、真实出站/回执、真实群资料/号码查询、已登录 release 发起 OTA 仍待 5554 重新扫码；本轮 release 安装 v1.15.1 成功。

### v1.15.1 追加运行时验收（Round 27）
- proto Demo：长按自己消息 👍 表情反应 → 气泡出现 `👍`；再次长按菜单显示 `取消 👍 / 撤回 / 编辑 / 删除（仅本地）` → 点取消后 👍 消失；点 `删除（仅本地）` 后该消息从列表消失；无 FATAL；测后卸载 proto，release 保持 v1.15.1。真实 Wupp 反应/撤回事件与远端语义仍待重新扫码。

### v1.15.1 追加运行时验收（编辑保存，Round 28）
- proto Demo Maya 会话：长按自己消息→编辑→EditText 追加 `edit at runtime saved`→保存→气泡文本真实更新为新文本、无 FATAL；测后卸载 proto，release 保持 v1.15.1。真实 Wupp editMessage/MESSAGE_EDIT 对端语义仍待重新扫码。

### v1.15.1 追加运行时验收（会话操作 chips，Round 29）
- proto Demo Maya 会话：初始 `取消置顶 / 免打扰 / 归档`；点免打扰→`取消免打扰`；点归档→`取消归档`；无 FATAL；测后卸载 proto，release 保持 v1.15.1。真实会话说操作仍以 v1.6.x 实测为准，本次为 Demo 纯 UI 回归。

- **v1.15.0-compose (code 86)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.15.0-compose.apk` · **69,522,042 bytes** · SHA-256 `77ad524b8c6e1f23439cc43a39fc0b72f59445c9e70dbaa205c7b0cb8d77f51d`
- GitHub Release：`v1.15.0-compose`（非 pre-release，latest）；`update.json` = versionCode 86 / versionName 1.15.0-compose / size 69522042 / SHA `77ad524b…f51d`。
- 改动：出站文件保留并显示原始文件名（OpenableColumns.DISPLAY_NAME→Store fileName→MessageBubble `📎 文件名`；Wupp 本地 fileName）；proto 运行时实测 `📎 runtime-note.txt` + `📄 文件` + Read、无 FATAL，截图 screenshots/v150-demo-doc-name.png；单测 40/40；不新增 ui-motion。
- 待验证：真实 Wupp 附件发送/服务端回执、语音播放、真实 OTA 仍待 5554 重新扫码；本轮 release 安装 v1.15.0 成功。

### v1.15.0 追加：更新下载尝试（Round 21，未完成）
- proto 更新页真实检查到 `1.15.0-compose` → 点 `下载并安装 1.15.0-compose` → 按钮显示 `正在下载更新… / 正在下载并校验…` 并禁用；约 155s 后仍未完成，无失败文案/无 FATAL、未出现安装器或权限页；停止等待并卸载 proto。**下载完成/校验/安装器/OTA 仍未验**，如实记录不声称通过。

### v1.15.0 追加：更新下载重试（Round 22，下载+校验+权限页已验）
- proto 点 `下载并安装 1.15.0-compose` → `正在下载更新…`；约 105–120s 后真实进入系统 `com.android.settings.spa.SpaActivity` 的 `Install unknown apps / Allow from this source` 页面（代码路径推断：下载完成且大小/SHA-256 校验通过、canInstall=false 才会跳转）。未授权、未进入 PackageInstaller；测后卸载 proto，release 保持 v1.15.0。截图 `screenshots/v150-proto-unknown-sources.png`。**系统安装器/覆盖安装/应用内 OTA 完整闭环仍未验**。

### v1.15.0 追加：系统安装器确认页（Round 23；取消未安装）
- appops 预授权 proto 安装权限后重试下载：约 135s 后进入系统 `PackageInstallerActivity`，真实显示 `Ctomall AI` / `Do you want to update this app?` / `Cancel` / `Update`，截图 `screenshots/v150-proto-installer.png`；按 Back 取消、卸载 proto，release 保持 v1.15.0。**下载+校验+安装器确认页已验证；未执行最终安装/覆盖/重启，OTA 完成态仍未验**。

### v1.15.0 追加：安装器实际完成（Round 24）
- proto 更新流程点击 `Update` → 系统 `App installed.` / `Done` / `Open`（截图 `screenshots/v150-proto-installed.png`）；`com.ctomall.ai` lastUpdateTime=2026-12-21 15:34:50、versionName=1.15.0-compose；`Open` 启动 release 显示 fresh QR（数据保留）；测后卸载 proto。验证了下载+校验+权限+PackageInstaller 确认+替换安装+启动；为 proto 发起的同版本同签名覆盖，跨版本升级/已登录 release 内发起的完整 OTA 场景仍未验证。

### v1.15.0 追加：跨版本 OTA 1.14.4→1.15.0 实测通过（Round 25）
- `adb install -r -d` 将 release 降至 1.14.4-compose（fresh QR 数据无损）；proto 发起更新下载（约 180s）→系统确认页点 Update→`PackageInstaller` `InstallSuccess`：`App installed. / Done / Open`；dumpsys：versionName=1.15.0-compose、lastUpdateTime=2026-12-21 15:40:56；卸载 proto 后启动 release 显示 fresh QR，数据保留。跨版本真实 OTA 全流程通过（proto 发起）；已登录 release 自身发起的 OTA 与真实 Wupp E2E 仍待重新扫码。

- **v1.14.4-compose (code 85)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.14.4-compose.apk` · **69,522,046 bytes** · SHA-256 `3aac32916c419cd370df34971eb9579d273bb7abe56728c8a1419f338179784b`
- GitHub Release：`v1.14.4-compose`（非 pre-release，latest）；`update.json` = versionCode 85 / versionName 1.14.4-compose / size 69522046 / SHA `3aac3291…784b`。
- 改动：DemoWhatsAppBridge.verifyPhoneNumbers 确定性结果；proto 运行时实测 StartChatSheet 号码查询结果 `15551234567 · 在 WhatsApp · Demo on WhatsApp`、无 FATAL，截图 screenshots/v144-demo-phone-query.png；单测 40/40；不新增 ui-motion。
- 待验证：真实 Wupp 号码查询/联系人同步、真实出站/回执、语音播放、真实 OTA 仍待 5554 重新扫码；本轮 release 安装 v1.14.4 成功。

### v1.14.4 追加运行时验收（更新页真实联网检查，Round 19）
- proto Demo → 底栏 `更新` → UpdatesPane 显示自动检查发现 `1.14.4-compose` → 点 `检查更新`（真实请求 GitHub latest update.json）→ UI 真实显示 `发现新版本 1.14.4-compose`、线上 release notes、`下载并安装 1.14.4-compose`，无 FATAL；截图 `screenshots/v144-demo-update-check.png`。
- 未点击下载/安装；真实下载校验/系统安装器/应用内 OTA 全链路仍未实测；测后卸载 proto，release 保持 v1.14.4。

- **v1.14.3-compose (code 84)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.14.3-compose.apk` · **69,522,046 bytes** · SHA-256 `3601c1c4f6aff39e1d34017ce7e451d0a602a4abe1fce569845632262d74e163`
- GitHub Release：`v1.14.3-compose`（非 pre-release，latest）；`update.json` = versionCode 84 / versionName 1.14.3-compose / size 69522046 / SHA `3601c1c4…e163`。
- 改动：DemoWhatsAppBridge.sendMedia 接受并异步 Sent→Delivered→Read；proto 运行时实测选图/caption/草稿清空/`Read` ticks/无 FATAL，截图 screenshots/v143-demo-outgoing-image.png；单测 40/40；不新增 ui-motion。
- 待验证：真实 Wupp 发送/回执、own_echo、文档选择器、语音播放、真实 OTA 仍待 5554 重新扫码；本轮 release 安装 v1.14.3 成功并恢复前台。

### v1.14.3 追加运行时验收（Document 文件选择器，Round 17）
- proto 在 5554 Demo Maya 会话：Attach → `Document` → 系统 DocumentsUI（`com.google.android.documentsui.picker.PickActivity`）列出并选中测试 `runtime-note.txt`（30 B TXT）→ 返回后气泡真实显示 `📄 文件`（bounds [961,2128][1112,2190]）、状态 ticks content-desc `Read`、EditText 空、无 FATAL；截图 `screenshots/v143-demo-document.png`（Demo 固定会话 + 测试 TXT）。
- 测后已卸载 proto、删除测试 TXT，release 保持 v1.14.3。Document 面板入口、系统文件选择、复制 cache、Store DOCUMENT 归类、事件状态链均真实运行通过；真实 Wupp 附件发送/服务端回执仍待重新扫码。

- **v1.14.2-compose (code 83)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.14.2-compose.apk` · **69,522,046 bytes** · SHA-256 `6c5963013ac594143b4cf15f75434bcb65a62cd9b056d3d29f3042f1e401eb14`
- GitHub Release：`v1.14.2-compose`（非 pre-release，latest）；`update.json` = versionCode 83 / versionName 1.14.2-compose / size 69522046 / SHA `6c596301…eb14`。
- 改动：DemoWhatsAppBridge.fetchGroupSummary 返回 Demo 群确定性成员（Demo-only）；proto 运行时实测群资料面板（Design Crew 5 成员/2 管理员、姓名+JID+管理员 badge）无 FATAL，截图 screenshots/v142-demo-group-info.png；单测 40/40；不新增 ui-motion。
- 待验证：真实 Wupp 群资料/成员姓名、真实出站/媒体/语音/附件/OTA 仍待 5554 重新扫码；本轮 release 安装 v1.14.2 成功保持 fresh QR。

- **v1.14.1-compose (code 82)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.14.1-compose.apk` · **69,522,042 bytes** · SHA-256 `bf93797184f27e67c04607c154aa53cec1f896494a1f88b933a674b35d91be57`
- GitHub Release：`v1.14.1-compose`（非 pre-release，latest）；`update.json` = versionCode 82 / versionName 1.14.1-compose / size 69522042 / SHA `bf937971…be57`。
- 改动：附件草稿 caption 随图片/文件发送；Wupp onMessage own_echo 去重（pendingServerToLocal 命中乐观气泡跳过）；新单测→40/40；不新增 ui-motion。
- 待验证：5554 仍未重配停 fresh QR → caption/own_echo 去重、应用内 OTA 及此前全部真实协议/媒体/动画/UI 运行时均待重配后补测；本轮仅 release/单测/aapt2/adb install -r。

### Demo(proto) 运行时验收（2026-12-21 14:4x–14:5x）
- 独立 `-Pproto=true` 包 `com.ctomall.waweb` 在 5554 与 release 并存安装并实测：底部导航 **聊天/更新/设置** 真实显示（uiautomator bounds）；点击切换 UpdatesPane（版本/自动检查提示/检查更新）、SettingsPane（版本/桥/联系人同步/自动更新/隐私/关于）正常、无 FATAL；Demo Maya Chen 会话长按菜单（Reply/Copy/👍 表情反应/撤回/编辑/删除仅本地）、点 👍 出现反应、编辑弹窗（预填文本/保存/取消）、撤回后气泡 `此消息已撤回` 均真实运行通过。测后已卸载 proto，release v1.14.1 保持、MainActivity 前台，未触碰 release 数据。
- 证据：[QA-WHATSAPP-V1150-DEMO-RUNTIME.md](QA-WHATSAPP-V1150-DEMO-RUNTIME.md)、`screenshots/v1150-proto-bottom-nav.png`（Demo 固定数据）。**边界**：DemoWhatsAppBridge 不等于真实 WhatsApp 协议；真实出站/入站、媒体下载/发送、语音、群资料/姓名、真实 OTA 仍未验，待重新扫码。

- **v1.14.0-compose (code 81)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.14.0-compose.apk` · **69,522,042 bytes** · SHA-256 `281050fdb862f5694338ef2dbf1df967148b0c8f6ca9d16b2c07721483db1169`
- GitHub Release：`v1.14.0-compose`（非 pre-release，latest）；`update.json` = versionCode 81 / versionName 1.14.0-compose / size 69522042 / SHA `281050fd…1169`。
- 改动：附件（文件/文档）发送——附件“文件”→GetContent("*/*")→copyPickedFileToCache→Store.sendMedia 归类 DOCUMENT/`📄 文件`→Wupp sendMediaMessage；新单测→39/39；不新增 ui-motion。
- 待验证：5554 仍未重配停 fresh QR → 文件选择/真实附件发送、应用内 OTA 及此前全部真实协议/媒体/动画/UI 运行时均待重配后补测；本轮仅 release/单测/aapt2/adb install -r。

- **v1.13.1-compose (code 80)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.13.1-compose.apk` · **69,505,658 bytes** · SHA-256 `51c49289b1f38cde9408ff1c84a5737aa14b90825ec35e4e95a031ad9c7386c9`
- GitHub Release：`v1.13.1-compose`（非 pre-release，latest）；`update.json` = versionCode 80 / versionName 1.13.1-compose / size 69505658 / SHA `51c49289…86c9`。
- 改动：群成员名称解析接桥（parseParticipantNamesJson、Bridge.resolveParticipantNames→Wupp resolveParticipantNamesJson、Store 富化、GroupInfoSheet 姓名+JID）；单测 38/38；不新增 ui-motion。
- 待验证：5554 仍未重配停 fresh QR → 真实姓名解析、应用内 OTA 及此前全部真实协议/媒体/动画/UI 运行时均待重配后补测；本轮仅 release/单测/aapt2/adb install -r。

- **v1.13.0-compose (code 79)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.13.0-compose.apk` · **69,505,658 bytes** · SHA-256 `0f4a842eb017e55503770908a7d159072f96b19f187077e3db814a45c5a92671`
- GitHub Release：`v1.13.0-compose`（非 pre-release，latest）；`update.json` = versionCode 79 / versionName 1.13.0-compose / size 69505658 / SHA `0f4a842e…2671`。
- 改动：/ui-motion 第三期 底部 Tab 内容切换（AnimatedContent fadeIn 220ms + scaleIn 0.985→1 / fadeOut 120ms；LocalReduceMotion→tween(0)）；MotionTest 参数预算断言→37/37；不新增桥功能。
- 待验证：5554 仍未重配停 fresh QR → 内容切换动效运行时、应用内 OTA 及此前全部真实协议/媒体/动画/UI 运行时均待重配后补测；本轮仅 release/单测/aapt2/adb install -r。
- 限制：运行时视觉/60fps/连续点击未验；既有未验/环境项如实保留。

- **v1.12.1-compose (code 78)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.12.1-compose.apk` · **69,505,654 bytes** · SHA-256 `ce67ec744fd8720f9f7a7592e89aa0e4d919d89171ef26bb72978349b713ee46`
- GitHub Release：`v1.12.1-compose`（非 pre-release，latest）；`update.json` = versionCode 78 / versionName 1.12.1-compose / size 69505654 / SHA `ce67ec74…ee46`。
- 改动：isAudioMediaType；ChatScreen MediaPlayer 播放/停止/完成/切会话释放/失败 Snackbar；气泡 `播放语音[ · Ns]`⇄`正在播放…`；单测 36/36；不新增 ui-motion。
- 待验证：5554 仍未重配停 fresh QR → 真实语音播放、应用内 OTA 及此前 v1.7–v1.12.0 真实协议/媒体/动画/UI 运行时均待重配后补测；本轮仅 release/单测/aapt2/adb install -r。
- 限制：无进度/拖动/波形/倍速；无语音录制/发送；既有未验/环境项如实保留。

- **v1.12.0-compose (code 77)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.12.0-compose.apk` · **69,505,658 bytes** · SHA-256 `94453e51de99397dbd92d8ca9fb4b873f2612d2d0bc8b2354ecbc07a36209f36`
- GitHub Release：`v1.12.0-compose`（非 pre-release，latest）；`update.json` = versionCode 77 / versionName 1.12.0-compose / size 69505658 / SHA `94453e51…9f36`。
- 改动：出站图片发送：附件“照片”→系统 GetContent 选图→复制 cache→Store.sendMedia 乐观缩略图气泡→Bridge.sendMedia→Wupp Whatsbridge.sendMediaMessage + serverId↔localId 映射持久化 + Sent 事件；失败 Failed；总单测 36/36。
- 待验证：5554 仍未重配停 fresh QR → 系统选图/真实 sendMediaMessage、应用内 OTA、v1.11.x 底栏/群资料运行时、v1.10 Reaction Pop、v1.7-v1.9 真实协议均待重配后补测；本轮 adb install -r 验证 v1.12.0 → versionName=1.12.0-compose、Link 页 fresh QR ImageView、FGS isForeground=true。
- 限制：仅图片；无压缩/质量/预览/caption UI；相机/语音/文件等未实现；旧数据未加密/环境项如实保留。

- **v1.11.1-compose (code 76)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.11.1-compose.apk` · **69,505,658 bytes** · SHA-256 `c03917cd017a7553f385df79e5e261f34adc6b3839fa801188fa0c6356ddc94e`
- GitHub Release：`v1.11.1-compose`（非 pre-release，latest）；`update.json` = versionCode 76 / versionName 1.11.1-compose / size 69505658 / SHA `c03917cd…c94e`。
- 改动：Store groupSummary/loading/error + load/clear；ChatActionStrip 群聊“群资料” chip → GroupInfoSheet（群名/成员数/管理员数/简介/成员JID前60/错误重试/关闭）；WebClientStoreTest 群资料测试→35/35。
- 待验证：5554 仍未重配停 fresh QR → 群资料运行时/真实 getGroupInfoJson、底部导航/更新设置页/Bottom Tab Pop、Reaction Pop、应用内 OTA、此前真实协议/媒体/联系人/消息操作均待重配后补测；本轮仅 release/单测/aapt2/adb install -r。
- 剩余限制：成员仅显示 JID 前60位；真实协议未验；媒体出站发送/语音播放未做；旧数据未加密；环境项如实保留。

- **v1.11.0-compose (code 75)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.11.0-compose.apk` · **69,505,658 bytes** · SHA-256 `bee18c1992ab66b18fb222440be99428d89a37de6f66533f5262145c187e046e`
- GitHub Release：`v1.11.0-compose`（非 pre-release，latest）；`update.json` = versionCode 75 / versionName 1.11.0-compose / size 69505658 / SHA `bee18c19…046e`。
- 改动：HomeTab/WaBottomNav（聊天/更新/设置）；compact Column+底栏（聊天打开隐藏）；UpdatesPane 检查/下载/安装；SettingsPane 版本/桥/同步联系人/自动更新/隐私/关于；宽屏 Rail 不变；MotionTokens NAV_* + Bottom Tab Pop（scale .92→1 spring 500/0.62 + alpha 200ms，LocalReduceMotion）；单测 34/34。
- 待验证：5554 未重配停 fresh QR → 底栏/更新页/设置页/Bottom Tab Pop 运行时、应用内 OTA 及此前 v1.7–v1.10 真实协议/动画均待重配后补测；本轮 adb install -r 验证 v1.11.0 → versionName=1.11.0-compose、Link 页 fresh QR ImageView、FGS isForeground=true。
- 剩余未实现/限制：底栏仅 compact；无页面切换动效；群资料 UI/新号码建会话/媒体出站发送/语音播放仍缺；旧数据未加密；环境项如实保留。

- **v1.10.0-compose (code 74)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.10.0-compose.apk` · **69,489,274 bytes** · SHA-256 `fa8a141a05a66447113249206a8d02fc928b9c3d54cfbc22affb84079e373b7b`
- GitHub Release：`v1.10.0-compose`（非 pre-release，latest）；`update.json` = versionCode 74 / versionName 1.10.0-compose / size 69489274 / SHA `fa8a141a…3b7b`。
- 改动：/ui-motion Reaction Pop（选型 CMT-01 推导，非原版提示词）；MotionTokens 外置；ReactionSummary 仅 graphicsLayer scale/alpha（180ms ease-out + spring 500/0.55）；LocalReduceMotion（animator scale 0→瞬时终态）；MotionTest 2 项→34/34。
- 待验证：5554 仍未重新扫码停 fresh QR → Reaction Pop 运行时视觉/连点/60fps、真实 reactions 触发、v1.10.0 应用内 OTA、v1.9.0 真实联系人调用、v1.8.0 真实媒体下载、v1.7.0 真实消息操作 E2E 均待重配后补测；本轮 adb install -r 验证 v1.10.0 → versionName=1.10.0-compose、Link 页 fresh QR ImageView、FGS isForeground=true。
- 剩余未实现/限制：原库其他动效（顶部消息横幅/撤销提示条/加载失败重试等）后续逐个验收；群资料 UI/新号建会话/媒体出站发送/语音播放仍缺；旧数据未加密；环境项如实保留。

- **v1.9.0-compose (code 73)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.9.0-compose.apk` · **69,489,274 bytes** · SHA-256 `f3f8551943aec62fe9fc4bedc1d308486b1ed6d57b46cfe482df4ce8c0f7eb88`
- GitHub Release：`v1.9.0-compose`（非 pre-release，latest）；`update.json` = versionCode 73 / versionName 1.9.0-compose / size 69489274 / SHA `f3f85519…eb88`。
- 改动：ContactRules 纯 Kotlin 解析号码查询/群资料；WhatsAppBridge.verifyPhoneNumbers/syncContacts/fetchGroupSummary→Wupp verifyNumbersOnWhatsApp/syncContactsAndAvatars/getGroupInfoJson；Store contactLookup/contactSyncing；StartChatSheet 手机号输入/查询结果/同步联系人；单测 32/32。
- 待验证：5554 未重新扫码仍停 fresh QR → 真实号码查询/同步/群资料、v1.9.0 应用内 OTA、v1.8.0 真实媒体下载、v1.7.0 真实消息操作 E2E 均待重配补测；本轮 adb install -r 验证 v1.9.0 → versionName=1.9.0-compose、Link 页 fresh QR ImageView、FGS isForeground=true。
- 剩余未实现/限制：群资料 UI 面板、新号码建会话、联系人同步 UI 刷新/30s 倒计时未做；媒体出站发送/语音播放未实现；旧协议 DB/seed/ring 未加密；通知权限/无定时唤醒/arm64 等环境项如实保留。

- **v1.8.0-compose (code 72)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.8.0-compose.apk` · **69,472,890 bytes** · SHA-256 `b890370d5da48ee9b9284797f1b4b27e646ac0b98c5e63e3034b5bbe694c35fc`
- GitHub Release：`v1.8.0-compose`（非 pre-release，latest）；`update.json` = versionCode 72 / versionName 1.8.0-compose / size 69472890 / SHA `b890370d…35fc`。
- 改动：媒体真实下载/展示 MVP：WhatsAppBridge.requestMediaDownload→Wupp 原生；消费 MEDIA_DOWNLOAD_STATUS/DOWNLOADED；WebMessage 媒体字段+加密持久化；气泡状态（下载中/失败原因/点按重试/点按下载）+ IMAGE/GIF/STICKER 本地缩略图；长按菜单下载/重试；单测 29/29。
- 待验证：5554 自 13:23 真实 401 注销后停在 fresh QR，用户尚未重新扫码 → 真实媒体下载/缩略图、v1.8.0 应用内 OTA、v1.7.0 真实消息操作 E2E 均待重配后补测。已用 adb install -r 安装 v1.8.0：versionName=1.8.0-compose、cache10 chats/57、mapping=1、ENGINE_READY→native QR len=250、Link 页 QR 渲染、FGS 运行。
- 剩余未实现/限制：出站媒体发送（sendMediaMessage/选图/语音录制）未做；语音播放未做；仅图片/贴纸缩略图；非图片无查看器；真实 MEDIA_* 事件未实测；旧协议 DB/seed/ring 未加密；通知权限/无定时唤醒/arm64 等环境项如实保留。

- **v1.7.1-compose (code 71)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v1.7.1-compose.apk` · **69,472,890 bytes** · SHA-256 `6f4fa01ba30a5ee591dbdbb08949d9229c37726d3aa3277d352824d7f0bc430e`
- GitHub Release：`v1.7.1-compose`（非 pre-release，latest）；`update.json` = versionCode 71 / versionName 1.7.1-compose / size 69472890 / SHA `6f4fa01b…430e`。
- v1.7.0（code70）：消息操作 👍/撤回/编辑（弹窗）/删除仅本地 + 原生 MESSAGE_EDIT/REVOKE/REACTION 消费 + 加密持久化；单测 27/27。
- v1.7.1（code71）：真实 LoggedOut 401 只以 BRIDGE_LOG 上报、未发 CONNECTION_STATE → linked 卡 true/UI 旧首页不出 QR；修复为检测 BRIDGE_LOG LoggedOut/Bot runner exited → emit Error+Disconnected → 自动 requestQr terminal 重置→fresh QR（一次；CONNECTED 重置；普通 runner exited 不自动重置）。
- 已验证：release 构建、单测 27/27、aapt2 code71；v1.7.1 `adb install -r` 同签名安装（旧版已切 Link 无更新入口，应用内 OTA 本版未测）。**真实 LoggedOut 401 自动恢复实测通过**：`LoggedOut 401 detected; auto-resetting…` → terminal reset → `ENGINE_READY` → `native event QR len=250`；UI 自动 Link 页 + QR ImageView + Refresh QR；新 wa_rust.db 4096B/companion config 294B，cache 16539B/映射 255B 保留。**5554 现在停在 fresh QR 页等待用户重新扫码；v1.7.0 真实消息操作端到端未完成（尝试发送 Not sent），待重配后复测（当前 27 单测 + Demo/UI 逻辑覆盖）。**
- 长期任务：前端↔协议桥逐步打通（v1.6.0→v1.9.0），后续 v1.7.0 消息操作/原生事件、v1.8.0 媒体真实下载/发送、v1.9.0 联系人/新聊天/群资料。
- 剩余未验/限制：5554 需重新扫码配对后复测真实消息操作/入站事件；删除仅本地；reaction 固定 👍；编辑/撤回无历史版本；通知权限被拒/force-stop 恢复；无 BOOT/WorkManager 定时唤醒；旧 seed/协议 DB/ring log 未加密；真实媒体仅占位；arm64/TalkBack 音频/真机性能环境限制；独立第三方客户端。

## v1.0.0 就绪状态（2026-12-20）

**v1.0.0 暂缓发布。** 用户已明确授权并在 5554 linked 实例上完成真实账号回归：保留数据 v0.5.0 code29 → v0.8.5 → 候选 → v0.8.6 → v0.8.7 code41；每次 14–18 秒重新 linked/open；5 个会话（2 真实 @lid + 3 既有 QA seed 假会话）与真实测试会话 9 条历史完整；旧版 UI 显示字面量 “null” → 显示 `+61…` 回退；v0.8.7 把无回写的 UI 测试气泡标为 **“未确认送达”**（可移除/再试）。**阻塞项**：真实 UI 发送、直接 `/api/send`、自发送只得到 `{"ok":true}`，`/api/messages` 不回写、无 ACK；`/api/session/send` 404。原生发送问题修复前不发布 v1.0.0。完整证据：[REAL-ACCOUNT-REGRESSION-2026-12-20.md](REAL-ACCOUNT-REGRESSION-2026-12-20.md)、[BRIDGE-SEND-INVESTIGATION-2026-12-20.md](BRIDGE-SEND-INVESTIGATION-2026-12-20.md)；门槛见 [V1.0.0-READINESS.md](V1.0.0-READINESS.md)。

**Round 11 原生桥取证**：`libglassbridge.so` 内嵌 UI 调用 `/api/session/send`，但当前 `.so` 对该路由返回 **404**；实际注册的 `/api/send` 与 `/api/quote` 都只返回 `{"ok":true}`、不回写消息。仅预编译库、无 `glassbridge` 原生源码，无法客户端修复；需原生源码/新 `.so`。证据见 [BRIDGE-SEND-INVESTIGATION-2026-12-20.md](BRIDGE-SEND-INVESTIGATION-2026-12-20.md)。v0.8.6 仍 latest；5554 保持 v0.8.6 linked/open，未清数据。

## v0.8.8（本轮）

- **修复用户截图标记**：① 顶栏真实联系人由 `+61496147103902` 恢复为 **ctomall-well**：`ChatNameMemory` 持久记忆可信名称，桥返回空名时只读扫描私有 `glass.db-wal` 历史页（SQLite serial type 精确匹配 JID/name，取最早有效名）；`@lid` 不再回退伪电话号码。② 编辑态输入栏 `blurEnabled=!showEditor` 走实色 fallback，消除 Haze 白块；空草稿显示占位“输入消息”+麦克风，输入后变发送箭头；线程滚动增加编辑/IME key，键盘展开后滚到最新消息。
- **验证**：5558 `qa-whatsapp-ios-v088.ps1 -Fresh` → **35/35**，无 FATAL（460–477）；**发布后 OTA 实测通过**：官方 v0.8.7 code41 → latest v0.8.8 code42 → 系统安装器 → 已是新版（480–483），无 App ANR/FATAL。5554 保留数据安装 v0.8.8（未发新消息），首页/线程顶栏 `ctomall-well`、编辑栏无白块、键盘弹出后最后一条消息完整可见；5 会话/9 历史仍保留。
- **边界**：名称恢复依赖旧名仍在名称记忆/WAL；WAL 全 checkpoint 且无旧缓存时只能显示“未命名会话”；原生发送阻塞不变（v1.0.0 暂缓）；未重跑 font13/anim0/dark、性能、真机等。

## v0.8.7（上一版）

- **发送未确认状态**：`OutboxStore.expireUnconfirmed`（20 秒无回写→`unconfirmed`），线程轮询每 2 秒检查；重试 `markSent/trackSent` 重置 `createdAt`；`reconcile` 仍能把后续回写从 unconfirmed 升级 delivered/read。
- **UI**：琥珀气泡“未确认送达 · 点击查看或移除”；对话框“发送未确认”说明 ok 不代表送达，提供再试一次/移除/关闭；queued 失败路径、退避、移除和 ACK 映射不变。
- **验证**：5558 `qa-whatsapp-ios-v087.ps1 -Fresh` → **35/35**，无 FATAL（430–447）；**发布后 OTA 实测通过**：官方 v0.8.6 code40 → latest v0.8.7 code41 → 系统安装器 → 已是新版（450–453），无 App ANR/FATAL。5554 保留数据安装 v0.8.7（未发新消息），旧 `sent` 无回写项自动变 `unconfirmed`，UI 文案与对话框验证通过；chats=5、真实测试会话 messages=9 未变。
- **边界**：仅客户端诚实性改进，不修复原生发送；v1.0.0 仍暂缓；原生阻塞证据见 BRIDGE-SEND-INVESTIGATION。

## v0.8.6（上一版）

- **空名称回退修复**：`iosReadableChatName(rawName, jid)` 处理 `null`/空白/`"null"`；数字 JID → `+号码`，群 → `未命名群聊`，否则本地部分/`未命名会话`。`BridgeApi.parseChat` 与 `PreviewCache.loadChats` 共用；`lastText:null` → `""`。仅改命名解析/缓存+版本号。
- **验证**：5558 `qa-whatsapp-ios-v086.ps1 -Fresh` → **35/35**，无 FATAL（400–417）。**发布后 OTA 实测通过**：官方 v0.8.5 code39 → latest v0.8.6 code40 → 系统安装器 → 已是新版（420–423），无 App ANR/FATAL。未重跑性能/大字体/减弱动效/暗色专项（v0.8.5 证据仍有效）。
- **真实账号（授权）**：5554 上 `name:null` 时 UI 不再显示 “null”，回退 `+61…` 可读号码；保留 5 会话/9 历史；relink 14–18 秒。**发送/ACK 阻塞**（原生 /api/send 无回写）→ v1.0.0 暂缓，v0.8.6 只作为客户端小补丁。
- **边界**：真实新入站消息/长时断网重连、真实 AI key、真机 GPU/耗电/旧 Android/字号 1.5–2.0/TalkBack 逐句听写未验证；Haze2 仍撤回。

## v0.8.5（上一版）

- **滚动快路径**：`iosGlass` 在 `blurEnabled=false`（首页滚动中）时不创建 `hazeEffect` 节点、不画 `shadow(2.dp)`；只 `clip + background(fallbackTint) + sheen + edge`。非滚动/其它页仍完整 Haze16 + shadow；v0.8.4 的 `collectLatest` 400ms 去抖 + 移除 `hazeSource(tabHaze)` 保持，停止 400ms 后恢复。
- **实测（三轮 expG/G2/final）**：长列表 Janky **34.63–36.62%**（v0.8.4 41.62–47.75%，v0.8.1 基线 59.41–60.62%），FPS **27.0–27.2**（v0.8.4 23.4–25.5），p50 38–40ms、p90 53ms、p95 53–61ms、p99 65–69ms。Jank≤40% 达成；FPS≥28 差约 1 FPS；仍未达 60fps。
- **启动（排除冷机 expG 首测）**：fresh skip 82–84、warm 79–88；fresh/warm maxDavey 1439–1650/≤1671ms；warm TotalTime 1459–1543ms；仍未达 skip≤60。
- **验证**：最终 APK `qa-whatsapp-ios-v085.ps1 -Fresh` → **35/35**，无 FATAL（370–387）；0 新 App ANR。**发布后 OTA 实测通过**：官方 v0.8.4 code38 → latest v0.8.5 → 系统安装器 → code39（390–393），无 ANR/FATAL。截图 `docs/perf/v085-final-scroll-paused.png` / `v085-final-scroll-settled.png`；未重跑 font13/anim0/TalkBack 专项（本轮只改滚动绘制分支）。
- **边界**：仅首页聊天列表；线程列表仍实时 Haze；滚动中底栏不实时模糊是性能取舍；SwiftShader 单 AVD/真机 GPU/耗电未测；Haze2 仍撤回。

## v0.8.4（上一版）

- **滚动感知 Haze 暂停**：`iosGlass(..., blurEnabled)`；`IosBottomTabBar` 接收开关；首页 `LazyListState.isScrollInProgress` + `collectLatest` 去抖 400ms；滚动开始即关闭底栏 Haze 模糊并移除 `hazeSource(tabHaze)`，停止 400ms 后恢复；离开首页/切 tab 重置。线程列表与其它页面仍实时 Haze。
- **实测（三轮）**：长列表 Janky **41.62–47.75%**（v0.8.3 52.05–57.23%，v0.8.1 59.41–60.62%），FPS **23.4–25.5**，p50 44–46ms、p90 61ms、p95 65ms、p99 125–150ms；接近 no-blur 下限（40.32%/24 FPS），仍未达 60fps。启动与 v0.8.3 同档（fresh/warm skip 85–105/79–102，maxDavey ≤1907/≤1853ms；warm TotalTime 有波动），未宣称本轮改善启动。无新 App ANR；/data/anr 单个旧 GMS ANR 与本 App 无关。
- **验证**：最终 APK `qa-whatsapp-ios-v084.ps1 -Fresh` → **35/35**，无 FATAL（340–357）；**发布后 OTA 实测通过**：官方 v0.8.3 code37 → latest v0.8.4 → 系统安装器 → code38（360–363），无 ANR/FATAL。滚动暂停/恢复截图 `docs/perf/v084-expF3-scroll-paused.png` / `v084-expF3-settled.png`。未重跑 font13/anim0/TalkBack 专项（逻辑未改）。
- **取舍/边界**：滚动中底栏暂停实时模糊（约 90% 不透明浅灰 fallback），停止后恢复；这是性能优先的刻意 UX 取舍，可回退 v0.8.3。只在首页长列表实现；真机 GPU/耗电未测；Haze2 仍撤回。

## v0.8.3（上一版）

- **Haze 成本收敛**：两套色板 `blurRadius 24→16dp`、`noiseFactor 0.035→0`；`hazeEffect { expandLayerBounds=false }`。保留 Haze1.7.3 真实模糊/sheen/edge；拒绝 inputScale0.75（更慢）、blur12（无额外改善）、关模糊（仅下限实验）。
- **native 加载去主线程**：两个 UI shell 自动启动用 `withContext(Dispatchers.IO)` 初始化 `WaNative`；BridgeService 的 StoreKey/native start 保持在后台线程；日志确认 `.so` 在工作线程加载。
- **性能结果（多轮 5558 SwiftShader）**：v0.8.1 基线 fresh/warm skip 108–114/109–136、maxDavey 1990/≤2322ms、长列表 59.41–60.62% Janky、20.8–22.6FPS；v0.8.3 fresh/warm skip **82–89/78–102**、maxDavey **1414–1611/≤1785ms**、长列表 **52.05–57.23% Janky、21.8–23.0FPS、p50 48–53ms、p99 133–200ms（波动）**。启动明确改善；长列表温和改善、仍远未流畅。
- **验证**：最终 APK `qa-whatsapp-ios-v083.ps1 -Fresh` → **35/35**，无 FATAL（310–327）；0 新 ANR。**发布后 OTA 实测通过**：官方 v0.8.2 code36 → latest v0.8.3 → 系统安装器 → code37（330–333），无 ANR/FATAL。实验矩阵/被拒绝方案/原始数据见 `docs/V0.8.3-PERF-OPTIMIZATION.md` 与 `docs/perf/v083-*`。未重跑 v0.8.2 的 font13/anim0/TalkBack 三组专项（逻辑未改）。
- **边界**：SwiftShader/单一 AVD 不代表真机 GPU；长列表优化继续，不能宣称已流畅；耗电仍待真机；Haze2 仍撤回。

## v0.8.2（上一版）

- **大字体**：线程顶栏 `heightIn(min=44/46dp)` + 内边距，`font_scale=1.3` 下副标题不裁切；未读角标 `heightIn(min=17/21dp)` + 显式行高 + 单行，底栏数字可见。修复前截图 `docs/a11y-eval/v081-font13-*.png`。
- **TalkBack**：底栏 `Role.Tab` + `selected`；未读角标「N 条未读」；会话行/动作表/设置行/图标按钮角色与描述；头像初始字从语义树移除；筛选 chip 可检查选择状态。证据 `docs/a11y-eval/v082-home-tree.xml`、`v082-thread-tree.xml`、`talkback-*.png`。
- **减弱动效**：读取系统 `ANIMATOR_DURATION_SCALE`（ON_RESUME 刷新），0 时转场 `Enter/ExitTransition.None`、按压/输入栏用 `snap()`；0<scale<1 按比例缩短转场。
- **验证**：正常字体 35/35（280–297）；font_scale 1.3 35/35（`docs/a11y-eval/font13/`）；animator_duration_scale=0 35/35（`docs/a11y-eval/reduced-motion/`）；TalkBack 16.0.0 已绑定并触发焦点框/按钮提示。**发布后 OTA 实测通过**：官方 v0.8.1 code34 → latest v0.8.2 → 系统安装器 → code36（300–303），无 ANR/FATAL。记录于 QA V082。
- **边界**：只验 1080×2400/420dpi、font_scale 1.3；未测 1.5/2.0、平板、逐句 TalkBack 听写、逐帧动效录屏。Haze2 仍撤回。

## v0.8.1（上一版）

- **OTA 更新摘要**：`iosOtaSummaryLines` 只取 notes 第一个 `##` 小节的列表项，去 Markdown / 去重复元数据（.apk、SHA-256、applicationId、GitHub Release）；每条 ≤150 字、最多 5 条，界面显示「更新摘要」圆点列表。不再直接显示 `m.notes.take(420)` 原始 Markdown。
- **首次授权返回**：`IosUpdateScreen` 新增 `canInstall` + `LocalLifecycleOwner` ON_RESUME 观察者；无权限时提示并跳到系统「安装未知应用」设置；下载并 SHA 校验的 APK 路径保留；返回后自动刷新，显示「安装权限已允许」，点「继续安装」直接拉起系统安装器、不重复下载。
- **保持**：GitHub latest 自动检查、一键升级（下载 → SHA-256/大小校验 → 系统安装器）、旧版诊断入口、系统暗色、页面转场、Haze 1.7.3、Inter、弹簧/触感、adjustResize 与发送即收起。
- **验证**：5558 上 light QA 35/35 无 FATAL（223–240）；aapt2 = code 34 / 0.8.1-compose / 签名同前。**OTA 实测通过**：官方 v0.8.0 → v0.8.1 一键升级（241–243）；QA-only code33 无权限→系统授权页→返回自动刷新→继续安装→code34（244–249）。详见 QA V081 文档。
- **边界**：一键升级仍必须由 Android 系统安装器确认；无 SF Pro/苹方/灵动岛/系统手势；Haze 1.7.3 无完整 AGSL 折射/色散；真实账号 v0.8.1 未重验（5554 未升级）；真实账号回归需用户明示授权。

## 长期路线（当前 timeline：tree-81d1cceb1b8d3020）

1. **已完成本轮**：v0.8.1 OTA 摘要 + 首次授权返回（实现/QA/发布/OTA 实测）。
2. **下一项**：Haze 2.x 真玻璃折射升级评估（隔离 worktree；Kotlin 2.4.21/Compose 1.13 风险；可行 → v0.9.0 视觉里程碑，否则 go/no-go 记录）。
3. **可访问性 / 动效**：font_scale 1.3 布局检查、TalkBack 语义、跟随系统 animator scale 减弱/关闭弹簧。
4. **性能与耗电**：冷启动、长列表 Haze 帧时间、内存/耗电基线，必要时低端机关闭/降模糊。
5. **真实账号端到端回归**：只有用户明确授权才可碰 linked 5554 或新配对；验证真实历史/接收/发送/ACK/断线重连，不与 QA Mock 混写。
6. **v1.0.0 就绪**：功能冻结、完整 QA/截图/边界、从上一版 GitHub latest 一键升级实测到 v1.0.0，发布 latest。

## 5554 / 模拟器

- 5554 仍是 **v0.5.0 linked=true / status=open**；最近一次查询 `/api/chats` 有 5 条（3 QA seed + 真实 `ctomall-well`、`Ctomall` 等），消息由外部真实活动增加，不是本会话发送。本轮未重装/未清数据/未升级它。
- 5558 只读 AVD 是 QA 环境（whaleness-clean，1080×2400）；5556 留给其他会话。QA 用 `/api/demo/seed` 和 QA Mock；5558 未扫码登录。
- 每版 QA 和截图均需区分 QA seed / QA Mock / 真实账号；不把 mock 结果说成真实 WhatsApp。

## 不要误读

- v0.8.1 已发布 latest；v0.8.0 / v0.7.1 等历史 Release 保留。`update.json` 与 latest 一致。
- 一键升级不能静默安装；首次未知来源授权的系统设置界面因 OEM 而异。
- 真实账号 v0.8.x 回归、真实 AI key、arm64 真机、Android 8–11、FPS/功耗未测。
