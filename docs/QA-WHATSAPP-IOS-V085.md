# v0.8.5-compose QA（滚动快路径：无 HazeEffect 节点/无阴影）

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420，SwiftShader）
- 应用：`com.ctomall.ai` / code 39 / `0.8.5-compose`
- 功能脚本：[`tools/qa-whatsapp-ios-v085.ps1`](../tools/qa-whatsapp-ios-v085.ps1)（版本断言 0.8.5/code39；截图 370–387）
- 性能脚本：[`tools/perf-whatsapp-ios-v085.ps1`](../tools/perf-whatsapp-ios-v085.ps1)
- 5554 linked 实例未重装/未清数据。

## 1. 功能 QA：35/35

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v085.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **35 assertions passed**，无 FATAL。
- 截图 `screenshots/370…387-apk-v085-ios-*.png`：370 首页 · 371 筛选 · 372 更多 · 373a/373b 搜索 · 374 线程 · 375 未读 · 376 输入态 · 377 待发 · 378 待发对话框 · 379 更新 · 380 通话 · 381 联系人 · 382 设置 · 383 关联设备 · 384 AI 审阅 · 385 在线升级 · 386 旧版诊断 · 387 新聊天。
- 恢复 `font_scale=1.0`、`animator_duration_scale=1.0`，TalkBack 关闭。v0.8.2 的 font13/anim0/TalkBack 专项未在本轮重跑（文字/语义/动效逻辑未改，本轮只改滚动时 `iosGlass` 的绘制分支）。

## 2. 性能（最终构建）

详见 [V0.8.5-PERF-SCROLL-FASTPATH.md](V0.8.5-PERF-SCROLL-FASTPATH.md)。

| 指标 | v0.8.4（三轮） | v0.8.5 最终（expG/G2/final） |
|---|---:|---:|
| 长列表 Janky | 41.62–47.75% | **34.63–36.62%** |
| FPS | 23.4–25.5 | **27.0–27.2** |
| p50 / p90 / p95 / p99 | 44–46 / 61 / 65 / 125–150ms | **38–40 / 53 / 53–61 / 65–69ms** |
| fresh skip（预热后） | 85–105 | **82–84** |
| warm skip | 79–102 | **79–88** |
| fresh/warm maxDavey | 1495–1907 / ≤1853ms | **1439–1650 / ≤1671ms** |
| 滚动后 PSS | 72.9–73.4 MB | 72.8 MB（final） |
| 新 App ANR | 0 | 0 |

- final `v085-final`：Janky 71/205=34.63%、FPS 27.0、p50 38、p90 53、p95 57、p99 69ms、PSS 72,821 KB。
- 门槛：Jank≤40% 达成；FPS≥28 差约 1 FPS；p95≤60 多数 53–57、一次 61；启动 skip≤60 未达（82–88）；0 ANR。
- expG 为刚开机首测，启动数据受冷机影响（fresh skip116），未用于启动范围；其 long-list 仍计入。
- 滚动暂停/恢复最终截图：`docs/perf/v085-final-scroll-paused.png` / `v085-final-scroll-settled.png`（纯 fallback 浅灰 + sheen/edge，无 HazeEffect/阴影；停止 400ms 后恢复）。

## 3. 发布后 OTA 实测

2026-12-20 v0.8.5 发布后在 5558 上用**官方 v0.8.4 APK (code38)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.4-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.5-compose / 当前 0.8.4-compose · code 38」、本轮快路径说明与「一键升级」；截图 [390](../screenshots/390-apk-v085-ota-084-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [391](../screenshots/391-apk-v085-ota-084-installer.png) → 点 Update → 安装成功 [392](../screenshots/392-apk-v085-ota-084-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.5-compose · code 39`、`latest: 0.8.5-compose · code 39`；截图 [393](../screenshots/393-apk-v085-ota-084-after.png)。
5. `dumpsys package`：`versionCode=39 minSdk=26 targetSdk=35`、`versionName=0.8.5-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。

## 4. 边界

- SwiftShader AVD；不代表真机 GPU/温控/耗电；只把长列表 Jank 压到约 35%，还不是 60fps。
- 滚动快路径仅首页聊天列表；线程列表仍实时 Haze；滚动中底栏无实时模糊是性能取舍。
- 未重跑 font13/anim0/TalkBack；真实账号/真实发送/ACK/重连需用户明确授权；Haze2 仍撤回。
