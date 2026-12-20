# v0.8.17-compose QA（UI Motion · NAV-03 再点回顶 / 回到顶部圆钮）

- 应用：`com.ctomall.ai` / code 51 / `0.8.17-compose`；APK **33,703,136 bytes** / SHA-256 `d93ca6be18c70f5133555fd057131b65ba57eeb191733de662f9825536f3e51b`
- QA 设备：**`emulator-5560`**（同一 `whaleness-clean` AVD 的隔离只读实例）；原因：本轮 QA 首次在 5558 运行时，并行任务安装了 `com.ctomall.waweb`（0.1.0-webproto，00:13:28）并占据前台，导致 QA 读到它的界面、`com.ctomall.ai` 没有 pid（不是候选崩溃；crash buffer 为空）。为隔离干扰改用 5560，5558 归并行任务、不再使用。
- 脚本：`tools/qa-whatsapp-ios-v0817.ps1`（36 断言；截图 770–788）；执行 `-Serial emulator-5560 -ForwardPort 18790 -Fresh`。
- 上一版 latest：v0.8.16 code50。

## 1. 改动（ui-motion NAV-03 · 再点回顶，库外推导）

- 公开索引/摘要只有“再点回顶”名称与概述，完整提示词在视频内；本轮参数为实现推导，非原视频提示词。
- `IosChatsHome`：`derivedStateOf { firstVisibleItemIndex > 0 || firstVisibleItemScrollOffset > 0 }` 控制回顶按钮可见；`rememberCoroutineScope` + `listState.animateScrollToItem(0)` 回顶，`LocalIosMotionScale == 0f` 时 `scrollToItem(0)` 瞬时。
- Shell：新增 `homeScrollTopTick`；再次点击 Dock 当前“聊天”（或从更新页点回聊天）时 `tick+1`，首页 `LaunchedEffect(scrollTopTick)` 回顶。
- 按钮：`IosCircleButton(Icons.Filled.ArrowUpward, "回到顶部", background=IosInk, tint=IosBackground, size=40)`，对齐 `BottomEnd`，`navigationBarsPadding`，`end=18dp / bottom=104dp`，位于 Dock 上方右侧，不遮 AI 按钮。
- 仅新增回顶 affordance 与滚动动作；不改列表数据/排序/筛选/Dock 五栏/线程页。

## 2. 专项验证（长列表 mock，5558/5560 同一 AVD，正式 QA 前）

- 使用 `tools/mock-bridge.mjs 8788 long` + `adb reverse tcp:8788`，17 个 QA 长列表会话：
  - 初始在顶部：无“回到顶部”按钮。
  - 下滑后出现：`content-desc="回到顶部"`，bounds `[949,1980][1015,2046]`；截图 761。
  - 点圆钮：`afterButtonTap_topVisible=true`、`topButtonGone=true`；截图 762。
  - 滚动后等 Dock 恢复完整标签，再点 Dock“聊天”：`beforeDockRetap_button=true、chatLabel=true` → `afterDockRetap_topVisible=true`。
  - `animator_duration_scale=0`：点圆钮后 0.7 秒内 `animator0_topVisibleInstantly=true`（瞬时回顶）。
  - 录屏：`docs/motion/696-scroll-to-top-demo.mp4`。
- 这些是 v0.8.17 预览的真实长列表手测；不是仅截图推断。

## 3. 常规 QA（5560）

- **36/36 passed**，无 FATAL（pid 2622）；截图 `screenshots/770…788-apk-v0817-ios-*.png`（20 张含 773a/b）。
- 覆盖首页/筛选/更多/搜索、线程/输入/queued/重试/移除、状态入口、通话/联系人/我、设置、桥接、AI 审阅（设置 + Dock 中央）、升级/旧版诊断、新聊天。
- 首次在 5558 的失败为并行 `waweb` 干扰，不是功能失败；隔离 5560 一次通过。
- 发布后追加矩阵（见 [QA-A11Y-MATRIX-V0817.md](QA-A11Y-MATRIX-V0817.md)）：独立 `glassx-smoke`/5564 上 font_scale 1.3、animator=0、系统深色三组各 **36/36** 无 FATAL；截图见 `docs/a11y-eval/{font13,dark,anim0}-v0817/`。未重跑性能/TalkBack。

## 4. 边界

- 按钮在滚动离顶时出现；回顶后消失；不影响筛选与未读状态。
- 快速连续点击/回顶动画中被手动拖动时的中断行为未做专门压测；`animateScrollToItem` 默认可被新滚动取消。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在；v1.0.0 暂缓。

## 5. 发布后 OTA 实测

2026-12-21 v0.8.17 发布后在隔离的 **5560** 上用**官方 v0.8.16 APK (code50)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.16-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.17-compose / 当前 0.8.16-compose · code 50」、v0.8.17 再点回顶说明与「一键升级」；截图 [790](../screenshots/790-apk-v0817-ota-0816-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [791](../screenshots/791-apk-v0817-ota-0816-installer.png) → 点 Update → 安装为 code51 [792](../screenshots/792-apk-v0817-ota-0816-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.17-compose · code 51`、`latest: 0.8.17-compose · code 51`；截图 [793](../screenshots/793-apk-v0817-ota-0816-after.png)。
5. `dumpsys package`：`versionCode=51 minSdk=26 targetSdk=35`、`versionName=0.8.17-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。
