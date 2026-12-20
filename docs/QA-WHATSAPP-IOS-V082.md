# v0.8.2-compose QA（大字体 / TalkBack / 减弱动效）

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420，SwiftShader）
- 应用：`com.ctomall.ai` / code 36 / `0.8.2-compose`
- 主脚本：[`tools/qa-whatsapp-ios-v082.ps1`](../tools/qa-whatsapp-ios-v082.ps1)（UTF-8 BOM；版本断言 `0.8.2-compose · code 36`）
- 5554 linked 实例未重装/未清数据；本轮未发新版本前只使用 5558。

## 1. 正常字体：35/35

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v082.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

结果 **35 assertions passed**，无 FATAL。截图 `screenshots/280…297-apk-v082-*.png`：

280 首页（初始化） · 281 筛选动作表 · 282 更多动作表 · 283a/283b 搜索空/结果 · 284 线程 · 285 未读筛选 · 286 输入态 · 287 待发 · 288 待发对话框 · 289 更新 · 290 通话 · 291 联系人 · 292 设置 · 293 关联设备 · 294 AI 审阅 · 295 在线升级 · 296 旧版诊断 · 297 新聊天。

这组与 v0.8.1 的 35 条断言对应，覆盖进程/首页/搜索/筛选/线程/输入发送/待发重试/各 tab/设置/桥/AI/OTA/诊断/新聊天/无 FATAL。

## 2. 大字体：`font_scale=1.3` 35/35

```powershell
adb -s emulator-5558 shell settings put system font_scale 1.3
.\tools\qa-whatsapp-ios-v082.ps1 -Serial emulator-5558 -Fresh `
  -ScreenshotDir 'F:\wahtsapp-app\docs\a11y-eval\font13'
```

- **35/35 通过**，无 FATAL；同一脚本/断言，截图在 `docs/a11y-eval/font13/280…297-apk-v082-*.png`。
- v0.8.1 基线问题（修前）：`docs/a11y-eval/v081-font13-thread.png` 顶栏副标题被 44dp 胶囊裁切；`v081-font13-inbox.png` 底栏未读角标只见绿点。修后 `font13/284` 顶栏两行完整，`font13/280` 底栏「2」可见。
- 视觉抽查：筛选/更多动作表、搜索、线程、输入态（键盘上顶）、待发对话框、设置、关联设备、AI 审阅、在线升级、新聊天都未发现裁切；桥接页变长后可滚动。截图在 font13 目录，可用于人工复核。

## 3. 减弱动效：`animator_duration_scale=0` 35/35

```powershell
adb -s emulator-5558 shell settings put global animator_duration_scale 0.0
.\tools\qa-whatsapp-ios-v082.ps1 -Serial emulator-5558 -Fresh `
  -ScreenshotDir 'F:\wahtsapp-app\docs\a11y-eval\reduced-motion'
```

- **35/35 通过**，无 FATAL；截图 `docs/a11y-eval/reduced-motion/280…297-*.png`。
- 该设置 =0 时，`LocalIosMotionScale` 为 0：`AnimatedContent` 使用 `EnterTransition.None / ExitTransition.None`，底栏按压与输入栏 `animateContentSize` 用 `snap()`；设置由 `ON_RESUME` 重新读取。
- 限制：未做逐帧录屏测量；该结果证明代码路径可用且所有页面导航不被卡住，不量化具体帧耗时。`animator_duration_scale` 介于 0 与 1 的中间值未逐一截图；代码按比例缩放 300/260/180/160ms 并用 coerceAtLeast(1)。
- 运行后恢复 `font_scale=1.0`、`animator_duration_scale=1.0`，并通过 `settings delete secure enabled_accessibility_services` 关闭 TalkBack。

## 4. TalkBack 语义 / 服务 smoke

