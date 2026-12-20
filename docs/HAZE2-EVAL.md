# Haze 2.x 真玻璃折射评估（隔离 worktree `glass2-eval`）

日期：2026-12-20 · 基线：main `0424a36`（v0.8.1-compose，code34）  
结论：**GO（进入 v0.9.0 实现）**，但 v0.9.0 必须先把折射强度调低并完成完整 QA/OTA；当前是原型，不发布。

## 1. 试迁内容（仅 worktree）

- `compose-preview/build.gradle.kts`：`org.jetbrains.kotlin.plugin.compose` 从 `2.3.21` → `2.4.21`。
- `compose-preview/app/build.gradle.kts`：移除 `dev.chrisbanes.haze:haze:1.7.3`，新增同一 2.3.0 的三模块：
  `dev.chrisbanes.haze:haze:2.3.0`、`haze-blur:2.3.0`、`haze-glass:2.3.0`。
  Compose BOM 仍为 `2026.11.01`、compileSdk 37.2 / minSdk 26 / target 35、Gradle 9.6.0、AGP 9.5.3 未改。
- `WhatsAppIosUi.kt`：
  - `IosPalette.haze: HazeStyle` → `glass: GlassStyle`；
  - Haze 1 的 `HazeStyle / HazeTint / hazeEffect` 导入改为 `HazeInput / GlassStyle / hazeGlass`；
  - `iosGlass(hazeState, shape)` 改为 `shape: RoundedCornerShape`，在 `remember(base, shape) { base.then { shape(shape) } }` 后调用 `hazeGlass(input=HazeInput.Sources(hazeState), style=...)`；
  - 保留原来的自定义 `IosGlassSheen` 背景 + `IosGlassEdge` 描边（在 HazeGlass 之上）；
  - `glass` 基础样式：`GlassStyle.regular.then { tint(Color(0x3DFFFDF8)) }`（light）/ `GlassStyle.regular.then { tint(Color(0x47161C18)) }`（dark）；Glass 自身按系统明暗调整 specular/edge。
  - 未改 `hazeSource` / `rememberHazeState` 调用、状态绑定（tabHaze/threadHaze）或任何业务代码。
- 复制被忽略的 `android/signing` 到 worktree 仅用于本地签名验证；不会提交。

## 2. 构建与运行

- `gradlew :app:compileReleaseKotlin`：**成功**（首次解析 Kotlin 2.4.21/Haze 2.3 约 2 分钟后）。
- `gradlew :app:assembleRelease -PcomposeMain=true`：**成功**，same `com.ctomall.ai` / code34 / 0.8.1-compose / 同一 RSA 3072 签名。
- 原型 APK：34,214,892 bytes · SHA-256 `b49a1a269acdf2d3a88f9317d06203527a0d0834848315a913abb986b29b3354`；比 v0.8.1 的 33,670,368 多 544,524 bytes。
- 安装到只读 AVD `emulator-5558`（Android 16 x86_64）后运行：
  - 首页 / 线程（QA seed）正常，无 FATAL（当前进程 800 行 logcat 检查）；
  - `tools/mock-bridge.mjs 8788 long` 的 17 个 QA Mock 会话滚动：底部 60dp 的 Liquid Glass 栏内，行文字出现真实的弯曲/拉伸折射，而不只是 Haze 1 的均匀模糊；
  - `cmd uimode night yes` 下同样渲染：Haze2 的 `GlassStyle.regular` 自动使用 dark 外观。
- 证据截图（本 worktree `docs/haze2-eval/`）：
  - `home-light.png`、`thread-light.png`、`long-list-light.png`、`long-list-dark.png`。
  - 静态首页/线程与 v0.8.1 截图对比在 8px 采样下仅约 90/40500 个采样点有明显差异（因为玻璃背后大多是平坦米色纸面）；**差异主要出现在有行内容穿到底栏的长列表**。
  - Haze1 的 `212-apk-v080-long-list-haze-light.png` 底部是均匀模糊；Haze2 `long-list-light.png` 的文字在玻璃区域产生上下波浪形拉伸 — 真正折射已生效。

## 3. 阻碍（v0.9.0 前必须处理）

1. **折射太强/小控件形变**：`GlassStyle.regular` 的默认 optics 在本项目 60dp 底栏上会明显拉伸/扭曲穿过玻璃的中文行文本（截图 `long-list-light.png` / `long-list-dark.png`），可能需要 `optics { copy(refractionStrength=…, refractionDisplacement=…, blurRadius=…, depth=…) }` 更保守（如 displacement 18dp、strength 0.55、depth 0.9）或使用 `GlassStyle.clear` 做对比。当前是评估原型，不应按现状发布。
2. **完整 QA 未跑**：只做了视觉 smoke；需要在 v0.9.0 版本号（code35）下跑 35+ 断言、暗色/长列表/键盘/转场回归和 v0.8.1→v0.9.0 的真实 GitHub OTA。
3. **性能未测**：Glass 比 Haze1 blur 多折射/深度通道；APK 增加 544KB；需要在 perf-baseline 任务测长列表帧时间、内存与耗电，并考虑 `HazePerformanceMode` 或低端机关闭/降低折射。
4. **旧 API 降级未测**：本 AVD 是 API36；Haze2 fallback 的视觉与兼容性（Android 8–11）未验证。
5. **依赖栈升级风险虽已通过编译/运行，但影响全 App**：Kotlin 2.4.21 + JetBrains Compose 1.13 传递依赖与现有 AndroidX BOM 的兼容性需要完整 QA 才能定论。若发现回归，保留 main 的 Haze1 方案作为 go/no-go 回退。

## 4. 下一步

- 在 worktree 里调 `GlassOptics`（降低 displacement/strength、对比 depth/blur、或 regular vs clear），复测长列表 + 首页/线程/暗色。
- 确认后把版本改为 `0.9.0-compose (code35)`，加入新截图/文档/QA 脚本，验证 v0.8.1→v0.9.0 在线升级后发布 latest。
- main 在 merge 前保持在 v0.8.1，不受本 worktree 影响。
