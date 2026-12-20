# v0.8.1-compose Android 模拟器验收

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420）
- 应用：`com.ctomall.ai` / code 34 / `0.8.1-compose`
- 脚本：[`tools/qa-whatsapp-ios-v081.ps1`](../tools/qa-whatsapp-ios-v081.ps1)（UTF-8 BOM）
- 命令：

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v081.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- 结果：**35 assertions passed**，无 FATAL；截图 `223…240-apk-v081-ios-*.png`。
- 与 v0.8.0 同一组 35 条断言（进程、首页、搜索、筛选、seed、线程、输入/发送失败 outbox、更新/通话/联系人、设置、关联设备、AI 审阅、在线升级、旧版诊断、新聊天、无 FATAL）。版本断言更新为 `0.8.1-compose · code 34` / `com.ctomall.ai · 0.8.1 · code 34`。
- 屏幕映射：223 首页、224 筛选、225 更多、226a/226b 搜索、227 线程、228 未读、229 输入态、230 待发、231 待发对话框、232 更新、233 通话、234 联系人、235 设置、236 关联设备、237 AI、238 在线升级、239 旧诊断、240 新聊天。
- `-Fresh` 只清 5558 数据；5554 的 v0.5.0 linked 实例未重装/未清数据。
- 暗色/长列表/转场沿用 v0.8.0 的代码（本版未改这些逻辑），本次只做了更新页和权限状态的改动。

## 发布后：GitHub OTA 实测

待 v0.8.1 发布后补入：v0.8.0 官方包 → GitHub latest v0.8.1 一键升级实测；以及同源 QA-only code33 包（`0.8.1-ota-qa`）在无未知来源权限时验证「下载校验 → 系统授权页 → 返回 ON_RESUME 自动刷新 → 继续安装 → code 34」，并截图摘要渲染。

## 未覆盖

- 真实账号在 v0.8.1 上的历史/发送/ACK/重连（5554 未升级）；真实 AI key / OTA 首次授权的真机 OEM 界面差异；arm64 真机、Android 8–11、FPS 功耗。
