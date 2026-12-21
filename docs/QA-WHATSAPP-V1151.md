# Ctomall AI v1.15.1-compose QA（Demo 语音 fixture + 已下载语音播放运行时验收）

- 包：`com.ctomall.ai` · code **87** · `1.15.1-compose`
- APK：`release/CtomallAI-v1.15.1-compose.apk` · **69,522,042 bytes** · SHA-256 `7f2815306701616620070d847c329da337e4a653e911738b4c461c574f22cbb2`
- 上一版 latest：v1.15.0-compose（code86）；同 release 签名。

## 本版改动（Demo/预览桥 + 测试）
- 新增 `DemoVoiceNote.kt`：`demoVoiceNoteWavBytes(durationMs=1600, sampleRate=8000, frequencyHz=440.0)` 纯 Kotlin 生成 16-bit mono PCM WAV（RIFF header、软包络）；新增 `DemoVoiceNoteTest.wavHeaderAndPcmSizeAreValid`（RIFF/WAVE/data size=800*2/44+data/非零 PCM）；总 **41/41**。
- `DemoWhatsAppBridge` 构造增可选 `voiceNoteFile: File? = null`；init 若文件不存在则写入 WAV；`enterDemo` 传 `voicePath` 给 `DemoFixtures.messages`。
- `DemoFixtures.messages(now, voicePath: String? = null)`：voicePath 非空时在 Maya 会话末尾追加 PTT fixture（id `maya-voice-demo`、msgType PTT、mime audio/wav、durationSec=2、localPath=voicePath、mediaState=DOWNLOADED）。
- `WebViewModel`：Demo 分支构造 `DemoWhatsAppBridge(viewModelScope, File(application.cacheDir, "demo_voice_note.wav"))`；真实 Wupp 分支不变。
- 本版不新增 ui-motion；`versionCode 87 / 1.15.1-compose`。

## 运行时验收（proto v1.15.1 在 5554 与 release 并存；Demo fixtures）
- 安装 release v1.15.1 与 proto；Allow → Explore demo chats → 打开 `Maya Chen` → 底部出现语音消息控件：
  - before：`content-desc=[播放语音]` bounds [78,2069][132,2123]；text `播放语音 · 2s` bounds [147,2074][328,2119]
- 点击播放 → 约 0.6s 后 uiautomator：`content-desc=[暂停语音]`、text **`正在播放…`**（MediaPlayer 实际播放 1.6s WAV）
- 约 3.6s 后：`content-desc=[播放语音]`、text `播放语音 · 2s` → onCompletionListener 自动 release/清状态生效，UI 复原
- logcat 无 FATAL；测后卸载 proto、恢复 release v1.15.1。
- 边界：语音文件是 Demo 生成的 440Hz WAV；验证了本地 PTT/AUDIO 气泡播放按钮、MediaPlayer 播放/完成释放/UI 复原/无崩溃。真实 WhatsApp 语音下载（MEDIA_DOWNLOADED 写入 localPath）、真实音频格式与 OTA/协议 E2E 仍待 release 重新扫码；切会话释放/失败快照未单独运行验证。

### 追加：表情反应取消 + 删除（仅本地）运行时验收（同 v1.15.1，Round 27；不改代码）
- proto Demo Maya 会话，长按自己消息 `Absolutely. Same place as last time?`（bounds [420,954][1116,1005]，中心 768,980）：菜单真实显示 `Reply / Copy / 👍 表情反应 / 撤回 / 编辑 / 删除（仅本地）`。
- 点 `👍 表情反应` → 消息气泡底部出现 `👍`（bounds [420,948][477,1005]）；再次长按同一消息 → 菜单真实显示 **`取消 👍` / `撤回` / `编辑` / `删除（仅本地）`**（再次点按切换为取消）。
- 点 `取消 👍` → `👍` 节点消失（afterCancel=False）；再次长按 → 点 `删除（仅本地）` → 目标消息节点从列表消失（targetVisibleAfterDelete=False），无 FATAL。
- 测后卸载 proto、恢复 release v1.15.1。结论：Demo 桥下表情添加/取消切换、本地删除语义及 UI 刷新真实运行通过；真实 Wupp MESSAGE_REACTION 入站/出站、真实远端语义仍待重新扫码验证。

### 追加：编辑消息并保存运行时验收（同 v1.15.1，Round 28；不改代码）
- proto Demo Maya 会话，长按自己消息 `Absolutely. Same place as last time?` → 点 `编辑` → 弹窗 EditText 预填原文（bounds [177,1182][993,1350]）；聚焦后光标移末尾追加 ` edit at runtime saved` → EditText 文本变为 `Absolutely. Same place as last time? edit at runtime saved` → 点 `保存`。
- 保存后 uiautomator：气泡文本真实更新为 `Absolutely. Same place as last time? edit at runtime saved` bounds [208,894][1116,1005]；logcat 无 FATAL。（未观察到独立“已编辑”文案；仅验证文本更新/弹窗关闭无崩溃。）
- 测后卸载 proto、恢复 release v1.15.1。边界：Demo 桥下编辑保存/UI 刷新通过；真实 Wupp `editMessage`/MESSAGE_EDIT 对端语义仍待重新扫码。

### 追加：会话操作 chips 运行时验收（同 v1.15.1，Round 29；不改代码）
- proto Demo 打开 Maya 会话，ChatActionStrip 实际显示 `取消置顶 / 免打扰 / 归档`（Demo 固定数据 Maya 默认已置顶）。点 `免打扰` → chips 变为 `取消置顶 / 取消免打扰 / 归档`；点 `归档` → `取消置顶 / 取消免打扰 / 取消归档`；无 FATAL。未单独验证置顶切换（初始已是置顶态，未点 `取消置顶`）。测后卸载 proto，release 保持 v1.15.1。边界：Demo 桥下会话说 chip 文案/点击状态流转通过；真实 Wupp setPinned/setMuted/setArchived 与 CHAT_META_UPDATE 回写此前 v1.6.x 已实测，本次未重跑真实会话。
