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

## 发布后：GitHub OTA 实测（真实 latest，无 QA Mock）

### A. 官方 v0.8.0 → v0.8.1（一键升级）

| 步骤 | 结果 | 截图 |
|---|---|---|
| 5558 安装官方 v0.8.0（code33），清数据；`appops … REQUEST_INSTALL_PACKAGES allow` 后打开「在线升级」 | 第一次检查仍读到旧的 latest 0.8.0（GitHub CDN 尚未传播）；点「重新检查」后出现「发现新版本 0.8.1-compose」 | [241](../screenshots/241-apk-v081-ota-080-available.png) |
| 点「一键升级」 | 下载 → SHA-256/大小校验 → Android 系统安装器「Do you want to update this app?」 | [242](../screenshots/242-apk-v081-ota-080-installer.png) |
| 点系统 Update | App installed；`dumpsys package` → versionCode **34** / versionName **0.8.1-compose** | [243](../screenshots/243-apk-v081-ota-080-installed.png) |

### B. v0.8.1 新页：无权限 → 系统授权 → 返回自动刷新 → 继续安装

同源 QA-only 包：`versionCode 33 / versionName 0.8.1-ota-qa`，APK 33,670,376 bytes / SHA-256 `0e3945c2…f43a2`（临时构建，build.gradle 已恢复，不提交/不发布）。

| 步骤 | 结果 | 截图 |
|---|---|---|
| 安装 QA code33，`pm clear`，`appops … REQUEST_INSTALL_PACKAGES default`（无权限），打开在线升级 | 发现 0.8.1-compose（code34）；显示「更新摘要」圆点列表（无 `#`、无反引号、无重复 SHA 行）+「首次安装需要允许本应用安装未知应用…」 | [244](../screenshots/244-apk-v081-ota-summary-permission.png) |
| 点「一键升级」 → 下载并校验完成，无权限 | 自动打开系统 **Install unknown apps → Ctomall AI 0.8.1-ota-qa**；「Allow from this source」开关默认 off；应用保留已校验 APK，未丢失 | [245](../screenshots/245-apk-v081-ota-permission-screen.png) |
| 打开 Allow from this source 开关 → 返回 App | `ON_RESUME` 自动刷新 `canInstall`；界面显示「安装权限已允许。点『继续安装』打开系统安装器。」、按钮「继续安装」；无需重新下载 | [246](../screenshots/246-apk-v081-ota-return-permission-refreshed.png) |
| 点「继续安装」 | 系统安装器显示「Do you want to update this app?」 | [247](../screenshots/247-apk-v081-ota-continue-installer.png) |
| 点系统 Update | App installed；`dumpsys package` → versionCode **34** / versionName **0.8.1-compose** | [248](../screenshots/248-apk-v081-ota-permission-installed.png) |
| Open → 在线升级 | 「已是最新版本」/「当前 0.8.1-compose · code 34」/「latest: 0.8.1-compose · code 34」 | [249](../screenshots/249-apk-v081-ota-after-permission-upgrade.png) |

- 备注 1：截 244 显示的是发布时的技术向 notes 摘要；之后把 `update.json` notes 改成用户向短句并重新上传 Release 资产（versionCode / SHA 未变），设备 CDN 当时仍缓存旧 asset，因此未重截 244。摘要提取/去 Markdown/过滤元数据逻辑已由该截图与 UI dump 验证。
- 备注 2：第一次权限流程复测时，上一轮安装留下的系统 InstallSuccess 任务造成干扰（安装未生效、仍是 code33）；force-stop `com.google.android.packageinstaller` 后从干净状态完整重跑，以上结果来自干净重跑，最终为官方 code34 / 0.8.1-compose 留存。

## 未覆盖

- 真实账号在 v0.8.1 上的历史/发送/ACK/重连（5554 未升级）；真实 AI key / OTA 首次授权的真机 OEM 界面差异；arm64 真机、Android 8–11、FPS 功耗。
