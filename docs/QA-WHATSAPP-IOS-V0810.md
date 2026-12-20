# v0.8.10-compose QA（修复深色模式下顶栏和输入栏变黑）

- 设备：`emulator-5554`（已授权真实账号，保留数据，无新发送）与 `emulator-5558`（QA AVD）
- 应用：`com.ctomall.ai` / code 44 / `0.8.10-compose`；APK **33,703,136 bytes** / SHA-256 `10a21db93546518f721ce52a3001feb9c6fa242f49aeff32876e64c0562a6025`
- 功能脚本：[`tools/qa-whatsapp-ios-v0810.ps1`](../tools/qa-whatsapp-ios-v0810.ps1)（版本断言 0.8.10/code44；亮色截图 530–547；深色截图在同名脚本的 `-ScreenshotDir docs/a11y-eval/dark-v0810`）
- 上一版：v0.8.9 code43。

## 1. 问题与根因

用户报告“顶栏和输入栏黑色”。检查：
- 5554 亮色模式下两栏是浅灰玻璃，正常。
- 在 5554 切到系统深色模式后，线程顶栏与输入栏确实为近纯黑（`IosDarkPalette` 的 `haze.tints=0x521A201C` / `fallbackTint=0xE61B211D`）；消息区本身也为暗色。用户看到的是深色玻璃色板，不是偶发渲染坏块。

## 2. 修复

- 线程顶栏（返回胶囊、主信息胶囊、视频/语音胶囊）与输入栏在**局部** `CompositionLocalProvider(LocalIosPalette provides IosLightPalette)` 内渲染：文字、图标、占位、Haze fallback 全部取浅色色板。
- 顶栏与输入栏的 `iosGlass(...)` 关闭 Haze 特效（`blurEnabled=false`），改用浅色实底 fallback `0xE6F7F5EF` + sheen + edge，保证在亮/暗系统主题下都是稳定的浅色 frosted chrome，不再受 Haze 在 `BasicTextField` 下产生白块或深色模式下变黑的影响。
- 消息区、底部 tab 等其它区域仍使用系统色板：深色模式下消息区保持深色，只有线程顶栏/输入栏为浅色浮层。
- 顶栏内容（头像、联系人名、IANA 时区 + UTC、国家 + 时间）、编辑态占位/麦克风/发送箭头、键盘弹出滚底逻辑均保持 v0.8.9 行为。

## 3. 实测

### 5554 真实账号（深色模式）
- 系统 `cmd uimode night yes`，安装 v0.8.10 保留数据，未发新消息。
- 打开 `ctomall-well` 线程：顶栏为**浅色胶囊**（CT 头像、`ctomall-well`、`Asia/Shanghai · UTC+8`、`中国 20:54`），返回/视频/通话为浅色圆形/胶囊；输入栏为浅色胶囊；消息区/键盘为深色。
- 点击输入框：浅色编辑态输入栏，占位“输入消息”、麦克风、无白块；最后一条消息可见。截图存 `%TEMP%\ctomall-real-account\v0810-dark-topbar.png` / `v0810-dark-focus.png`（未入库）。
- 5554 已恢复亮色（night no）并保持 linked/open。

### 5558 功能 QA
- **亮色**：`qa-whatsapp-ios-v0810.ps1 -Fresh` → **35/35**，无 FATAL（`screenshots/530…547-apk-v0810-ios-*.png`）。
- **系统深色**：`cmd uimode night yes`，`-Fresh -ScreenshotDir docs/a11y-eval/dark-v0810` → **35/35**，无 FATAL（`docs/a11y-eval/dark-v0810/530…547-*.png`，19 文件）。
  - 第一次冷启动深色运行在断言 16 “线程原文来自 /api/messages” 处超时失败；当时屏幕实际已有完整原文。预热后同构建重跑 35/35 通过；是冷启动时序抖动，不是内容缺失（记录在此，未隐藏）。
- 深色证据截图：`docs/a11y-eval/dark-v0810/534-apk-v0810-ios-thread.png`（顶栏/输入栏浅色，消息区深色）、`.../536-apk-v0810-ios-composer-typing.png`（编辑态浅色输入栏、发送箭头、无白块、最后一条消息在上方）。
- 发送失败/queued/重试/移除路径、seed 语义、顶栏按钮描述均保持通过；未重跑性能/font13/anim0（本轮只改顶栏与输入栏配色/玻璃开关；v0.8.5 性能数据仍为参考）。

## 4. 发布后 OTA 实测

2026-12-20 v0.8.10 发布后在 5558 上用**官方 v0.8.9 APK (code43)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.9-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.10-compose / 当前 0.8.9-compose · code 43」、v0.8.10 深色修复说明与「一键升级」；截图 [550](../screenshots/550-apk-v0810-ota-089-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [551](../screenshots/551-apk-v0810-ota-089-installer.png) → 点 Update → 安装为 code44 [552](../screenshots/552-apk-v0810-ota-089-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.10-compose · code 44`、`latest: 0.8.10-compose · code 44`；截图 [553](../screenshots/553-apk-v0810-ota-089-after.png)。
5. `dumpsys package`：`versionCode=44 minSdk=26 targetSdk=35`、`versionName=0.8.10-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。

## 5. 边界

- 原生 `glassbridge 0.2.0` 发送阻塞仍在（`/api/session/send` 404；`/api/send`、`/api/quote` ok 无回写）；v1.0.0 继续暂缓。本轮未发送真实消息。
- 本轮将顶栏/输入栏固定为浅色 chrome 是刻意设计取舍（深色模式下消息区仍深色）；若未来希望深色模式两栏也用深色玻璃，应单独设计可在真机验证的深色 chrome，而不是回退近纯黑。
- 头像为本地 initials；时区为号码国家默认时区；真机 GPU/耗电、Android 8–11、字号 1.5–2.0、完整 TalkBack 未验。
