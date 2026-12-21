# Ctomall AI v1.12.1-compose QA（已下载语音消息本地播放）

- 包：`com.ctomall.ai` · code **78** · `1.12.1-compose`
- APK：`release/CtomallAI-v1.12.1-compose.apk` · **69,505,654 bytes** · SHA-256 `ce67ec744fd8720f9f7a7592e89aa0e4d919d89171ef26bb72978349b713ee46`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.12.0-compose（code77）。

## 本版改动

- `MediaRules.kt`：新增 `isAudioMediaType(msgType)`（PTT/AUDIO）。
- `ChatScreen`：
  - Chat 内新增语音播放状态 `playingVoiceId` / `voicePlayer: MediaPlayer?`；`stopVoice()`（stop+release+清状态）；`toggleVoice(message)`：同一消息再点→停止；否则先停旧→`MediaPlayer().setDataSource(localPath)`→`prepare()`→`setOnCompletionListener`（release+清状态）→`start()`；异常→停止+Snackbar `无法播放语音：…`。
  - `DisposableEffect(chat.id)`：onDispose release 播放器，防止切换会话泄漏。
  - `MessageBubble` 对 `PTT/AUDIO 且 localPath != null` 显示可点击控件：`PlayArrow/Pause` 图标 + `播放语音[ · Ns]` ⇄ `正在播放…`；`contentDescription` 播放/暂停语音。
  - ThreadMessageRow/ChatScreen 传递 `isVoicePlaying/onToggleVoice`。
- 测试：`MediaPlaceholderTest.mediaRulesDistinguishDownloadableAndImageTypes` 增补 `isAudioMediaType(PTT/audio)=true, IMAGE=false`；总 **36/36**。
- 本版不新增 `/ui-motion` 动效；`versionCode 78 / 1.12.1-compose`。

## 验证
- release 构建成功；单测 36/36；aapt2 确认 code78 / 1.12.1-compose。
- 5554 仍停 fresh QR（未重配）→ 真实已下载语音播放/完成回调/切换会话释放未实机验证；本轮 `adb install -r` v1.12.1 → `Success`，`versionName=1.12.1-compose`、UI `Link Ctomall AI` + fresh QR ImageView、FGS `isForeground=true`；应用内 OTA 未测。
- 限制：仅本地已下载 PTT/AUDIO；无进度条/拖动/波形/倍速；无语音录制/发送；非已下载音频仍先走媒体下载；真实音频播放未实测；既有未验项延续。
