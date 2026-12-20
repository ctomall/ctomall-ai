# v0.8.12-compose QA（真实账号重连后多会话同名污染修复）

- 应用：`com.ctomall.ai` / code 46 / `0.8.12-compose`；APK **33,703,140 bytes** / SHA-256 `9ecf9ea23cfc5b789a0b7debb2d42e73fe8fccb27cf8f40f4a713cb72a59c3df`
- QA AVD：`emulator-5558`；真实账号：`emulator-5554`（`pocket2`，保留数据）
- 功能脚本：[`tools/qa-whatsapp-ios-v0812.ps1`](../tools/qa-whatsapp-ios-v0812.ps1)（版本断言 0.8.12/code46；截图 590–608）
- 上一版：v0.8.11 code45（Dock 重设计）。

## 1. 真实账号发现的问题

第 14 轮将 5554 的异常模拟器进程（`pocket2`，原进程已运行约 2 天且 system_server 多次崩溃/System UI ANR、基带 OUT_OF_SERVICE）**保留 AVD 数据冷重启**后恢复：
- 网络 2 秒就绪；App 启动 17 秒后 `linked=true/status=open`、`net=tcp ok 198.18.0.13:443`。
- 当前 6 会话/19 条（重启恢复期间实际收到新的真实群/消息；此前为 5/18；未由本轮发送新消息）。
- 但 `/api/chats` 把 3 个非电话会话（两个 `@lid`、一个新 `@g.us`）都返回为同一名称 **`Ctomall`**；首页三个真实会话全部显示 `Ctomall`，之前恢复出的 `ctomall-well` 消失。
- 原因：`ChatNameMemory.apply` 对任何“看似有效”的 wire name 直接覆盖偏好记忆；v0.8.8 的 WAL 恢复只在 wire 为空/null 时触发。只读 WAL 中 `ctomall-well` 仍出现 **5 次**（`Ctomall` 105 次），说明旧名仍存于 WAL 页面，只是被重复 wire name 覆盖。
- 新增的真实群名称 `Ctomall` 可能是真实群名；本轮只把“同一非电话名称同时在多个 JID 上出现”视为歧义，不假定单一项一定错误。

## 2. 修复（v0.8.12）

`compose-preview/app/src/main/java/com/ctomall/ai/compose/ChatNames.kt`：
1. 先对全部会话收集 wire name（`plausibleName`），统计非 `@s.whatsapp.net` JID 的同名次数。
2. 若某非电话 JID 的 wire name 与其它非电话 JID **重复**（>1）→ 视为桥接歧义：
   - 若本地已记住一个**不同且有效**的名称，保留旧名，不用重复 wire name 覆盖它；
   - 否则读取只读 `glass.db-wal`，用既有“最早存活记录”算法（不是最新/最高频）恢复一个不同名称；没有则保留 wire name。
3. 唯一 wire name 仍按原行为更新；`@s.whatsapp.net` 电话簿联系人不走重复启发式，避免误伤同名联系人。
4. 未改原生桥、未写原生 DB、未发送消息；只读应用私有 WAL 与偏好记忆。

## 3. 实测

### 5554 真实账号（保留数据安装 v0.8.12）
- 用 `adb install -r release/CtomallAI-v0.8.12-compose.apk`（未清数据、未 wipe），启动 15 秒内 `linked/open`、`net=tcp ok`。
- 首页 UI 节点显示：`ctomall-well`（61496…@lid）、`Ctomall`（90855…@lid）、`Ctomall`（新群 12036…@g.us）、`阿哲`、`妈妈`、`设计组` 均区分正确；v0.8.12 新 Dock（聊天/通话/AI 助手/联系人/我）与 AI 助手 desc 仍在。
- `compose_chat_names.xml`：61496…@lid → `ctomall-well`（已恢复并写回）；其余两个 Ctomall 会话保留 wire name（WAL 未给出不同名称）。
- **重启持久性复核**：force-stop 后重新启动 App，14 秒重新 `linked/open`、net=tcp ok；首页仍有 `ctomall-well` + 2 个 `Ctomall` + AI 助手 desc；偏好文件仍包含 `ctomall-well`。此时 `/api/session` 的 messages 从 19 变为 20（期间真实新入站 1 条；本轮未发送任何消息）。
- 安装后未发送新消息；6 会话保留；versionCode=46；CPU load 0.77（模拟器恢复健康）。实拍 `%TEMP%\ctomall-real-account\v0812-5554-home.png` 含真实消息，未入库。

### 5558 功能 QA
```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v0812.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```
- **36/36 passed**，无 FATAL；截图 `screenshots/590…608-apk-v0812-ios-*.png`（Dock 五栏/AI 中央按钮/状态入口/设置/升级/诊断等全部沿用 v0.8.11）。
- 未改 Dock/顶栏/输入栏布局；仅改 `ChatNameMemory` 名称选择与版本号。
- **追加验证矩阵**（见 [QA-A11Y-MATRIX-V0812.md](QA-A11Y-MATRIX-V0812.md)）：font_scale 1.3、animator=0、系统深色三组各 **36/36**，无 FATAL；三套截图在 `docs/a11y-eval/{font13,anim0,dark}-v0812/`；另存 Dock UI XML 语义审计（选中项 focusable+selected、其余 clickable、AI 助手 desc、未读角标 desc）。未重跑性能基准（仅名称记忆/语义审计，无性能相关改动）。

## 4. 发布后 OTA 实测

2026-12-20 v0.8.12 发布后在 5558 上用**官方 v0.8.11 APK (code45)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.11-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.12-compose / 当前 0.8.11-compose · code 45」、v0.8.12 名称污染修复说明与「一键升级」；截图 [610](../screenshots/610-apk-v0812-ota-0811-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [611](../screenshots/611-apk-v0812-ota-0811-installer.png) → 点 Update → 安装为 code46 [612](../screenshots/612-apk-v0812-ota-0811-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.12-compose · code 46`、`latest: 0.8.12-compose · code 46`；截图 [613](../screenshots/613-apk-v0812-ota-0811-after.png)。
5. `dumpsys package`：`versionCode=46 minSdk=26 targetSdk=35`、`versionName=0.8.12-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。

## 5. 边界

- 真实账号发送阻塞仍在（glassbridge 0.2.0：`/api/session/send` 404；`/api/send`、`/api/quote` 只回 ok 无回写/ACK）；本轮只修复名称显示，不改变发送/ACK 能力；v1.0.0 继续暂缓。
- 同一真实名称本就被多个不同会话合法使用时，保护的换名可能被保守保留；唯一名称仍会更新。新群真实名是否为 `Ctomall` 未独立核实，本轮保留 wire name。
- 5554 冷重启（同一 AVD、无 wipe、无 snapshot load/save）已恢复网络/bridge；未清数据，实收 6 会话/19 条（恢复期间有新增真实消息）。
- 真机 GPU/耗电、Android 8–11、字号 1.5–2.0、完整 TalkBack 未验；Haze2 仍撤回。
