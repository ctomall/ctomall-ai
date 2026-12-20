# Ctomall AI · 当前状态 / 已发布（v0.9.0-compose，2026-12-20）

> 当前 latest：**v0.9.0-compose (code 35)**。长期目标：一步一版本演进到可日常使用的 **v1.0.0-compose**；每版 QA + GitHub latest OTA 实测、截图与文档。
> 上一版 v0.8.1（code34）：OTA 摘要/首次授权返回；v0.8.0（code33）：系统暗色/页面转场/GitHub 一键升级；v0.7.x：键盘修复/Haze 1/Inter/触感。
> `5554` 的 v0.5.0 linked=true 实例未重装、未清数据、未升级。

## 当前最新发布

- **v0.9.0-compose (code 35)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v0.9.0-compose.apk` · **34,214,892 bytes** · SHA-256 `7b4d6eda71ba1afd9032b4416b88d6e41de041f249eb6f3ee122bd0f7f3adb8f`
- GitHub Release：`v0.9.0-compose`（非 pre-release，latest）；`update.json` = versionCode 35 / size 34214892 / SHA `7b4d6eda…3adb8f`。
- 文档/QA：`docs/V0.9.0-HAZE2-GLASS.md`、`docs/HAZE2-EVAL.md`、`docs/QA-WHATSAPP-IOS-V090.md`、`tools/qa-whatsapp-ios-v090.ps1`；截图 light 250–267、dark 268/269、长列表 270/271。

## v0.9.0（本轮）

- **Haze 2.3.0 Glass**：`haze` / `haze-blur` / `haze-glass` 同版本 2.3.0；Kotlin compose plugin `2.4.21`；Compose BOM/AGP/Gradle 未改。`IosPalette.haze` → `glass: GlassStyle`；`iosGlass` 使用 `hazeGlass(input=HazeInput.Sources(state), style=remember(base,shape){base.then{shape(shape)}})`。
- **调优后的光学**：`blurRadius=Fixed(24.dp)`、`depth=Fixed(0.9f)`、`refractionStrength=0.5f`、`refractionDisplacement=16.dp`、`refractionHeightFraction=0.18f`；tint light `0x52FFFDF8` / dark `0x521A201C`。默认 regular 48dp 位移在 60dp 底栏会拉伸中文，已收敛；保留 HazeGlass 真折射/高光 + 原 `IosGlassSheen`/`IosGlassEdge`。
- **证据**：`qa-whatsapp-ios-v090.ps1 -Fresh` → 35/35、无 FATAL（250–267）；暗色 268/269；长列表穿玻璃 270/271 显示受控折射弯折；Haze2 vs Haze1 静态画面差异小、有内容穿到底栏时可见。评估记录 `docs/HAZE2-EVAL.md`；worktree 历史 `glass2-eval`。
- **成本/边界**：APK +544,524 bytes；只测 API36 x86_64 AVD；Android 8–11 Glass fallback、帧时间/耗电/低端机降级未测（后续 perf-baseline）；真实账号回归需用户明确授权；旧 Haze1 方案在 v0.8.1 保留可回退。
- **OTA**：发布后按惯例从官方 v0.8.1 → latest v0.9.0 一键升级实测（并记录截图）；结果见 QA V090。

## 长期路线（timeline：tree-81d1cceb1b8d3020）

1. ~~v0.8.1 OTA 摘要 + 首次授权返回~~（完成）
2. ~~Haze 2.x 评估~~ + **v0.9.0 Haze 2 Glass 调优/QA/发布**（本版）
3. **a11y-motion**：font_scale 1.3 布局检查、TalkBack 语义、跟随系统 animator scale 减弱/关闭弹簧。
4. **perf-baseline**：冷启动、长列表 Haze2 帧时间/内存/耗电基线，必要时降折射/关闭玻璃；与 v0.8.1 Haze1 对比。
5. **real-account**：只有用户明确授权才碰 linked 5554 或新配对；验证真实历史/接收/发送/ACK/断线重连。
6. **v1-readiness**：功能冻结、完整 QA/截图/边界、从上一版 GitHub latest 一键升级实测到 v1.0.0，发布 latest。

## 5554 / 模拟器

- 5554 仍是 **v0.5.0 linked=true/open**；本轮未重装、未清数据。之前观察到的真实会话由外部账号活动产生，不是本轮 QA 发送。
- `emulator-5558` 只读 AVD（whaleness-clean，1080×2400）用于本轮 Haze2 QA/截图；`emulator-5556` 留给其他会话。QA seed/Mock 与真实账号分开记录。
- 5558 在发布前已停止；后续 OTA 会重新启动新实例；不碰 5554。

## 不要误读

- Haze2 带来真折射，不代表完整 iOS 光学系统；无 SF Pro/苹方/灵动岛/系统手势。
- 一键升级最终仍需 Android 系统安装器确认，不能静默安装；首次未知来源授权按 v0.8.1 流程。
- 真实账号 v0.9.0 回归、真实 AI key、arm64 真机、Android 8–11、FPS/功耗未测。
