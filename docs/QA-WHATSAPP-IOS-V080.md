# v0.8.0-compose Android 模拟器验收（light / dark / 转场 / 长列表 / OTA）

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420）
- 应用：`com.ctomall.ai` / code 33 / `0.8.0-compose`
- 主 QA：[`tools/qa-whatsapp-ios-v080.ps1`](../tools/qa-whatsapp-ios-v080.ps1)（UTF-8 BOM）
- 命令：

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v080.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- 结果：**35 assertions passed**，无 FATAL；截图 `187…204-apk-v080-ios-*.png`。
- `-Fresh` 只清 5558 App 数据；5554 的 v0.5.0 linked 实例未重装/未清数据（仍 `linked=true/open`，4 条会话：3 seed + 真实 `ctomall-well` 2 条）。
- 5556 仍留给其他会话，不占用。

## 主回归（light，35 条）

1–31：沿用 v0.7.1 的 34 条（进程、标题、状态、搜索、筛选、seed、底栏、动作表、搜索、消息、输入栏、outbox 重试/移除、更新/通话/联系人、设置、关联设备、AI 审阅）。其中设置页版本断言改为 `0.8.0-compose · code 33`。
32. 点击「更新、缓存与诊断」→ **在线升级页可达**：`在线升级` + `GitHub 在线升级` + `当前 0.8.0-compose · code 33`；截图 202。
33. 点右上角「旧版诊断」→ **旧版诊断仍可达**：`信任，要看得见。` + `com.ctomall.ai · 0.8.0 · code 33`；截图 203。
34. 新聊天页「最近聊天」；截图 204。
35. 当前 App pid 无 FATAL。

### 新增 / 改动
- 202 是新的 iOS「在线升级」页（不再是旧版诊断页）；203 是「旧版诊断」保留入口；旧版大纲/版本号全部更新为 0.8.0/code33。
- 转场：所有 push/pop（线程、搜索、新聊天、关联设备、AI、在线升级、诊断）都在 `AnimatedContent` 路径上通过，无崩溃、无输入回归。

## 暗色模式（`adb -s emulator-5558 shell cmd uimode night yes`，Activity 重建）

| 截图 | 内容 |
|---|---|
| 205 | 暗色首页（暖黑背景 + 深色 Haze 底栏 + 白字） |
| 206 | 暗色线程（暖黑涂鸦纸、深 incoming / 绿色 outgoing、Haze header/composer） |
| 207 | 暗色设置（灰分级背景 + 深色卡片） |
| 208 | 暗色「更新」空态 tab |
| 209 | 暗色在线升级（GitHub 最新检查仍可访问） |
| 210 | 暗色 AI 审阅（旧版 AI 卡片也随 `CtomallPalette` 变暗） |
| 211 | 暗色旧版诊断（大标题/卡片/绿色桥状态卡都变暗） |

检查：暗色下没有白底残留（旧版 AI / 诊断的 Mint/Needs 卡也切换）；状态栏/导航栏图标随主题变浅色；`cmd uimode night no` 可切回 light（再次运行 light QA 通过）。

## 长列表 Haze 实测

- 主机运行 `node tools/mock-bridge.mjs 8788 long`，`adb -s emulator-5558 reverse tcp:8788 tcp:8788`，清 App 数据后启动（QA Mock，不是真实桥）。
- Mock 返回 17 个 QA 会话（1 个阿哲 + 16 个 QA 长列表）；在首页向上滑动。
- 截图 212（light）/213（dark）：列表行（如 QA 长列表 15/16 的摘要）从底部 Liquid Glass 无文字五图标栏下方穿过，玻璃内是模糊的文本，证明 Haze 不只是采样壁纸。
- 长列表为 QA Mock 生成的假数据，页面有 `QA Mock · 非真实账号 · 仅测试数据` 横幅；不冒充 WhatsApp。

## GitHub 在线升级实测（发布 v0.8.0 后，5558，真实 GitHub latest，无 QA Mock）

前置：`adb -s emulator-5558 install -r -d release/CtomallAI-v0.7.1-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`。所有更新地址为真实 `https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json`；主机未给 App 配置任何本地 manifest 或遥测。

