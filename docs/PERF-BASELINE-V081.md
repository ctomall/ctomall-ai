# v0.8.1-compose 性能 / 长列表 / 内存基线（Haze 1.7.3）

日期：2026-12-20  
被测包：`com.ctomall.ai` · `0.8.1-compose` (code34) · 33,670,368 bytes  
设备：只读 AVD `whaleness-clean`，`emulator-5558`，Android 16 (SDK36)，x86_64，1080×2400 / density 420，**SwiftShader 软件 GPU**，1536MB RAM  
设置：`cmd uimode night no`，screen stay-on；window/transition/animator scale 均为 1.0

> 这是**当前 v0.8.1 的实测基线**，不是理想的流畅目标。它表明 v0.8.1 在 SwiftShader AVD 上本来就不流畅（启动每轮约 100+ skipped frames，长列表约 60% janky），因此后续优化与 Haze2 重试都需要与这组数对照。

## 1. 方法

脚本：[`tools/perf-whatsapp-ios-v081.ps1`](../tools/perf-whatsapp-ios-v081.ps1)  
它只允许在 `emulator-5558` 上运行（会 `adb root`、`pm clear`、改动画 scale=1.0、`svc power stayon true`；**拒绝其他 serial**，绝不碰 5554 linked 实例）。

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\perf-whatsapp-ios-v081.ps1 `
  -Serial emulator-5558 `
  -Node 'C:\Users\sdkmgj\.cache\codex-runtimes\codex-primary-runtime\dependencies\node\bin\node.exe'
