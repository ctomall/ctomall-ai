# v0.8.3-compose QA（性能优化：Haze 成本收敛）

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420，SwiftShader）
- 应用：`com.ctomall.ai` / code 37 / `0.8.3-compose`
- 功能脚本：[`tools/qa-whatsapp-ios-v083.ps1`](../tools/qa-whatsapp-ios-v083.ps1)（从 v082 复制，版本断言更新为 0.8.3/code37、截图编号 310–327）
- 性能脚本：[`tools/perf-whatsapp-ios-v083.ps1`](../tools/perf-whatsapp-ios-v083.ps1)
- 5554 linked 实例未重装/未清数据。

## 1. 功能 QA：35/35

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v083.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **35 assertions passed**，无 FATAL。
- 截图 `screenshots/310…327-apk-v083-ios-*.png`：
  310 首页 · 311 筛选动作表 · 312 更多动作表 · 313a/313b 搜索 · 314 线程 · 315 未读 · 316 输入态 · 317 待发 · 318 待发对话框 · 319 更新 · 320 通话 · 321 联系人 · 322 设置 · 323 关联设备 · 324 AI 审阅 · 325 在线升级 · 326 旧版诊断 · 327 新聊天。
- 验证了 v0.8.2 的 OTA 摘要/授权返回、暗色/页面转场、键盘修复、大字体修好的布局、TalkBack 语义/减弱动效代码都在（本版未改这些逻辑，仅 Haze 参数与 native 加载线程）。
- QA 开始前恢复 `font_scale=1.0`、`animator_duration_scale=1.0`；TalkBack 已在 v0.8.2 轮关闭。
- 注：本版没有重跑 font_scale=1.3 / animator=0 / TalkBack 三组专项（v0.8.2 已 35/35 × 3 + TalkBack smoke）；本版不改变文字/语义/动效逻辑，只把 Haze 的 blur 半径/noise/expandLayerBounds 与 native 加载线程调整。QA V082 保留为专项证据。

## 2. 性能与视觉

详见 [V0.8.3-PERF-OPTIMIZATION.md](V0.8.3-PERF-OPTIMIZATION.md)。摘要：

| 指标 | v0.8.1 基线（两轮） | v0.8.3 最终配置（三轮） |
|---|---:|---:|
| fresh / warm skipped frames | 108–114 / 109–136 | **82–89 / 78–102** |
| fresh / warm max Davey | 1990ms / ≤2322ms | **1414–1611ms / ≤1785ms** |
| warm TotalTime | 1591–1813ms | 1446–1552ms |
| 长列表 Janky | 59.41–60.62% | 52.05–57.23%（波动） |
| 长列表 FPS（frames/elapsed） | 20.8–22.6 | 21.8–23.0 |
| p50 / p99 | 53ms / 150ms | 48–53ms / 133–200ms |
| 滚动后 PSS | 73,896–75,696 KB | 72,841–74,473 KB |
| 新 ANR | 0 | 0 |

- 被拒绝：`inputScale=0.75`（Jank 73.6%、18.1 FPS）、blur 12dp（无进一步改善）、关闭模糊（40.3% Jank 的下限实验，不作为成品）。
- **诚实结论**：启动改善明确；长列表只有温和改善且 run-to-run 波动，p99 并不稳定，离流畅目标仍远。本版是性能优化第一步，不是“性能问题已解决”。
- 视觉抽查：线程 314 与长列表 `328-apk-v083-long-list-haze16.png`（最终配置下截图）仍保留玻璃模糊/高光，Haze blur 16dp 比之前 24dp 略清晰；无 layout 变化。

## 3. 发布后 OTA 实测

2026-12-20 v0.8.3 发布后在 5558 上用**官方 v0.8.2 APK (code36)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.2-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面立即显示「发现新版本 0.8.3-compose / 当前 0.8.2-compose · code 36」，摘要为本轮性能说明，按钮「一键升级」；截图 [330](../screenshots/330-apk-v083-ota-082-available.png)。
3. 点一键升级 → 下载 + SHA-256 校验 → Android 系统安装器 [331](../screenshots/331-apk-v083-ota-082-installer.png) → 点 Update → 系统完成安装 [332](../screenshots/332-apk-v083-ota-082-installed.png)。
4. 点 Open → 进入「我 → 更新、缓存与诊断 → 在线升级」：`已是最新版本`、`当前 0.8.3-compose · code 37`、`latest: 0.8.3-compose · code 37`；截图 [333](../screenshots/333-apk-v083-ota-082-after.png)。
5. `dumpsys package`：`versionCode=37 minSdk=26 targetSdk=35`、`versionName=0.8.3-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：本次 appops 已允许，没有重复 v0.8.1 已实测的「首次未知来源授权 → 返回自动刷新」分支；该 UI 代码未改。

## 4. 边界

- 仅 SwiftShader AVD，不代表真机硬件 GPU FPS/耗电；耗电仍无可靠基线。
- 只测 1080×2400、默认字体、亮色；font_scale==1.3 / reduced-motion 的专项证据仍是 v0.8.2（逻辑未改，但未在本版重跑）。
- Haze2 仍在 `glass2-eval` 分支 waiting；v0.8.3 不包含 Haze2。
- 真实账号/真实发送/ACK/重连仍需用户明确授权；QA 使用 seed；AI 仍为 QA Mock 验证。