1. 正常字体状态下 `uiautomator dump` 存证：
   - `docs/a11y-eval/v082-home-tree.xml`：tab `selected=true` 的后代为 `聊天` + `2 条未读`；筛选 chip `checkable=true checked=true`（全部）/false（未读）；更多选项/新聊天/搜索/筛选都在。
   - `docs/a11y-eval/v082-thread-tree.xml`：返回聊天列表 / 视频通话 / 语音通话 / 已读 / 更多输入 / 贴纸 / 相机 / 语音消息；头像初始字「阿」已不在语义树，只有姓名「阿哲」。
2. 打开 AVD 预装 **TalkBack 16.0.0.738667889**（`settings put secure enabled_accessibility_services com.google.android.marvin.talkback/.TalkBackService`），在通知权限弹窗点 Allow；`dumpsys accessibility` 记录 `Bound services: …TalkBack` → `docs/a11y-eval/talkback-service.txt`。
3. 截屏 `docs/a11y-eval/talkback-enabled.png` 显示返回按钮绿色 TalkBack 焦点框；单击「视频通话」后 `talkback-video-focus.png` 的焦点在「通话尚未接入」提示上，logcat 出现 TalkBack `SpeechControllerImpl` 的音频焦点请求。
4. 关闭 TalkBack（`accessibility_enabled=0`）并恢复字体/动效设置。

**边界**：这不是逐句语音朗读的听写验收；未通过 TalkBack 手势完整遍历所有 35 步或人工听全场。只验证了服务绑定、语义树、焦点框与一个按钮触发提示。完整逐句验收仍需真实设备/人工。

## 5. 发布后 OTA 实测

2026-12-20 发布后在同一 5558 AVD 上用**官方 v0.8.1 APK**（code34）实测 GitHub latest：

1. 安装官方 `release/CtomallAI-v0.8.1-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.2-compose / 当前 0.8.1-compose · code 34」、`0.8.2-compose · code 36 · 33686752 bytes`、SHA-256 前缀 `8b2f7be8…` 与 4 条用户向更新摘要（无 Markdown 原文）；截图 [300](../screenshots/300-apk-v082-ota-081-available.png)。
3. 点「一键升级」→ 下载 → SHA-256 校验 → 打开 Android 系统安装器；系统安装器显示 Update，截图 [301](../screenshots/301-apk-v082-ota-081-installer.png)。点 Update 后系统完成安装（`App installed.`），截图 [302](../screenshots/302-apk-v082-ota-081-installed.png)。
4. 点 Open → 等首页 → 进入在线升级页：`已是最新版本`、`当前 0.8.2-compose · code 36`、`latest: 0.8.2-compose · code 36`；截图 [303](../screenshots/303-apk-v082-ota-081-after.png)。
5. `dumpsys package`：`versionCode=36 minSdk=26 targetSdk=35`、`versionName=0.8.2-compose`。之后 logcat 最近 3000 行无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`；`update.json` latest 与本地版本/大小/SHA 一致。

说明：本次干净路径 appops 已允许，没有重复 v0.8.1 已实测的「首次未知来源授权 → 返回自动刷新」分支；该 UI 代码未改，v0.8.1 QA 244–249 是原分支证据。

## 6. 未覆盖 / 边界

- 未测 `font_scale` 1.5 / 2.0、平板、横屏、超长姓名/消息；仅 1080×2400 density420。
- TalkBack 未逐句听写；未测开关动效时的全部过渡形态；触感反馈开关未量化。
- Haze2 仍在 `glass2-eval` 分支等待硬件 GPU 性能复测，本版不含 Haze2；Haze2 撤回记录见 `docs/V0.9.0-HAZE2-ROLLBACK.md`。
- 性能基线仍是 v0.8.1；本版新增设置读取与语义/布局，未重新跑 perf 脚本；后续 perf-optimize 重测。
- 真实账号、真实发送/ACK/重连仍需用户明确授权；QA 使用 seed；AI 仍为 QA Mock 模型验证。
