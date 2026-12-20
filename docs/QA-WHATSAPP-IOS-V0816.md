# v0.8.16-compose QA（滚动性能修复：回退全屏渐变底，Dock 滚动快路径）

- 应用：`com.ctomall.ai` / code 50 / `0.8.16-compose`；APK **33,703,140 bytes** / SHA-256 `72d108ae593cc34ce6361efa340697284a96c0656b7e00f6703d549c27017e15`
- QA 设备：`emulator-5558`；5554 发布前保持 v0.8.15 linked/open。
- QA 脚本：`tools/qa-whatsapp-ios-v0816.ps1`（36 断言；截图 730–748）。
- 上一版 latest：v0.8.15 code49。

## 1. 为什么做性能修复

同一 5558 SwiftShader AVD，用 `tools/perf-whatsapp-ios-v0815.ps1`（沿用 v0.8.5 方法：fresh+3 warm 启动、长列表 12 swipes gfxinfo）测 v0.8.15：

| 变体 | Jank | FPS | p50/p90/p95/p99 ms | 说明 |
|---|---:|---:|---|---|
| v0.8.5 基线（历史） | 34.63% | 27.0 | 38/53/57/69 | 旧 Dock、纯色底、滚动无 Haze/阴影 |
| v0.8.15 首测（冷机） | 94.74% | 9.2 | 89/150/150/200 | 刚开机 |
| **v0.8.15 暖机复测** | **84.21%** | **16.8** | 69/85/101/150 | 官方包，同日复测（`docs/perf/v0815-warm/`） |
| A：滚动关闭 Dock/AI 阴影 | 88.06% | 17.0 | 73/89/97/200 | 暖机复测（`docs/perf/v0816-A2/`） |
| B：A + 首页纯色底 | 58.96% | 22.4 | 53/77/85/113 | `docs/perf/v0816-B/` |
| C：B 基础上恢复仅竖向渐变 + Dock/图层/不透明优化 | 70.44% | 20.1 | 61/77/85/150 | 渐变底也昂贵，`docs/perf/v0816-C/` |
| **D：纯色底 + 全部快路径（最终 v0.8.16）** | **52.05%** | **22.4** | 48/65/73/150 | `docs/perf/v0816-D/` |

- 结论：v0.8.15 的**全屏径向光晕 + 竖向渐变背景**与**常驻 Dock/AI 阴影**造成明显滚动回退；纯色底 + 滚动快路径把暖机 Jank 从 84.21% 降到 52.05%、FPS 16.8→22.4、p95 101→73ms。
- 仍高于 v0.8.5 的 34.63%/27.0：新 Dock 有 5 个「图标+文字」与中心 Surface/AI 钮（旧 Dock 只有 5 个无文字图标），剩余成本主要来自新 Dock 绘制；不宣称已达 ≥28fps 目标。
- 启动（D）：fresh skip 69–106、warm 74–119，无新 ANR，与 v0.8.5 的 82–88 同量级；首测 9.2 的冷机异常值不作为最终对比。

## 2. v0.8.16 改动

- 首页背景改回**纯色 IosBackground**（移除全屏径向/渐变绘制）；搜索栏、筛选项/计数背景改不透明。
- **滚动快路径**：`chatsScrolling` 传入 Dock；滚动时 Dock 用实色 `#FCFCFA`、去掉 10dp 阴影；中央 AI 按钮 `shadowElevation=0` 且用实色 `#F7A84A`；停止 400ms 恢复渐变底/阴影/AI 渐变。
- Dock 落槽 UI Motion 保留：仅在动画进行中（`selected && settle.value != 1f`）给图标创建 `graphicsLayer`，静止时不创建额外图层；参数/行为不变。
- 保留：线程页渐变光晕/淡纹理/气泡细描边、AI 搜索胶囊（白底）、黑白筛选、圆角提示卡、Dock 五栏/白色渐变/Dock 落槽回弹、所有功能逻辑。

## 3. QA（一次常规 36 项）

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v0816.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **36/36 passed**，无 FATAL；截图 `screenshots/730…748-apk-v0816-ios-*.png`（20 张含 733a/b）。
- 动效/减弱动效：Dock 落槽逻辑未改（`animator=0` 静止）；本轮未重录动效。
- 未重跑 font13/animator=0/深色三组矩阵、TalkBack；本轮仅背景/图层/阴影性能改动与一次常规 QA。
- 5554 发布后保留数据升级验证。

## 4. 已知边界

- 视觉取舍：为恢复滚动帧率，v0.8.16 首页从 v0.8.13 的渐变光晕底回到干净纯色底；AI 胶囊/黑白筛选/圆角提示卡/渐变 Dock 仍在。线程页渐变保留（不参与首页长列表滚动）。
- FPS 22.4 仍低于历史 27.0/目标 ≥28；进一步优化需削减新 Dock 的文字/绘制节点或真机 GPU 验证。
- 原生 `glassbridge 0.2.0` 发送阻塞仍在；v1.0.0 暂缓。

## 5. 发布后 OTA 实测

2026-12-20 v0.8.16 发布后在 5558 上用**官方 v0.8.15 APK (code49)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.15-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.16-compose / 当前 0.8.15-compose · code 49」、v0.8.16 性能修复说明与「一键升级」；截图 [750](../screenshots/750-apk-v0816-ota-0815-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [751](../screenshots/751-apk-v0816-ota-0815-installer.png) → 点 Update → 安装为 code50 [752](../screenshots/752-apk-v0816-ota-0815-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.16-compose · code 50`、`latest: 0.8.16-compose · code 50`；截图 [753](../screenshots/753-apk-v0816-ota-0815-after.png)。
5. `dumpsys package`：`versionCode=50 minSdk=26 targetSdk=35`、`versionName=0.8.16-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。
