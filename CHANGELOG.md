# Changelog

## v0.1.0 · 2026-12-19 · 首个 Android 预览版

### Added
- **Ctomall AI 可交互 H5 原型**：消息首页结论条、会话 AI 草稿卡（稳妥 / 推进 / 简短三版口吻、修改、依据、发送）、AI 审阅台（待审 / 运行条 / 历史回执 / 用量）、客户线索与档案、通话摘要、桥接诊断（模拟断线与恢复）、二维码 / 8 位配对码、搜索、安全提醒折叠（链接移除）。
- **Android 原生外壳（Java Activity + WebView）**：沉浸式全屏、原生返回键交给 H5 状态机、启动自动检查更新、`我的 → 检查更新` 手动入口、设计预览标识（不会把演示误当真实桥接）。
- **GitHub OTA**：`update.json`（versionCode / versionName / size / sha256 / apkUrl / notes）、启动静默检查、更新对话框、进度下载、HTTPS + 重定向校验、SHA-256 校验、`ApkProvider` 交系统安装器、未知来源授权后回到 App 自动继续安装。
- **签名 APK**：`release/CtomallAI-v0.1.0.apk`；RSA 3072，APK Signature Scheme v2 + v3；`com.ctomall.ai`，minSdk 26 / targetSdk 35。
- **产品 / 设计 / 架构文档**：`docs/PRODUCT.md`、`docs/DESIGN.md`、`docs/ARCHITECTURE.md`、`docs/ANDROID.md`、`.workbench/spec.md`。
- **自动验收**：`tools/qa.mjs` 驱动本机 Chrome，真实 DOM 点击，56 条断言全通过；26 张 H5 截图 + 3 张 APK 模拟器截图。

### Preview boundaries
- 本版**未接入 whatsapp-rust**，没有启动 Rust 桥 / 原生库；界面里的「在线 / 42 ms / 消息 / AI 用量」全部是演示数据，并在 App 内明确标注「设计预览」。
- 没有真实 AI 调用；没有真实 WhatsApp 账号登录；WebView 只是设计预览容器，不是最终生产 UI。
- 安装与 OTA 属于真实 Android 行为；需要 Android 8.0+，在线更新需要能访问 github.com。

### Verification
- 浏览器 H5：56 条断言通过，0 console error；390×844 与 375×667 无横向溢出，可见 view / tab 按钮命中区均 ≥44px。
- APK：`aapt2 dump badging` version 0.1.0 (1)，minSdk 26 / targetSdk 35；`apksigner verify` v2/v3 true；模拟器 Android 16 (API 36) 安装、启动、截图、AI tab 切换、返回键回到消息页均成功；点击检查更新读到线上 GitHub manifest 并显示「已是最新版本 v0.1.0」；无 FATAL。
- OTA 端到端已实测（内部验证版 `v0.1.1`，versionCode 2，内容同 v0.1.0）：v0.1.0 设备检查更新 → 「发现新版本 v0.1.1」→ 下载进度 → SHA-256 校验 → 系统安装器「Do you want to update this app?」→ Update → `dumpsys package` 显示 versionCode 2 / 0.1.1 → 重开后 preview banner 显示 v0.1.1。临时 v0.1.1 Release 与 tag 验证后撤下，Latest 仍为 v0.1.0；截图 28/29/30。
- 发布注意：本次测试中刚替换 Release 资产时曾出现一次短暂 HTTP 404，手动重试即恢复；自动检查失败时会静默，不把“检查不到”当成“已是最新”。
- SHA-256：`f907707d0833d3461ff08c0b0652eb19f17487f25c5491b4259d14815ca21b69`（349,274 bytes）。

## 下一步
- v0.2：真桥接入（whatsapp-rust 0.9.x + MobileCompanion 配对 / 历史同步 / 文本收发 / ACK）；真实 AI 草稿与审阅；Compose 原生 UI 替换。

完整发布说明与下载地址见 [docs/ANDROID.md](docs/ANDROID.md) 与 GitHub Release。
