# v0.8.8-compose QA（修复用户标记：真实联系人名称 + 编辑态输入栏）

- 设备：`emulator-5558`（只读 AVD，Android 16 x86_64，1080×2400，density 420，SwiftShader）
- 应用：`com.ctomall.ai` / code 42 / `0.8.8-compose`；APK **33,686,748 bytes** / SHA-256 `b395c316567c166038f63f7ff0e54768475a214bf6c0181cfec0e640f8057f16`
- 功能脚本：[`tools/qa-whatsapp-ios-v088.ps1`](../tools/qa-whatsapp-ios-v088.ps1)（版本断言 0.8.8/code42；截图 460–477）
- 上一版：v0.8.7 code41（发送未确认状态）。

## 1. 用户截图标记的问题与修复

### ① 顶栏把真实联系人显示成 `+61496147103902` 号码

**根因**：glassbridge 0.2.0 在重启/升级后 `/api/chats` 对 `61496147103902@lid` 返回 `name:null`。v0.8.6 曾回退为 `+lid数字`，但 `@lid` 是不透明标识，并不是电话号码；而且原生 `glass.db` 当前的 `chats.name` 已被清空/污染。

**修复（客户端，只读/本地记忆）**：

- 新增 `ChatNameMemory`（SharedPreferences `compose_chat_names`）：
  - 每次成功从桥拿到**可信名称**（非 `null`/空白/“null”/通用回退；`@lid` 的 `+纯数字` 也拒绝）就按 JID 记住；
  - 以后桥返回空名，先用本地记忆，不再被一次 null 覆盖。
  - 若记忆为空，只读扫描本应用私有 `glass.db-wal` 的历史页：按 SQLite record 的 JID/name serial type 精确取出同一 JID 的旧名称，**优先最早存活的有效名称**（本机历史为 `ctomall-well`；之后原生曾错误写成另一个会话的 `Ctomall`，更后清空）。
  - 只读取文件，不写原生 DB、不改 WhatsApp 数据、不联网；找不到时显示“未命名会话”，不再显示伪电话号码。
- `iosValidChatName` / `iosReadableChatName`：`@lid` 空名回退“未命名会话”，不再 `+lid数字`。
- 5554 实测：升级 v0.8.8 后首页与线程顶栏都恢复显示 **ctomall-well**；`compose_chat_names.xml` 写入 `61496147103902@lid → ctomall-well`，另一个真实会话仍为 `Ctomall`。未发送任何新消息。

**限制**：恢复依赖旧名称仍在本机 WAL/名称记忆中；如果 WAL 已被完全 checkpoint 且旧版本已覆盖缓存，则无法凭空恢复，只能显示通用标题；原生桥本身仍返回 null（未改 `.so`）。

### ② 编辑态输入栏出现白色矩形、空草稿显示绿色发送箭头、最后一条消息被输入栏截住

- **白色矩形**：隔离实验确认是 Haze 在 `BasicTextField` 编辑态的子层绘制问题（关闭 Haze 即消失）。修复：`IosComposerGlass` 的 `.iosGlass(..., blurEnabled = !showEditor)`——**编辑态走滚动快路径的实色 fallback + sheen/edge，不创建 HazeEffect/阴影；非编辑态仍保持原 Haze 玻璃**。深色色板仍沿用 `fallbackTint.color`。
- **编辑占位**：`BasicTextField` 增加 decorationBox，空草稿也显示“输入消息”，不再像空白输入区。
- **右侧按钮**：编辑态空草稿显示绿色麦克风；输入文字后切换为绿色发送箭头（QA 验证）；发送中显示进度圈。
- **列表位置**：线程滚动 `LaunchedEffect` 增加 `composerEditing` 与 `WindowInsets.ime.getBottom()` 两个 key；输入框聚焦/键盘尺寸变化后延迟 220ms 滚到最新项。实测键盘稳定后最后一条“测试 20:16”完整显示在输入栏上方。
- 以上不改变发送/回执语义：发送仍先 `POST /api/send`，20 秒无回写仍变“未确认送达”；原生发送阻塞仍在（v1.0.0 暂缓）。

## 2. 最终 APK QA（5558）：35/35

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v088.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **35 assertions passed**，无 FATAL。
- 截图 `screenshots/460…477-apk-v088-ios-*.png`：460 首页 · 461 筛选 · 462 更多 · 463a/b 搜索 · 464 线程 · 465 未读 · **466 输入态（新：无白块、发送箭头正常）** · 467 待发 · 468 待发对话框 · 469 更新 · 470 通话 · 471 联系人 · 472 设置 · 473 关联设备 · 474 AI 审阅 · 475 在线升级 · 476 旧版诊断 · 477 新聊天。
- 失败路径仍验：`not connected` → queued 琥珀气泡 → attempts 0→1 → 移除消失；输入后发送按钮替换麦克风通过。
- v0.8.5 上 font13/anim0/dark 各 35/35 未在本版重跑（本轮改名称记忆与输入栏编辑态；语义/动效/整体布局未改）。性能证据仍为 v0.8.5（滚动主路径未改；输入栏编辑态少一层 Haze，不宣称性能提升）。未测真机 GPU/耗电、Android 8–11、字号 1.5–2.0、TalkBack 逐句。

## 3. 真实账号验证（5554，已有用户授权，保留数据，无新发送）

- `adb install -r release/CtomallAI-v0.8.8-compose.apk` Success；未清数据、未调用 `/api/send`；14–18 秒重新 linked/open；5 会话、真实测试会话 9 条历史仍在（1 条旧 `unconfirmed` 测试项仍显示未确认）。
- 首页、线程顶栏：**ctomall-well**（不再 `+61496147103902`）。头像缩写 `CT`。
- 点输入框：占位“输入消息”+ 绿色麦克风；无白色矩形；键盘展开后列表滚到最新；私有对比截图 `%TEMP%\ctomall-real-account\v088-fixed-focus2.png`（未入库）。
- 原生 `/api/chats` 对 `61496147103902@lid` 仍返回 `name:null`；恢复完全由客户端名称记忆/WAL 只读完成。没有修改原生 `.so`；`glassbridge 0.2.0` 的 `/api/session/send` 404、`/api/send`、`/api/quote` 无回写阻塞仍在。

## 4. 发布后 OTA 实测

2026-12-20 v0.8.8 发布后在 5558 上用**官方 v0.8.7 APK (code41)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.7-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.8-compose / 当前 0.8.7-compose · code 41」、v0.8.8 修复说明与「一键升级」；截图 [480](../screenshots/480-apk-v088-ota-087-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [481](../screenshots/481-apk-v088-ota-087-installer.png) → 点 Update → 安装为 code42 [482](../screenshots/482-apk-v088-ota-087-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.8-compose · code 42`、`latest: 0.8.8-compose · code 42`；截图 [483](../screenshots/483-apk-v088-ota-087-after.png)。
5. `dumpsys package`：`versionCode=42 minSdk=26 targetSdk=35`、`versionName=0.8.8-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。