```

流程：

1. **启动（4 次）**：`pm clear` 后首次启动 `freshData`；然后通过 native bridge 写入 QA seed（3 会话/6 消息，不是真实账号），再 `force-stop → am start -W` 3 次 `warmCold`。每次 `am start -W` 读 `TotalTime`，等 8 秒后按进程 PID 读 `logcat --pid`，汇总 `Choreographer: Skipped N frames` 与最长 `HWUI Davey! duration`。同时检查 `ANR in com.ctomall.ai` 与 `/data/anr` 新文件。
2. **长列表**：`node tools/mock-bridge.mjs 8788 long`（16 个 QA 长列表 + 1 个 seed 会话；`adb reverse tcp:8788`），`pm clear` 后从 mock 加载，等列表可见再等 2s。`dumpsys gfxinfo ... reset`；连续 12 次左右交替 `input swipe`（每次 duration 250ms、间隔 250ms；向上/向下各 6 次）；结束后等 800ms 读 `dumpsys gfxinfo` 的 Summary。`elapsedMs` 记录 12 次 swipe 调用耗时；`fps = totalFrames / elapsedSeconds` 是近似值。
3. **内存**：滚动前/后 `dumpsys meminfo com.ctomall.ai` 的 App Summary。
4. 两轮完整独立运行（run1 在 `docs/perf/`，run2 在 `docs/perf/run2/`）。console 只打印主要值；原始 gfxinfo/meminfo 随 JSON 保存。

## 2. 启动基线

| 指标 | run1 | run2 |
|---|---:|---:|
| freshData `TotalTime` | 1620ms | 1631ms |
| freshData Skipped frames | 108 | 114 |
| freshData max Davey | 1990ms | 1990ms |
| warmCold `TotalTime`（3 次） | 1591 / 1759 / 1787ms | 1813 / 1691 / 1701ms |
| warmCold Skipped frames（3 次） | 109 / 109 / 114 | 136 / 112 / 122 |
| warmCold 中位 TotalTime | 1759ms | 1701ms |
| 新 ANR（logcat + `/data/anr`） | 0 | 0 |

**两轮合并**：warmCold TotalTime 范围 1591–1813ms、中位 1730ms；Skipped frames 109–136、中位约 114；freshData 108–114 skipped。  
说明：v0.8.1 每次启动虽然有 `TotalTime≈1.6s` 的显示，但随后仍会有一个 ~1.9–2.3s 的主线程 `Davey!` 帧，累计 100+ skipped frames。启动测试包含 Compose 首帧 + 自动 native bridge + QA seed；`freshData` 不等于“全新安装/重启后的首次 dexopt”。无 ANR。

### 与 Haze2 v0.9.0 撤回的对照

v0.9.0 tuned Haze2 Glass 在同一 AVD 上为 **350–372 skipped frames**，且 16:06–16:18 留下多次 ANR；v0.8.1 是 108–136 skipped、0 ANR。两者不能同日而语，所以 Haze2 必须先在真机/硬件 GPU 或新的光学实现上过门禁。

## 3. 长列表 KPI（16 个 QA 长列表 + 1 seed）

| 指标 | run1 | run2 |
|---|---:|---:|
| 12 swipe elapsed | 7697ms | 7537ms |
| 渲染帧数 | 160 | 170 |
| 近似 FPS（frames/elapsed） | 20.8 | 22.6 |
| Janky frames | 97（60.62%） | 101（59.41%） |
| 50th percentile | 53ms | 53ms |
| 90th percentile | 73ms | 69ms |
| 95th percentile | 77ms | 73ms |
| 99th percentile | 150ms | 150ms |
| Missed Vsync | 61 | 58 |
| Slow UI thread | 56 | 66 |
| Slow issue draw commands | 97 | 101 |
| Frame deadline missed | 97 | 101 |
| 新 ANR | 0 | 0 |

### 内存（KB，dumpsys meminfo 的 PSS）

| 指标 | run1 | run2 |
|---|---:|---:|
| 滚动前 TOTAL PSS | 61,948 | 62,092 |
| 滚动后 TOTAL PSS | 73,896 | 75,696 |
| PSS 增量 | +11,948 | +13,604 |
| 滚动后 TOTAL RSS | 175,664 | 177,612 |
| 滚动后 Java Heap PSS | 10,424 | 12,260 |
| 滚动后 Native Heap PSS | 15,772 | 15,832 |
| 滚动后 Graphics PSS | 0 | 0 |

`javaHeapPssKb`、`nativeHeapPssKb` 是 meminfo 表中该行 PSS 列；`graphics` 在 SwiftShader 下为 0。  
长列表里每轮 ~7.6 秒只渲染 160–170 帧；53ms 的中位帧时间意味着连 60Hz 的 16.7ms 预算都差很多。这组 Jank 数字是 **v0.8.1 在 SwiftShader 上的既有表现**，不是 Haze2 的基准；后续优化应从这组数往下降。

## 4. 耗电：本 AVD 无法给出可信数字

- 先 AC 状态下 `dumpsys batterystats --charged` 显示 `Discharge: 0 mAh` / 0ms on battery。
- 随后 `dumpsys battery unplug`、level 80、status 3、`batterystats --reset`，滚动了 40 次（约 25s）：`dumpsys battery` 仍为 level 80 / discharging，但 `dumpsys batterystats` 仍写 `Discharge: 0 mAh`；`Estimated power use (mAh)` 仅约 0.00161 mAh，且电源统计 uptime 与 wall time 不一致。原始快照：[`docs/perf/v081-batterystats-unplug.txt`](perf/v081-batterystats-unplug.txt)。
- **结论：不把伪精确的 mAh 当基线。** 耗电需要真机 + 电池历史/perfetto 另测；当前可用的基线成本指标是启动、帧时间、Jank、内存和 APK 大小。脚本的 JSON 明确记录该 caveat。

## 5. 建议的最低性能门禁（同 AVD，Haze2 重试 / 性能改动前后）

两轮实测值给出的“**不得比 v0.8.1 基线更差**”临时硬门槛（不表示已足够好）：

| 项目 | 门槛 | v0.8.1 实测 |
|---|---:|---:|
| 新 ANR | **0** | 0 |
| freshData / warmCold Skipped frames（每次） | **≤ 180** | 108–136 |
| 启动最长 Davey 帧（每次） | **≤ 3000ms** | 1990–2322ms |
| warmCold 中位 `TotalTime` | **≤ 2500ms** | 1730ms（两轮） |
| 12-swipe 近似 FPS | **≥ 18** | 20.8–22.6 |
| 12-swipe Janky frames | **≤ 65%** | 59.4–60.6% |
| p95 帧时间 | **≤ 100ms** | 73–77ms |
| p99 帧时间 | **≤ 200ms** | 150ms |
| 滚动后 TOTAL PSS | **≤ 90,000 KB** | 73,896–75,696 KB |

这些门槛只针对同 AVD/同设置，用于阻止像 v0.9.0 那样启动 skipped 350–372 的回归；**真机硬件 GPU 的冷启动/滚动/耗电门禁仍需另立**（Android 8–11 Glass fallback 也要测）。若目标改为“优化基线”，应再设更进取的目标（如长列表 janky 降到 30% 以下、启动 skipped 降到 30 以下），但那不是本轮基线任务。

## 6. 原始数据

- run1：[`v081-baseline.json`](perf/v081-baseline.json) · [`v081-gfxinfo-long.txt`](perf/v081-gfxinfo-long.txt) · [`v081-meminfo-after-scroll.txt`](perf/v081-meminfo-after-scroll.txt)
- run2：[`run2/v081-baseline.json`](perf/run2/v081-baseline.json) · [`run2/v081-gfxinfo-long.txt`](perf/run2/v081-gfxinfo-long.txt) · [`run2/v081-meminfo-after-scroll.txt`](perf/run2/v081-meminfo-after-scroll.txt)
- 未测/限制：AVD SwiftShader 非真机 GPU；freshData 不含重新 dexopt/重启；电量统计不可用；未测 Android 8–11、arm64 真机、FPS 逐帧 trace。

## 7. 后续建议

1. 先用这组基线与门槛，把 v0.8.1 的既有卡顿作为优化对象（Compose 启动主线程阻塞、Haze 1.7.3 底栏、列表首屏）；优化后必须重跑本脚本。
2. 在获得真机 GPU 前不要重开 v0.9.0 Haze2 发布；若坚持在模拟器评估，先解决 HazeGlass 的 ~5s 首帧/线程阻塞。
3. 耗电改用真机 Battery Historian/Perfetto，不沿用本 AVD 的 mAh 值。
