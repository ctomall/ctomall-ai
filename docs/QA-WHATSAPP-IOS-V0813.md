# v0.8.13-compose QA（首页整体视觉改版）

- 应用：`com.ctomall.ai` / code 47 / `0.8.13-compose`；APK **33,703,140 bytes** / SHA-256 `c5125f34de1795107471cf9a5162ea2bbe4bd202abd7addd4157110fdb43ba7e`
- 设备：`emulator-5558`（QA AVD）；5554 保持 v0.8.12 linked/open，不参与本轮。
- 脚本：`tools/qa-whatsapp-ios-v0813.ps1`（36 断言；截图 630–648）。
- 上一版 latest：v0.8.12 code46。

## 1. 设计改版内容

- 首页：柔和竖向渐变 + 右上冷绿/左侧暖色径向光晕背景（`iosHomeBackdrop`）。
- 标题“聊天”23sp Bold；顶部“更多”保持灰色圆底，右侧新聊天保持绿色圆钮。
- 搜索栏：白玻璃胶囊（圆角 22dp、细描边），右侧绿色 `✨ AI` 胶囊；文案 `weight+maxLines+Ellipsis` 防大字体挤压。
- 筛选：选中项黑白胶囊（全部黑底白字），未选中半透明浅底+细描边；筛选计数胶囊同步浅玻璃。
- 提示卡：圆角 18dp、细描边、闪光图标、加粗文字、右侧胶囊按钮（线程页 QA 提示条同步）。
- 底部 Dock：宽 84%、白→浅雾纵向渐变、10dp 软阴影；图标 25dp；中央 AI 按钮橙色渐变，保持 56dp/上浮 13dp。
- 保留既有功能：Dock 五栏与 AI 入口、浅色 chrome 顶栏/输入栏、名称记忆、未读/seed 语义、暗色模式。

## 2. 验收（按用户要求只做一次常规 QA，不跑三组矩阵）

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v0813.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **36/36 passed**，无 FATAL；截图 `screenshots/630…648-apk-v0813-ios-*.png`（20 张，含 633a/b）。
- 覆盖：首页/筛选/更多/搜索、线程与输入/queued/重试/移除、状态入口、通话/联系人/我 tab、设置、桥接页、AI 审阅（设置入口 + Dock 中央 AI 按钮）、升级/旧版诊断/新聊天。
- 设计预览冒烟：未读/全部筛选、进线程、AI 按钮打开审阅均通过；`font_scale 1.3` 截图（`screenshots/623-apk-v0813-design-preview-font13.png`）确认搜索栏/Dock/提示卡无溢出。
- **未重跑** font13/animator=0/深色三组完整矩阵、性能基准、真机 TalkBack（按用户要求避免设计轮次重复全套 QA；v0.8.12 矩阵与 v0.8.5 性能数据仍为上一版参考）。
- 5554 未安装本轮候选，仍是 v0.8.12；未发送任何消息。

## 3. 已知边界

- 本次只改视觉样式与提示卡按钮实现（`TextButton` → 胶囊 `Surface(onClick)`）；功能逻辑未动。
- 设计取舍：黑白选中筛选、光晕背景、渐变 Dock/AI 按钮均为有意改动；如用户觉得过强可在下一版调整。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在；v1.0.0 继续暂缓。

## 4. 发布后 OTA 实测

2026-12-20 v0.8.13 发布后在 5558 上用**官方 v0.8.12 APK (code46)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.12-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.13-compose / 当前 0.8.12-compose · code 46」、v0.8.13 首页视觉说明与「一键升级」；截图 [650](../screenshots/650-apk-v0813-ota-0812-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [651](../screenshots/651-apk-v0813-ota-0812-installer.png) → 点 Update → 安装为 code47 [652](../screenshots/652-apk-v0813-ota-0812-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.13-compose · code 47`、`latest: 0.8.13-compose · code 47`；截图 [653](../screenshots/653-apk-v0813-ota-0812-after.png)。
5. `dumpsys package`：`versionCode=47 minSdk=26 targetSdk=35`、`versionName=0.8.13-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。