### A. v0.7.1（旧版多步入口）→ v0.8.0

| 步骤 | 结果 | 截图 |
|---|---|---|
| 我 → 更新、缓存与诊断 → 旧诊断页滚动 → 检查更新 | 出现「新版本 0.8.0-compose · code 33 · 33670368 bytes」 | [214](../screenshots/214-apk-v080-ota-old-available.png) |
| 下载并校验 | 「下载完成，SHA-256 已校验（33670368 bytes）」 | [215](../screenshots/215-apk-v080-ota-old-downloaded.png) |
| 安装更新 | Android 系统安装器显示 Ctomall AI「Do you want to update this app?」 | [216](../screenshots/216-apk-v080-ota-old-installer.png) |
| 点系统 Update | 安装器显示「App installed.」；`dumpsys package` → versionCode **33** / versionName **0.8.0-compose** | [216b](../screenshots/216b-apk-v080-ota-old-installed.png) |
| Open → 新在线升级页 | 「已是最新版本」/「当前 0.8.0-compose · code 33」/「latest: 0.8.0-compose · code 33」 | [217](../screenshots/217-apk-v080-ota-after-old-upgrade.png) |

### B. v0.8.0 新页「一键升级」正向路径

为在不改官方 release 的前提下制造「旧 code < latest code」，用**同一份代码**临时构建 `versionCode 32 / versionName 0.8.0-ota-qa` 的 QA-only APK（构建后立刻把 build.gradle 还原，不提交、不发布）：

`aapt2 dump badging _v080-otaqa-code32.apk` → `versionCode=32 versionName=0.8.0-ota-qa`（sha256 `7d85e803…a0f2`）。

| 步骤 | 结果 | 截图 |
|---|---|---|
| 安装 QA code32 包 → 我 → 更新、缓存与诊断 | 自动检查真实 latest，显示「发现新版本 0.8.0-compose / 当前 0.8.0-ota-qa · code 32 / 33670368 bytes / SHA-256 c3aacc…」+ 单个「一键升级」按钮 | [218](../screenshots/218-apk-v080-ota-oneclick-available.png) |
| 点「一键升级」一次 | 自动进入「升级中… / 正在从 GitHub 下载 0.8.0-compose…」，无需再点下载/安装两个中间按钮 | [219](../screenshots/219-apk-v080-ota-oneclick-progress.png) |
| 下载 + SHA-256 校验完成 | 自动拉起 Android 系统安装器（Ctomall AI / Do you want to update this app?） | [220](../screenshots/220-apk-v080-ota-oneclick-installer.png) |
| 点系统 Update | 「App installed.」；`dumpsys package` → versionCode **33** / versionName **0.8.0-compose** | [221](../screenshots/221-apk-v080-ota-oneclick-installed.png) |
| Open → 在线升级 | 「已是最新版本」/「当前 0.8.0-compose · code 33」/「latest: 0.8.0-compose · code 33」 | [222](../screenshots/222-apk-v080-ota-after-oneclick.png) |

**结论**

- GitHub latest → 下载（33,670,368 bytes）→ SHA-256（`c3aacc9e…add9`）→ 系统安装器 → 安装 code33/0.8.0-compose 的**真实在线升级链已打通**，旧版 checker 与 v0.8.0 一键入口都通过。
- “一键”= App 内一次点击；**最后仍由 Android 系统安装器确认**（不能静默安装）。测试前已通过 `appops` 授权安装未知应用以聚焦升级链；未自动化的「首次无权限 → 系统设置 → 返回继续安装」分支留着代码路径（IosUpdateScreen 会保留已校验的包并显示继续安装），需在真机首次安装场景复核。
- 测试后 5558 安装的是 **官方 release code33/0.8.0-compose**（由 v0.8.0 下载包安装），5554 的 v0.5.0 linked 实例全程未动。
- 已知小瑕疵：在线升级页直接截取 `update.json` 的 notes 前 420 字，会显示 Markdown `#` 与反引号；不影响下载/校验/安装，可放到下一版做渲染清理。
