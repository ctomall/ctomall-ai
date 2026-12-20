# v0.9.0-compose Android 模拟器验收（Haze 2.3 Glass）

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420）
- 应用：`com.ctomall.ai` / code 35 / `0.9.0-compose`
- 主 QA：[`tools/qa-whatsapp-ios-v090.ps1`](../tools/qa-whatsapp-ios-v090.ps1)（UTF-8 BOM）
- 命令：

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v090.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- 结果：**35 assertions passed**，无 FATAL；截图 `250…267-apk-v090-ios-*.png`。
- 与 v0.8.0/v0.8.1 同组 35 条断言（进程、首页/状态/搜索/筛选、seed 标注、五 tab、线程、输入、待发重试/移除、更新/通话/联系人、设置、关联设备、AI 审阅、在线升级、旧诊断、新聊天、无崩溃）；版本断言为 `0.9.0-compose · code 35` / `com.ctomall.ai · 0.9.0 · code 35`。
- `-Fresh` 只清 5558 数据；5554 的 v0.5.0 linked 实例未重装/未清数据。
- 本版切换了 Haze 2.3 + Kotlin compose plugin 2.4.21（见 [V0.9.0-HAZE2-GLASS.md](V0.9.0-HAZE2-GLASS.md)）；QA 通过说明暗色、转场、键盘修复与 OTA 页面没有被依赖升级破坏。

## 截图映射

250 首页 · 251 筛选 · 252 更多 · 253a/253b 搜索 · 254 线程 · 255 未读 · 256 输入态 · 257 待发 · 258 待发对话框 · 259 更新 · 260 通话 · 261 联系人 · 262 设置 · 263 关联设备 · 264 AI 审阅 · 265 在线升级 · 266 旧诊断 · 267 新聊天。

## Haze 2 视觉验收（手工）

- **长列表**：`node tools/mock-bridge.mjs 8788 long`（17 个 QA Mock 会话），清数据、`adb reverse tcp:8788 tcp:8788`，滚动至行内容穿过底部 Liquid Glass 栏。
  - [271 light](../screenshots/271-apk-v090-long-list-haze-light.png)、[270 dark](../screenshots/270-apk-v090-long-list-haze-dark.png)：底部玻璃里出现受控的折射弯折（不是 Haze1 的均匀模糊），同时图标和文字仍可读。
  - 调优前后证据对比：`docs/haze2-eval/long-list-light.png`（默认 GlassStyle 过强）vs 271（降低 displacement 到 16dp / strength 0.5 后）。
- **暗色**：系统 `cmd uimode night yes` → Activity 重建 → [268 暗色首页](../screenshots/268-apk-v090-dark-inbox.png)、[269 暗色线程](../screenshots/269-apk-v090-dark-thread.png)；无 FATAL。
- **线程/首页**：254、256、250；玻璃顶栏/输入栏仍正常工作；静态平坦背景上 Haze2 与 Haze1 的差异很小（真实折射主要体现在有内容穿到玻璃下的长列表）。
- **性能**：本 QA 不测帧时间/耗电；留给 perf-baseline 任务。若 Haze2 Glass 在目标机过重，可降低 optics 或使用 Haze1 回退版本。

## 发布后：GitHub OTA 实测

待 v0.9.0 发布后补入：官方 v0.8.1 code34 → GitHub latest v0.9.0 → 在线升级页显示更新摘要 → 一键升级 → 系统安装器 → code35；所需截图编号将从此文档追加。

## 未覆盖

- 真实账号在 v0.9.0 上的历史/发送/ACK/重连（5554 未升级）；真实 AI key / 真机。
- arm64 真机、Android 8–11 的 Haze2 Glass fallback、FPS/功耗、低端机降级策略。
- Haze2 自带 `hazeGlassContainer`、pressed pointer lighting、chromatic aberration 等未启用；本版只使用 Glass 的基础折射/模糊 + 现有自定义 sheen/edge。
