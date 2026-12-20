# v0.8.11-compose QA（底部 Dock 重设计：白色胶囊五栏 + 中央橙色 AI 助手）

- 设备：`emulator-5558`（QA AVD，亮色 35→36 项）。
- 应用：`com.ctomall.ai` / code 45 / `0.8.11-compose`；APK **33,703,140 bytes** / SHA-256 `23e811d6d1e84bcb979cd60d4ae8c35e65407f766bce4bf912d4bf7ea549d4dd`
- 功能脚本：[`tools/qa-whatsapp-ios-v0811.ps1`](../tools/qa-whatsapp-ios-v0811.ps1)（版本断言 0.8.11/code45；截图 560–578）
- 上一版：v0.8.10 code44。

## 1. 新 Dock 设计（按用户参考图）

- **白色大圆角浮动胶囊**：`IosBottomTabBar` 使用固定浅色 chrome（不透明暖白 `#FCFCFA` + 8dp 软阴影 + 细白描边），不随系统深色模式变黑；与 v0.8.10 的顶栏/输入栏风格统一。
- **五栏等距、图标在上 / 文字在下**：
  1. `聊天`（`Icons.ChatBubbleOutline` / `Chat`，保留未读数字角标）
  2. `通话`（Call）
  3. **中央 `AI 助手`**：橙色圆形按钮（`#F6A94B`、56dp、上浮 13dp、白色 AutoAwesome 星芒图标、8dp 阴影、白色描边）；点击打开既有 AI 审阅页（`IosOverlay.AiReview`）
  4. `联系人`（People）
  5. `我`（Person 轮廓/填充）
- **选中态**：参考图风格——选中项图标和文字为黑色加粗，其余为中灰；不再使用旧的灰色小胶囊选中底。
- **原“更新”入口**：从 Dock 移出以容纳中央 AI；仍可从首页“我的状态”故事气泡进入 `updates`（状态页），在该页时 Dock 仍将“聊天”标为当前主项，返回键回聊天首页。
- 保留 `Role.Tab` + `selected` 语义、触感反馈、按压缩放（减弱动效时 snap）、未读角标“N 条未读”内容描述。

## 2. QA（5558）

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v0811.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **36 assertions passed**，无 FATAL。
- 新/改断言：
  - `白色胶囊五栏 Dock：聊天/通话/AI助手/联系人/我`（文字标签 + `AI 助手` 描述）
  - `状态入口：我的状态 + 空状态`（从首页“我的状态”进入更新页，不再从 Dock 点“更新”）
  - `通话` / `联系人` / `我` 通过 Dock 文字切换；设置页版本为 `0.8.11-compose · code 45`
  - **`Dock 中央 AI 助手打开 AI 审阅`**：点中央 AI 按钮 → 显示 `AI 审阅` / `你点头，才算数。`（截图 577）
- 截图 `screenshots/560…578-apk-v0811-ios-*.png`：560 首页(新 Dock) · 561 筛选 · 562 更多 · 563a/b 搜索 · 564 线程 · 565 未读 · 566 输入态 · 567 待发 · 568 对话 · 569 更新/状态(从故事进入) · 570 通话 · 571 联系人 · 572 设置 · 573 关联设备 · 574 AI 审阅(设置入口) · 575 升级 · 576 旧版诊断 · 577 AI 审阅(中央 AI Dock) · 578 新聊天。
- 测试健壮性：首次打开线程偶发在异步加载前读取 UI，脚本在“线程原文来自 /api/messages”前增加 `Wait-Text "周五的票买好了" 10`；预热后重跑 36/36 稳定通过。这是测试等待修复，不是功能变更。
- 发送失败/queued/重试/移除、seed 语义、主聊天/搜索/升级等既有 35 项流程仍通过。
- 未重跑 font13/anim0/dark/性能：本轮只改 Dock 的布局/配色/选中态与入口映射。

## 3. 边界 / 影响

- **入口变化**：Dock 不再有“更新”图标；“更新”仍可从首页“我的状态”进入，设置里的“更新、缓存与诊断”仍在。
- Dock 固定浅色 chrome（深色模式也白胶囊）；参考图的“Meditate/Sleep/Progress”等占位文案按本应用功能替换为通话/联系人/我；中央橙色按钮为 AI 助手。
- 5554 真机回归状态（如实记录）：v0.8.11 安装后 5554 的 Android system_server 多次重启并短暂出现 “System UI isn't responding”；随后执行**不清数据的 `adb reboot`**，重启成功（boot=1、亮色、包仍是 v0.8.11 code45、forward 18788 已恢复），启动 App 后 bridge 仍是 `linked=true/status=idle`、`net=dns: failed...`（系统默认网络未恢复），所以 **5554 真实账号最终未通过本轮验收**，Dock 最终视觉/功能证据来自 5558 QA 截图 560/577。未发送新消息、未清数据；此环境问题与本轮 UI 改动无关，需另行恢复 5554 网络后再复核。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在；v1.0.0 暂缓。
- 发布后 OTA 待补。

## 4. 发布后 OTA 实测

2026-12-20 v0.8.11 发布后在 5558 上用**官方 v0.8.10 APK (code44)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.10-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.11-compose / 当前 0.8.10-compose · code 44」、v0.8.11 Dock 说明与「一键升级」；截图 [580](../screenshots/580-apk-v0811-ota-0810-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [581](../screenshots/581-apk-v0811-ota-0810-installer.png) → 点 Update → 安装为 code45 [582](../screenshots/582-apk-v0811-ota-0810-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.11-compose · code 45`、`latest: 0.8.11-compose · code 45`；截图 [583](../screenshots/583-apk-v0811-ota-0810-after.png)。
5. `dumpsys package`：`versionCode=45 minSdk=26 targetSdk=35`、`versionName=0.8.11-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。
