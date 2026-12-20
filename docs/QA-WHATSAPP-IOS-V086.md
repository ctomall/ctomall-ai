# v0.8.6-compose QA（真实账号回归修复：空聊天名可读回退）

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420，SwiftShader）
- 应用：`com.ctomall.ai` / code 40 / `0.8.6-compose`；APK **33,686,752 bytes** / SHA-256 `a78f255249d878fc3a61eade6164fc7ffd1a38159273775416b7ece44e0414f9`
- 功能脚本：[`tools/qa-whatsapp-ios-v086.ps1`](../tools/qa-whatsapp-ios-v086.ps1)（版本断言 0.8.6/code40；截图 400–417）
- 上一版：v0.8.5 code39（滚动无 HazeEffect/阴影快路径）；本轮只改聊天名称解析/缓存回退与版本号，未动性能、语义、布局、动效、OTA 逻辑。

## 1. 修复内容

真实账号在 5554 升级重启后，桥接 `/api/chats` 对其中一个真实会话返回 `name:null`；旧解析 `o.optString("name","").ifBlank{jid}` 得到字面量 `"null"`，UI 直接显示 **null** 聊天名。

- 新增 `iosReadableChatName(rawName, jid)`：`null` / 空 / 字面量 `"null"` 时回退；纯数字 JID → `+号码`；群组 → `未命名群聊`；否则取 JID 本地部分或 `未命名会话`。
- `BridgeApi.parseChat` 与 `PreviewCache.loadChats` 都用同一回退；`lastText:null` 也按空串处理，避免写入缓存/展示 "null"。
- 实测 5554 升级 v0.8.6：桥仍返回 `name:null`，但 UI 显示 `+61…` 可读号码，`literal null` 计数 0；5 个会话、真实测试会话 9 条历史全部保留。
- 详细真实账号回归与 `/api/send` 阻塞：[REAL-ACCOUNT-REGRESSION-2026-12-20.md](REAL-ACCOUNT-REGRESSION-2026-12-20.md)。

## 2. 功能 QA：35/35

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v086.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **35 assertions passed**，无 FATAL。
- 截图 `screenshots/400…417-apk-v086-ios-*.png`（400 首页 · 401 筛选 · 402 更多 · 403a/403b 搜索 · 404 线程 · 405 未读 · 406 输入态 · 407 待发 · 408 待发对话框 · 409 更新 · 410 通话 · 411 联系人 · 412 设置 · 413 关联设备 · 414 AI 审阅 · 415 在线升级 · 416 旧版诊断 · 417 新聊天）。
- 本轮仅在命名解析修改后跑正常字体/亮色 35 条；v0.8.5 最终 APK 上已重跑并保存的 `font13` / `animator0` / `dark` 三套 35/35 仍适用（v0.8.6 未改语义/布局/动效）。未重测性能；v0.8.5 三轮数据仍为性能证据。

## 3. 发布后 OTA 实测

2026-12-20 v0.8.6 发布后在 5558 上用**官方 v0.8.5 APK (code39)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.5-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.6-compose / 当前 0.8.5-compose · code 39」、v0.8.6 空名称修复说明与「一键升级」；截图 [420](../screenshots/420-apk-v086-ota-085-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [421](../screenshots/421-apk-v086-ota-085-installer.png) → 点 Update → 安装为 code40 [422](../screenshots/422-apk-v086-ota-085-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.6-compose · code 40`、`latest: 0.8.6-compose · code 40`；截图 [423](../screenshots/423-apk-v086-ota-085-after.png)。
5. `dumpsys package`：`versionCode=40 minSdk=26 targetSdk=35`、`versionName=0.8.6-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。

## 4. 边界 / v1 状态

- **v1.0.0 暂缓**：5554 真实账号回归已获用户授权并执行；历史/重连通过，但 `/api/send` 返回 `{"ok":true}` 后未回写 `/api/messages`，UI 停在“已交给桥”，发送/ACK 阻塞（v0.8.6 send 代码未改）。未发布 v1.0.0。
- 真实账号回归发现：两个真实会话均为 `@lid` JID；`ctomall-well` 的桥接显示名在重启后为 null（已由客户端回退修复，原生名未恢复）。5554 仍含 3 个旧 QA seed 假 JID 会话，不冒充真实消息。
- 真机 GPU/耗电、Android 8–11、字号 1.5–2.0、完整 TalkBack 语音验收仍未做；Haze2 仍撤回。
