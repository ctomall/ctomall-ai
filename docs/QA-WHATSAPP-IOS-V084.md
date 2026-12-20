# v0.8.4-compose QA（滚动感知 Haze 暂停）

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420，SwiftShader）
- 应用：`com.ctomall.ai` / code 38 / `0.8.4-compose`
- 功能脚本：[`tools/qa-whatsapp-ios-v084.ps1`](../tools/qa-whatsapp-ios-v084.ps1)（从 v083 复制；版本断言 0.8.4/code38；截图 340–357）
- 性能脚本：[`tools/perf-whatsapp-ios-v084.ps1`](../tools/perf-whatsapp-ios-v084.ps1)
- 5554 linked 实例未重装/未清数据。

## 1. 功能 QA：35/35

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v084.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **35 assertions passed**，无 FATAL。
- 截图 `screenshots/340…357-apk-v084-ios-*.png`：
  340 首页 · 341 筛选 · 342 更多 · 343a/343b 搜索 · 344 线程 · 345 未读 · 346 输入态 · 347 待发 · 348 待发对话框 · 349 更新 · 350 通话 · 351 联系人 · 352 设置 · 353 关联设备 · 354 AI 审阅 · 355 在线升级 · 356 旧版诊断 · 357 新聊天。
- v0.8.2 的字体/TalkBack/减弱动效语义与逻辑未改（本轮只改聊天首页滚动时 Haze 调度）；font13/anim=0/TalkBack 三组专项 evidence 仍是 V082，本轮未重跑。
- 所有开始前恢复 `font_scale=1.0`、`animator_duration_scale=1.0`；TalkBack 关闭。

## 2. 性能（最终构建）

详见 [V0.8.4-PERF-SCROLL.md](V0.8.4-PERF-SCROLL.md)。

| 指标 | v0.8.3（三轮） | v0.8.4 最终（三轮 F3/F3b/final） |
|---|---:|---:|
| 长列表 Janky | 52.05–57.23% | **41.62–47.75%** |
| FPS | 21.8–23.0 | **23.4–25.5** |
| p50 / p90 / p95 / p99 | 48–53 / 69 / 73 / 133–200ms | **44–46 / 61 / 65 / 125–150ms** |
| fresh skip | 82–89 | 85–105 |
| warm skip | 78–102 | 79–102 |
| fresh/warm maxDavey | 1414–1611 / ≤1785ms | 1495–1907 / ≤1853ms |
| 滚动后 PSS | 72,841–74,473 KB | 72,907–73,389 KB |
| 新 ANR | 0 | 0 |

- 最终 `v084-final` 单轮：Janky 85/178=47.75%、FPS 23.4、p50 44、p90 61、p95 65、p99 129ms、PSS 73,078 KB。
- 启动与 v0.8.3 大致同档，warm TotalTime 有波动，不宣称本轮改善启动。
- 滚动行为：首页列表 `isScrollInProgress` → 立即暂停底栏 Haze blur 并移除 hazeSource → 底栏 fallback 实色浅灰；停止滚动 400ms 后恢复 Haze。视觉证据 `docs/perf/v084-expF3-scroll-paused.png` / `v084-expF3-settled.png`（等价代码，版本 bump 前截图）。
- 未覆盖：线程列表滚动、font13/anim0 专项重跑、真机硬件 GPU/耗电；长列表仍未达到 60fps/流畅，Jank≤40% 与 FPS≥28 目标尚未达到。

## 3. 发布后 OTA 实测

2026-12-20 v0.8.4 发布后在 5558 上用**官方 v0.8.3 APK (code37)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.3-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.4-compose / 当前 0.8.3-compose · code 37」、本轮滚动暂停说明与「一键升级」；截图 [360](../screenshots/360-apk-v084-ota-083-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [361](../screenshots/361-apk-v084-ota-083-installer.png) → 点 Update → 系统完成安装 [362](../screenshots/362-apk-v084-ota-083-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.4-compose · code 38`、`latest: 0.8.4-compose · code 38`；截图 [363](../screenshots/363-apk-v084-ota-083-after.png)。
5. `dumpsys package`：`versionCode=38 minSdk=26 targetSdk=35`、`versionName=0.8.4-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：本次 appops 已允许，没有重走「首次未知来源授权 → 返回自动刷新」分支（其代码未改，证据仍在 v0.8.1 QA）。

## 4. 边界

- SwiftShader AVD，不代表真机硬件 GPU；耗电仍不可用 AVD 统计。
- 滚动暂停模糊是 UX 取舍；只在首页 chats 长列表实现，线程列表仍是实时 Haze。
- 真实账号/真实发送/ACK/重连需用户明确授权；QA 使用 seed；Haze2 仍撤回。
