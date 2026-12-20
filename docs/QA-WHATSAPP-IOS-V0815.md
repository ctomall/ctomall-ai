# v0.8.15-compose QA（线程页视觉 + UI Motion · NAV-03 Dock 落槽回弹）

- 应用：`com.ctomall.ai` / code 49 / `0.8.15-compose`；APK **33,703,140 bytes** / SHA-256 `2b1291c5a1fcafb8f44cf658f7825f1a2df7ed90dd57c24221325a130b42f6cf`
- 设备：`emulator-5558`（QA AVD）；5554 在本版发布前保持 v0.8.13 linked/open。
- 脚本：`tools/qa-whatsapp-ios-v0815.ps1`（36 断言；截图 700–718）。
- 上一版 latest：v0.8.13 code47。

## 1. 本版内容（v0.8.14 + v0.8.15）

### v0.8.14 线程页静态视觉（已在 v0.8.14 候选 QA 36/36，截图 670–688）
- 暖米色聊天底上增加柔和纵向渐变 + 右上冷绿/左下暖色径向光晕；原涂鸦纹理透明度降到约 72%。
- 消息气泡：0.7dp 细描边（incoming `IosSeparator` 55%，outgoing 白 20%）+ 极轻纵向高光/底部微暗渐变；待发送气泡同步细描边；不加阴影/模糊。
- 未改消息文本、时间/ticks、顶栏/输入栏逻辑。

### v0.8.15 UI Motion · NAV-03（弹球落槽，库外推导）
- 选型：`NAV-03 · 弹球落槽`（底部导航动效清单）；公开资料只有摘要，参数为自调，非原视频提示词。
- 范围：仅 Dock 新选中项的 25dp 图标；`IosDockMotionSpec` 参数外置：`settleStartScale=0.86`、`settleLiftDp=5`、`settleDamping=0.48`、`settleStiffness=560`；保留原按压 `0.90/720/0.55`。
- 实现：`Animatable(0→1)` + `LaunchedEffect(selected)` + `graphicsLayer { scaleX/scaleY/translationY }`；标签、布局、点击区域不动，无颜色/尺寸/padding 动画。
- 反馈：新选中图标从较小/略低处 spring 弹入并轻微过冲后停稳；旧项立即回 outlined/灰；快速切换按每项 `Animatable` 重置（未做高频压测）。
- 减弱动效：`animator_duration_scale=0` 时不播放（snap 静止）——实测切到“联系人”正常、无异常。
- 动效证据：`docs/motion/690-dock-settle-demo.mp4`（默认速度）、`695-dock-settle-demo-slow3x.mp4`（仅录屏慢放 3×）、中途/落定裁切帧 `693/694`。实测中途帧图标 48×49 下移 1px，落定 50×50 回正（标签未动）。

## 2. 验收（按用户要求保持一次常规 QA，不重复三套矩阵）

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v0815.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **36/36 passed**，无 FATAL；截图 `screenshots/700…718-apk-v0815-ios-*.png`（20 张，含 703a/b）。
- 覆盖：首页/筛选/更多/搜索、线程与输入/queued/重试/移除、状态入口、通话/联系人/我、设置、桥接、AI 审阅（设置入口 + Dock 中央 AI）、升级/旧版诊断、新聊天。
- 动效专项冒烟：默认速度录屏、3× 慢速录屏、中途/落定帧、`animator=0` 切 tab 正常。
- **未重跑** font13/animator=0/深色三组完整矩阵、性能基准、真机 TalkBack（v0.8.12 矩阵与 v0.8.5 性能仍为参考；本轮仅视觉/单一动效改动）。
- 5554 在发布后做保留数据升级验证。

## 3. 边界

- 动效基于公开摘要推导，非原视频提示词；如手感需要可在下一版调参数（当前建议先按此版确认）。
- 本轮无新的数据/桥/发送逻辑变更；原生 `glassbridge 0.2.0` 发送/ACK 阻塞未变；v1.0.0 暂缓。
- 真机 GPU/耗电/TalkBack 逐句仍未验；Haze2 仍撤回。

## 4. 发布后 OTA 实测

2026-12-20 v0.8.15 发布后在 5558 上用**官方 v0.8.13 APK (code47)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.13-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.15-compose / 当前 0.8.13-compose · code 47」、v0.8.15 线程视觉/动效说明与「一键升级」；截图 [720](../screenshots/720-apk-v0815-ota-0813-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [721](../screenshots/721-apk-v0815-ota-0813-installer.png) → 点 Update → 安装为 code49 [722](../screenshots/722-apk-v0815-ota-0813-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.15-compose · code 49`、`latest: 0.8.15-compose · code 49`；截图 [723](../screenshots/723-apk-v0815-ota-0813-after.png)。
5. `dumpsys package`：`versionCode=49 minSdk=26 targetSdk=35`、`versionName=0.8.15-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。
